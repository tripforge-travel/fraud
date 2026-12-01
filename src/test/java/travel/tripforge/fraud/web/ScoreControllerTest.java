package travel.tripforge.fraud.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import travel.tripforge.fraud.scoring.Decision;
import travel.tripforge.fraud.scoring.FraudDecision;
import travel.tripforge.fraud.scoring.ScoringService;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ScoreController.class)
class ScoreControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ScoringService scoring;

    @Test
    void returnsTheScoreAndDecision() throws Exception {
        FraudDecision d = new FraudDecision("b-1", "cust-1", BigDecimal.TEN, "GBP", 90, Decision.DECLINE,
                List.of("blocked-card"));
        ReflectionTestUtils.setField(d, "id", UUID.randomUUID());
        when(scoring.score(any())).thenReturn(d);

        mvc.perform(post("/scores").contentType(MediaType.APPLICATION_JSON).content("""
                        {"bookingId":"b-1","customerId":"cust-1","amount":10,"currency":"GBP","cardToken":"tok_fraud","itemCount":1}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(90))
                .andExpect(jsonPath("$.decision").value("DECLINE"))
                .andExpect(jsonPath("$.matchedRules[0]").value("blocked-card"));
    }

    @Test
    void invalidRequestIs400() throws Exception {
        mvc.perform(post("/scores").contentType(MediaType.APPLICATION_JSON).content("{\"bookingId\":\"b-1\"}"))
                .andExpect(status().isBadRequest());
    }
}
