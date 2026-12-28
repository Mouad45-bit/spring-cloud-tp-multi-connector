package ma.formations.multiconnector.dtos.customer;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class AddCustomerRequest {

    @NotBlank(message = "username is required")
    private String username;
    @NotBlank(message = "identityRef is required")
    private String identityRef;
    private String firstname;
    private String lastname;
}
