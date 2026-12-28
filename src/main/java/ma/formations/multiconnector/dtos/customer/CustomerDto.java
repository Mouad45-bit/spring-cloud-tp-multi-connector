package ma.formations.multiconnector.dtos.customer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.formations.multiconnector.dtos.bankaccount.BankAccountDto;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class CustomerDto {

    private Long id;
    private String username;
    private String identityRef;
    private String firstname;
    private String lastname;
    @JsonIgnoreProperties("customer")
    private List<BankAccountDto> bankAccounts;
}
