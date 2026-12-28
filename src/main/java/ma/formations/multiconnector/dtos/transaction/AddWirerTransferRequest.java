package ma.formations.multiconnector.dtos.transaction;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddWirerTransferRequest {

    @NotBlank(message = "ribFrom is required")
    private String ribFrom;
    @NotBlank(message = "ribTo is required")
    private String ribTo;
    @NotNull(message = "amount is required")
    private Double amount;
    @NotBlank(message = "username is required")
    private String username;
}
