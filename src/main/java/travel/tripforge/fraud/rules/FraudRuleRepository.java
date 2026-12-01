package travel.tripforge.fraud.rules;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FraudRuleRepository extends JpaRepository<FraudRule, Long> {

    List<FraudRule> findByEnabledTrueOrderById();
}
