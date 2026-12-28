package ma.formations.multiconnector.presentation.grpc;

import ma.formations.multiconnector.dtos.bankaccount.AddBankAccountResponse;
import ma.formations.multiconnector.dtos.bankaccount.BankAccountDto;
import ma.formations.multiconnector.dtos.customer.AddCustomerResponse;
import ma.formations.multiconnector.dtos.customer.CustomerDto;
import ma.formations.multiconnector.dtos.customer.UpdateCustomerResponse;
import ma.formations.multiconnector.dtos.transaction.TransactionDto;
import ma.formations.multiconnector.dtos.user.UserDto;
import ma.formations.multiconnector.enums.AccountStatus;
import ma.formations.multiconnector.grpc.stub.Bank;
import org.springframework.stereotype.Component;

/**
 * Convertit les DTO en messages gRPC. ModelMapper ignore silencieusement une partie des champs
 * imbriqués des builders protobuf : la conversion est donc explicite.
 */
@Component
public class BankGrpcMapper {

    public Bank.CustomerDTO toCustomer(CustomerDto dto) {
        return customer(dto.getId(), dto.getUsername(), dto.getIdentityRef(), dto.getFirstname(), dto.getLastname());
    }

    public Bank.CustomerDTO toCustomer(AddCustomerResponse dto) {
        return customer(dto.getId(), dto.getUsername(), dto.getIdentityRef(), dto.getFirstname(), dto.getLastname());
    }

    public Bank.CustomerDTO toCustomer(UpdateCustomerResponse dto) {
        return customer(dto.getId(), dto.getUsername(), dto.getIdentityRef(), dto.getFirstname(), dto.getLastname());
    }

    public Bank.BankAccountDto toBankAccount(BankAccountDto dto) {
        return bankAccount(dto.getId(), dto.getRib(), dto.getAmount(), dto.getCreatedAt(), dto.getAccountStatus(), dto.getCustomer());
    }

    public Bank.BankAccountDto toBankAccount(AddBankAccountResponse dto) {
        return bankAccount(dto.getId(), dto.getRib(), dto.getAmount(), dto.getCreatedAt(), dto.getAccountStatus(), dto.getCustomer());
    }

    public Bank.TransactionDto toTransaction(TransactionDto dto) {
        Bank.TransactionDto.Builder builder = Bank.TransactionDto.newBuilder()
                .setCreatedAt(text(dto.getCreatedAt()))
                .setTransactionType(text(dto.getTransactionType()))
                .setAmount(number(dto.getAmount()));
        if (dto.getBankAccount() != null) {
            builder.setBankAccount(toBankAccount(dto.getBankAccount()));
        }
        if (dto.getUser() != null) {
            builder.setUser(toUser(dto.getUser()));
        }
        return builder.build();
    }

    private Bank.UserDto toUser(UserDto dto) {
        return Bank.UserDto.newBuilder()
                .setUsername(text(dto.getUsername()))
                .setFirstname(text(dto.getFirstname()))
                .setLastname(text(dto.getLastname()))
                .build();
    }

    private Bank.CustomerDTO customer(Long id, String username, String identityRef, String firstname, String lastname) {
        return Bank.CustomerDTO.newBuilder()
                .setId(id == null ? 0 : id)
                .setUsername(text(username))
                .setIdentityRef(text(identityRef))
                .setFirstname(text(firstname))
                .setLastname(text(lastname))
                .build();
    }

    private Bank.BankAccountDto bankAccount(Long id, String rib, Double amount, String createdAt, AccountStatus status, CustomerDto customer) {
        Bank.BankAccountDto.Builder builder = Bank.BankAccountDto.newBuilder()
                .setId(id == null ? 0 : id)
                .setRib(text(rib))
                .setAmount(number(amount))
                .setCreatedAt(text(createdAt))
                .setAccountStatus(status == null ? "" : status.name());
        if (customer != null) {
            builder.setCustomer(toCustomer(customer));
        }
        return builder.build();
    }

    // Les champs protobuf n'acceptent pas null
    private String text(String value) {
        return value == null ? "" : value;
    }

    private double number(Double value) {
        return value == null ? 0 : value;
    }
}
