package ma.formations.multiconnector;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.ExecutionGraphQlService;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.ExecutionGraphQlServiceTester;
import org.springframework.graphql.test.tester.GraphQlTester;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class BankGraphqlTest extends AbstractConnectorTest {

    private static final String CREATE_CUSTOMER = """
            mutation Create($dto: AddCustomerRequest) {
              createCustomer(dto: $dto) { message username identityRef }
            }""";

    private GraphQlTester tester;

    @Autowired
    void setGraphQlService(ExecutionGraphQlService service) {
        tester = ExecutionGraphQlServiceTester.create(service);
    }

    @Test
    void shouldListCustomersWithTheirAccounts() {
        tester.document("{ customers { identityRef bankAccounts { rib } } }").execute()
                .path("customers[*].identityRef").entityList(String.class).contains("A100", "A200", "A800", "A900")
                .path("customers[?(@.identityRef == 'A100')].bankAccounts[*].rib")
                .entityList(String.class).contains("RIB_1", "RIB_11");
    }

    @Test
    void shouldFindCustomerByIdentity() {
        tester.document("{ customerByIdentity(identity: \"A100\") { username } }").execute()
                .path("customerByIdentity.username").entity(String.class).isEqualTo("user1");
    }

    @Test
    void shouldListAndFindBankAccounts() {
        tester.document("{ bankAccounts { rib } bankAccountByRib(rib: \"RIB_2\") { customer { identityRef } } }").execute()
                .path("bankAccounts[*].rib").entityList(String.class).contains("RIB_1", "RIB_2", "RIB_8", "RIB_9", "RIB_11")
                .path("bankAccountByRib.customer.identityRef").entity(String.class).isEqualTo("A200");
    }

    @Test
    void shouldListTransactionsBetweenTwoDates() {
        tester.document("""
                        { getTransactions(rib: "RIB_1", dateFrom: "2020-01-01 00:00:00", dateTo: "2100-01-01 00:00:00") {
                            amount transactionType } }""").execute()
                .path("getTransactions[*].amount").entityList(Double.class).contains(10000.0, 20000.0, 500.0)
                .path("getTransactions[0].transactionType").entity(String.class).isEqualTo("DEBIT");
    }

    @Test
    void shouldCreateCustomerWithVariablesThenRejectDuplicates() {
        Map<String, Object> dto = Map.of("username", "user10", "identityRef", "B10", "firstname", "F", "lastname", "L");
        tester.document(CREATE_CUSTOMER).variable("dto", dto).execute()
                .path("createCustomer.username").entity(String.class).isEqualTo("user10");

        assertBadRequest(CREATE_CUSTOMER, dto, "Customer with the same identity [B10] exist");
        assertBadRequest(CREATE_CUSTOMER,
                Map.of("username", "user10", "identityRef", "B11", "firstname", "F", "lastname", "L"),
                "The username [user10] is already used");
    }

    @Test
    void shouldAddAccountsAndTransferMoney() {
        createAccount("RIB_T1", 1000);
        createAccount("RIB_T2", 0);

        tester.document("""
                        mutation { addWirerTransfer(dto: {ribFrom: "RIB_T1", ribTo: "RIB_T2", amount: 400, username: "user2"}) {
                            transactionFrom { transactionType bankAccount { amount } }
                            transactionTo { transactionType bankAccount { amount } } } }""").execute()
                .path("addWirerTransfer.transactionFrom.transactionType").entity(String.class).isEqualTo("DEBIT")
                .path("addWirerTransfer.transactionFrom.bankAccount.amount").entity(Double.class).isEqualTo(600.0)
                .path("addWirerTransfer.transactionTo.transactionType").entity(String.class).isEqualTo("CREDIT")
                .path("addWirerTransfer.transactionTo.bankAccount.amount").entity(Double.class).isEqualTo(400.0);
    }

    @Test
    void shouldRejectTransferWhenBalanceIsInsufficient() {
        assertBadRequest("""
                mutation { addWirerTransfer(dto: {ribFrom: "RIB_9", ribTo: "RIB_2", amount: 100, username: "user3"}) {
                    message } }""", null, "the balance of account number RIB_9 is less than 100.0");
    }

    private void createAccount(String rib, double amount) {
        tester.document("mutation Add($dto: AddBankAccountRequest) { addBankAccount(dto: $dto) { accountStatus } }")
                .variable("dto", Map.of("rib", rib, "amount", amount, "customerIdentityRef", "A200")).execute()
                .path("addBankAccount.accountStatus").entity(String.class).isEqualTo("OPENED");
    }

    private void assertBadRequest(String document, Object dto, String message) {
        GraphQlTester.Request<?> request = tester.document(document);
        if (dto != null) {
            request = request.variable("dto", dto);
        }
        request.execute().errors().satisfy(errors -> {
            assertThat(errors).hasSize(1);
            assertThat(errors.get(0).getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
            assertThat(errors.get(0).getMessage()).isEqualTo(message);
        });
    }
}
