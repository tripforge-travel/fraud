package travel.tripforge.fraud.scoring;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** One score given, kept for audit and for the velocity rule. */
@Entity
@Table(name = "fraud_decisions")
public class FraudDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "booking_id", nullable = false)
    private String bookingId;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private int score;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Decision decision;

    @Column(name = "matched_rules")
    private String matchedRules;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected FraudDecision() {
    }

    public FraudDecision(String bookingId, String customerId, BigDecimal amount, String currency, int score,
                         Decision decision, List<String> matchedRules) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.amount = amount;
        this.currency = currency;
        this.score = score;
        this.decision = decision;
        String joined = String.join(",", matchedRules);
        this.matchedRules = joined.length() <= 500 ? joined : joined.substring(0, 500);
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public List<String> matchedRuleNames() {
        return matchedRules == null || matchedRules.isEmpty() ? List.of() : Arrays.asList(matchedRules.split(","));
    }

    public UUID getId() {
        return id;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public int getScore() {
        return score;
    }

    public Decision getDecision() {
        return decision;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
