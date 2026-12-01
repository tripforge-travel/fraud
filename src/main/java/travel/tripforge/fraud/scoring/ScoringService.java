package travel.tripforge.fraud.scoring;

import org.springframework.stereotype.Service;
import travel.tripforge.fraud.rules.FraudRule;
import travel.tripforge.fraud.rules.FraudRuleRepository;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Scores a payment against the enabled rules: the score is the sum of matched rule weights, capped at 100. */
@Service
public class ScoringService {

    public record Payment(String bookingId, String customerId, BigDecimal amount, String currency, String cardToken,
                          int itemCount) {
    }

    private final FraudRuleRepository rules;
    private final FraudDecisionRepository decisions;
    private final FraudProperties props;

    public ScoringService(FraudRuleRepository rules, FraudDecisionRepository decisions, FraudProperties props) {
        this.rules = rules;
        this.decisions = decisions;
        this.props = props;
    }

    public FraudDecision score(Payment payment) {
        List<String> matched = new ArrayList<>();
        int score = 0;
        for (FraudRule rule : rules.findByEnabledTrueOrderById()) {
            if (matches(rule, payment)) {
                matched.add(rule.getName());
                score += rule.getWeight();
            }
        }
        score = Math.min(100, Math.max(0, score));
        Decision decision = score >= props.declineThreshold() ? Decision.DECLINE
                : score >= props.reviewThreshold() ? Decision.REVIEW
                : Decision.APPROVE;
        return decisions.save(new FraudDecision(payment.bookingId(), payment.customerId(), payment.amount(),
                payment.currency(), score, decision, matched));
    }

    private boolean matches(FraudRule rule, Payment p) {
        return switch (rule.getType()) {
            case AMOUNT_ABOVE -> rule.getThreshold() != null && p.amount().compareTo(rule.getThreshold()) > 0;
            case ITEM_COUNT_ABOVE -> rule.getThreshold() != null && p.itemCount() > rule.getThreshold().intValue();
            case CURRENCY_NOT_IN -> !rule.values().isEmpty() && !rule.values().contains(p.currency());
            case CARD_TOKEN_IN -> p.cardToken() != null && rule.values().contains(p.cardToken());
            case VELOCITY -> {
                if (rule.getThreshold() == null || rule.getWindowMinutes() == null) {
                    yield false;
                }
                Instant since = Instant.now().minus(Duration.ofMinutes(rule.getWindowMinutes()));
                yield decisions.countByCustomerIdAndCreatedAtAfter(p.customerId(), since)
                        >= rule.getThreshold().longValue();
            }
        };
    }
}
