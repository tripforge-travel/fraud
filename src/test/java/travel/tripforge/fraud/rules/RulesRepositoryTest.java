package travel.tripforge.fraud.rules;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import travel.tripforge.fraud.scoring.Decision;
import travel.tripforge.fraud.scoring.FraudDecision;
import travel.tripforge.fraud.scoring.FraudDecisionRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Runs the Flyway migrations (schema and default rules) on H2. */
@DataJpaTest
class RulesRepositoryTest {

    @Autowired
    FraudRuleRepository rules;

    @Autowired
    FraudDecisionRepository decisions;

    @Test
    void theDefaultRulesAreLoaded() {
        assertThat(rules.findByEnabledTrueOrderById()).extracting(FraudRule::getName)
                .containsExactly("large-amount", "very-large-amount", "customer-velocity", "unusual-currency",
                        "many-items", "blocked-card");
    }

    @Test
    void countsRecentDecisionsForACustomer() {
        decisions.saveAndFlush(new FraudDecision("b-1", "cust-1", BigDecimal.TEN, "GBP", 0, Decision.APPROVE, List.of()));
        decisions.saveAndFlush(new FraudDecision("b-2", "cust-1", BigDecimal.TEN, "GBP", 0, Decision.APPROVE, List.of()));
        decisions.saveAndFlush(new FraudDecision("b-3", "cust-2", BigDecimal.TEN, "GBP", 0, Decision.APPROVE, List.of()));

        assertThat(decisions.countByCustomerIdAndCreatedAtAfter("cust-1", Instant.now().minusSeconds(60))).isEqualTo(2);
    }
}
