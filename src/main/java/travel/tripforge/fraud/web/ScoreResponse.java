package travel.tripforge.fraud.web;

import java.time.Instant;
import java.util.List;

public record ScoreResponse(String id, String bookingId, int score, String decision, List<String> matchedRules,
                            Instant scoredAt) {
}
