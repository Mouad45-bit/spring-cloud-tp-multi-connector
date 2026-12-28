package ma.formations.multiconnector.dtos.bankaccount;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.formations.multiconnector.dtos.customer.CustomerDto;
import ma.formations.multiconnector.enums.AccountStatus;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class AddBankAccountResponse {

    private String message;
    private String rib;
    private Double amount;
    private String createdAt;
    @Enumerated(EnumType.STRING)
    private AccountStatus accountStatus;
    @JsonIgnoreProperties("bankAccounts")
    private CustomerDto customer;
}
