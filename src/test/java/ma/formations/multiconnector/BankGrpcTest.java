package ma.formations.multiconnector;

import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import ma.formations.multiconnector.grpc.stub.Bank;
import ma.formations.multiconnector.grpc.stub.BankServiceGrpc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

class BankGrpcTest extends AbstractConnectorTest {

    private ManagedChannel channel;
    private BankServiceGrpc.BankServiceBlockingStub bank;

    @BeforeEach
    void connect() {
        channel = InProcessChannelBuilder.forName("bank-test").build();
        bank = BankServiceGrpc.newBlockingStub(channel);
    }

    @AfterEach
    void disconnect() {
        channel.shutdownNow();
    }

    @Test
    void shouldReturnCompleteBankAccount() {
        Bank.BankAccountDto account = bank.bankAccountByRib(
                Bank.BankAccountByRibRequest.newBuilder().setRib("RIB_1").build()).getBankAccount();

        assertThat(account.getId()).isPositive();
        assertThat(account.getAccountStatus()).isEqualTo("OPENED");
        assertThat(account.getCustomer().getUsername()).isEqualTo("user1");
        assertThat(account.getCustomer().getIdentityRef()).isEqualTo("A100");
    }

    @Test
    void shouldTransferMoneyAndReturnCompleteTransactions() {
        bank.addBankAccount(Bank.AddBankAccountRequest.newBuilder()
                .setRib("RIB_G1").setAmount(500).setCustomerIdentityRef("A200").build());
        bank.addBankAccount(Bank.AddBankAccountRequest.newBuilder()
                .setRib("RIB_G2").setAmount(0).setCustomerIdentityRef("A200").build());

        Bank.AddWirerTransferResponse response = bank.addWirerTransfer(Bank.AddWirerTransferRequest.newBuilder()
                .setRibFrom("RIB_G1").setRibTo("RIB_G2").setAmount(100).setUsername("user2").build());
        assertThat(response.getTransactionFrom().getBankAccount().getRib()).isEqualTo("RIB_G1");
        assertThat(response.getTransactionFrom().getBankAccount().getAmount()).isEqualTo(400);
        assertThat(response.getTransactionTo().getBankAccount().getAmount()).isEqualTo(100);

        assertThat(bank.getTransactions(Bank.GetTransactionsRequest.newBuilder().setRib("RIB_G1")
                .setDateFrom("2020-01-01 00:00:00").setDateTo("2100-01-01 00:00:00").build()).getTransactionList())
                .singleElement()
                .satisfies(transaction -> {
                    assertThat(transaction.getTransactionType()).isEqualTo("DEBIT");
                    assertThat(transaction.getUser().getUsername()).isEqualTo("user2");
                });
    }

    @Test
    void shouldCreateUpdateAndDeleteCustomer() {
        bank.createCustomer(Bank.CreateCustomerRequest.newBuilder()
                .setUsername("grpc1").setIdentityRef("G1").setFirstname("F").setLastname("L").build());
        Bank.CustomerDTO updated = bank.updateCustomer(Bank.UpdateCustomerRequest.newBuilder().setIdentityRef("G1")
                .setUpdatedCustomer(Bank.UpdatedCustomerDTO.newBuilder().setUsername("grpc2").setFirstname("F2").setLastname("L2"))
                .build()).getCustomer();
        assertThat(updated.getUsername()).isEqualTo("grpc2");
        assertThat(bank.deleteCustomer(Bank.DeleteCustomerRequest.newBuilder().setIdentityRef("G1").build()).getMessage())
                .isEqualTo("Customer with identity G1 is removed");
    }

    @Test
    void shouldReturnBusinessErrorAsInvalidArgument() {
        StatusRuntimeException exception = catchThrowableOfType(() -> bank.deleteCustomer(
                Bank.DeleteCustomerRequest.newBuilder().setIdentityRef("A100").build()), StatusRuntimeException.class);

        assertThat(exception.getStatus().getCode()).isEqualTo(Status.Code.INVALID_ARGUMENT);
        assertThat(exception.getStatus().getDescription()).contains("still has bank accounts");
    }
}
