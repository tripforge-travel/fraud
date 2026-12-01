# fraud

Owned by the **Booking** team (`tripforge-booking` namespace). Java 17, Spring Boot 3.3.5.

fraud gives a risk score for a payment before it is charged. `booking` calls it during checkout; a
`DECLINE` decision declines the booking.

## API

| Endpoint | |
|---|---|
| `POST /scores` | `{bookingId, customerId, amount, currency, cardToken, itemCount}` → **201** `{id, bookingId, score, decision, matchedRules, scoredAt}` |

The score is the sum of the weights of the enabled rules the payment matches, capped at 100.
`decision` is `DECLINE` at or above `fraud.decline-threshold` (80), `REVIEW` at or above
`fraud.review-threshold` (50), otherwise `APPROVE`. Every score is stored in `fraud_decisions`.

## Rules

Rules live in PostgreSQL (`fraud_rules`); the starting set is loaded by Flyway (`V2__default_rules.sql`):

| Rule | Type | Matches | Weight |
|---|---|---|---|
| `large-amount` | `AMOUNT_ABOVE` | amount > 3,000 | 30 |
| `very-large-amount` | `AMOUNT_ABOVE` | amount > 10,000 | 50 |
| `customer-velocity` | `VELOCITY` | 5 or more scores for the customer in the last 60 minutes | 60 |
| `unusual-currency` | `CURRENCY_NOT_IN` | currency not GBP, USD, EUR | 20 |
| `many-items` | `ITEM_COUNT_ABOVE` | more than 3 items | 10 |
| `blocked-card` | `CARD_TOKEN_IN` | card token `tok_fraud` | 100 |

Rules are read from the database on every score, so a change takes effect immediately.

## Configuration

| Env / property | |
|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME` | PostgreSQL; secret `DB_USERNAME`, `DB_PASSWORD` (`tripforge/perf/fraud/db`) |
| `fraud.decline-threshold`, `fraud.review-threshold` | decision thresholds |

Actuator on port 8080 (`health` with probes, `info`, `env`, `prometheus`); JSON logs with the trace id.

## Build

```
mvn -B -ntp verify   # with a JDK 17 as JAVA_HOME; target/app.jar
```
