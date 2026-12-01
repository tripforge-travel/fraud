package travel.tripforge.fraud.scoring;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.UUID;

public interface FraudDecisionRepository extends JpaRepository<FraudDecision, UUID> {

    long countByCustomerIdAndCreatedAtAfter(String customerId, Instant after);
}
