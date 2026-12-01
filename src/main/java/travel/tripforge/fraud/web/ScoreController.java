package travel.tripforge.fraud.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import travel.tripforge.fraud.scoring.FraudDecision;
import travel.tripforge.fraud.scoring.ScoringService;

@RestController
public class ScoreController {

    private final ScoringService scoring;

    public ScoreController(ScoringService scoring) {
        this.scoring = scoring;
    }

    @PostMapping("/scores")
    @ResponseStatus(HttpStatus.CREATED)
    public ScoreResponse score(@Valid @RequestBody ScoreRequest request) {
        FraudDecision d = scoring.score(new ScoringService.Payment(request.bookingId(), request.customerId(),
                request.amount(), request.currency(), request.cardToken(),
                request.itemCount() == null ? 1 : request.itemCount()));
        return new ScoreResponse(d.getId().toString(), d.getBookingId(), d.getScore(), d.getDecision().name(),
                d.matchedRuleNames(), d.getCreatedAt());
    }
}
