package travel.tripforge.fraud.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record ScoreRequest(
        @NotBlank String bookingId,
        @NotBlank String customerId,
        @NotNull BigDecimal amount,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
        String cardToken,
        @Min(0) Integer itemCount) {
}
