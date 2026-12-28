package ma.formations.multiconnector.dtos.bankaccount;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ma.formations.multiconnector.dtos.customer.CustomerDto;
import ma.formations.multiconnector.dtos.customer.CustomerSummaryAdapter;
import ma.formations.multiconnector.enums.AccountStatus;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class BankAccountDto {

    private Long id;
    private String rib;
    private Double amount;
    private String createdAt;
    @Enumerated(EnumType.STRING)
    private AccountStatus accountStatus;
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnoreProperties("bankAccounts")
    @XmlJavaTypeAdapter(CustomerSummaryAdapter.class)
    private CustomerDto customer;
}
