package travel.tripforge.fraud.scoring;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Scores at or above {@code declineThreshold} are declined; at or above {@code reviewThreshold}, flagged. */
@ConfigurationProperties("fraud")
public record FraudProperties(int declineThreshold, int reviewThreshold) {
}
