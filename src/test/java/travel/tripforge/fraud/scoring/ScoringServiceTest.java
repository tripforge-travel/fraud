package travel.tripforge.fraud.scoring;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import travel.tripforge.fraud.rules.FraudRule;
import travel.tripforge.fraud.rules.FraudRuleRepository;
import travel.tripforge.fraud.rules.RuleType;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ScoringServiceTest {

    private final FraudRuleRepository rules = mock(FraudRuleRepository.class);
    private final FraudDecisionRepository decisions = mock(FraudDecisionRepository.class);
    private final ScoringService service = new ScoringService(rules, decisions, new FraudProperties(80, 50));

    @BeforeEach
    void setUp() {
        when(rules.findByEnabledTrueOrderById()).thenReturn(List.of(
                new FraudRule("large-amount", RuleType.AMOUNT_ABOVE, new BigDecimal("3000"), null, null, 30),
                new FraudRule("customer-velocity", RuleType.VELOCITY, new BigDecimal("5"), 60, null, 60),
                new FraudRule("unusual-currency", RuleType.CURRENCY_NOT_IN, null, null, "GBP,USD,EUR", 20),
                new FraudRule("many-items", RuleType.ITEM_COUNT_ABOVE, new BigDecimal("3"), null, null, 10),
                new FraudRule("blocked-card", RuleType.CARD_TOKEN_IN, null, null, "tok_fraud", 100)));
        when(decisions.save(any(FraudDecision.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static ScoringService.Payment payment(String amount, String currency, String card, int items) {
        return new ScoringService.Payment("b-1", "cust-1", new BigDecimal(amount), currency, card, items);
    }

    @Test
    void anOrdinaryPaymentIsApproved() {
        FraudDecision d = service.score(payment("450.00", "GBP", "tok_visa", 2));

        assertThat(d.getScore()).isZero();
        assertThat(d.getDecision()).isEqualTo(Decision.APPROVE);
    }

    @Test
    void matchedWeightsAddUpToReview() {
        FraudDecision d = service.score(payment("4000.00", "JPY", "tok_visa", 4));

        assertThat(d.getScore()).isEqualTo(60);
        assertThat(d.getDecision()).isEqualTo(Decision.REVIEW);
        assertThat(d.matchedRuleNames()).containsExactly("large-amount", "unusual-currency", "many-items");
    }

    @Test
    void highVelocityPlusALargeAmountIsDeclined() {
        when(decisions.countByCustomerIdAndCreatedAtAfter(eq("cust-1"), any())).thenReturn(7L);

        FraudDecision d = service.score(payment("4000.00", "GBP", "tok_visa", 1));

        assertThat(d.getScore()).isEqualTo(90);
        assertThat(d.getDecision()).isEqualTo(Decision.DECLINE);
    }

    @Test
    void theScoreIsCappedAt100() {
        FraudDecision d = service.score(payment("4000.00", "JPY", "tok_fraud", 1));

        assertThat(d.getScore()).isEqualTo(100);
        assertThat(d.getDecision()).isEqualTo(Decision.DECLINE);
    }
}
