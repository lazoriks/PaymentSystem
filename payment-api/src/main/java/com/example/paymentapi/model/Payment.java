package PaymentAPI.entity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class Payment {
    private Long id;

    @NotNull(message = "Amount is required")
    @Min(value = 1, message = "Amount must be positive")
    private Double amount;

    @NotBlank(message = "Currency cannot be blank")
    private String currency;

    private String status = "PENDING";
}
