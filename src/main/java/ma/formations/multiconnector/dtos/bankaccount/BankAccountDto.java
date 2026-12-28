package ma.formations.multiconnector.dtos.bankaccount;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ma.formations.multiconnector.dtos.customer.CustomerDto;
import ma.formations.multiconnector.enums.AccountStatus;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class BankAccountDto {

    private String rib;
    private Double amount;
    private String createdAt;
    @Enumerated(EnumType.STRING)
    private AccountStatus accountStatus;
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnoreProperties("bankAccounts")
    private CustomerDto customer;
}
