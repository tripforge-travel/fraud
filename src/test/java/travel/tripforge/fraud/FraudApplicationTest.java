package travel.tripforge.fraud;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** The whole app on H2 with the default rules: a blocked card is declined; actuator endpoints are exposed. */
@AutoConfigureObservability
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:fraud;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa"
})
class FraudApplicationTest {

    @Autowired
    TestRestTemplate http;

    @Test
    @SuppressWarnings("unchecked")
    void scoresAgainstTheRulesInTheDatabase() {
        Map<String, Object> ok = http.postForObject("/scores", Map.of("bookingId", "b-1", "customerId", "cust-1",
                "amount", 250, "currency", "GBP", "cardToken", "tok_visa", "itemCount", 2), Map.class);
        Map<String, Object> blocked = http.postForObject("/scores", Map.of("bookingId", "b-2", "customerId", "cust-2",
                "amount", 250, "currency", "GBP", "cardToken", "tok_fraud", "itemCount", 1), Map.class);

        assertThat(ok).containsEntry("decision", "APPROVE");
        assertThat(blocked).containsEntry("decision", "DECLINE").containsEntry("score", 100);
    }

    @Test
    void exposesHealthProbesAndPrometheus() {
        assertThat(http.getForEntity("/actuator/health/liveness", String.class).getStatusCode().value()).isEqualTo(200);
        assertThat(http.getForObject("/actuator/prometheus", String.class)).contains("hikaricp_connections");
    }
}
