package travel.tripforge.fraud.rules;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "fraud_rules")
public class FraudRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false)
    private RuleType type;

    private BigDecimal threshold;

    @Column(name = "window_minutes")
    private Integer windowMinutes;

    @Column(name = "match_values")
    private String matchValues;

    @Column(nullable = false)
    private int weight;

    @Column(nullable = false)
    private boolean enabled;

    protected FraudRule() {
    }

    public FraudRule(String name, RuleType type, BigDecimal threshold, Integer windowMinutes, String matchValues,
                     int weight) {
        this.name = name;
        this.type = type;
        this.threshold = threshold;
        this.windowMinutes = windowMinutes;
        this.matchValues = matchValues;
        this.weight = weight;
        this.enabled = true;
    }

    public Set<String> values() {
        if (matchValues == null || matchValues.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(matchValues.split(",")).map(String::trim).filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public RuleType getType() {
        return type;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }

    public Integer getWindowMinutes() {
        return windowMinutes;
    }

    public int getWeight() {
        return weight;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
