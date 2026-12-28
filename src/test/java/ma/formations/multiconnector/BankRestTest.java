package ma.formations.multiconnector;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class BankRestTest extends AbstractConnectorTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void shouldReturnCustomerAndAccountsWithoutJsonCycle() {
        JsonNode customer = rest.getForObject("/api/rest/customer?identity=A100", JsonNode.class);
        assertThat(customer.at("/username").asText()).isEqualTo("user1");
        assertThat(customer.at("/bankAccounts/0/rib").asText()).isEqualTo("RIB_1");
        assertThat(customer.at("/bankAccounts/0").has("customer")).isFalse();

        JsonNode account = rest.getForObject("/api/rest/bank?rib=RIB_1", JsonNode.class);
        assertThat(account.at("/customer/identityRef").asText()).isEqualTo("A100");
        assertThat(account.at("/customer").has("bankAccounts")).isFalse();
    }

    @Test
    void shouldCreateUpdateAndDeleteCustomer() {
        assertThat(rest.postForEntity("/api/rest/customer/create",
                Map.of("username", "rest1", "identityRef", "R1", "firstname", "F", "lastname", "L"), JsonNode.class)
                .getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<JsonNode> updated = rest.exchange("/api/rest/customer/update/R1", HttpMethod.PUT,
                new HttpEntity<>(Map.of("username", "rest2", "firstname", "F2", "lastname", "L2")), JsonNode.class);
        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody().at("/username").asText()).isEqualTo("rest2");

        assertThat(rest.exchange("/api/rest/customer/delete/R1", HttpMethod.DELETE, null, String.class).getBody())
                .isEqualTo("Customer with identity R1 is removed");
        assertThat(rest.getForEntity("/api/rest/customer?identity=R1", JsonNode.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldRefuseToDeleteCustomerWithBankAccounts() {
        ResponseEntity<JsonNode> response = rest.exchange("/api/rest/customer/delete/A100", HttpMethod.DELETE, null, JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().at("/details/0").asText()).contains("still has bank accounts");
        assertThat(rest.getForEntity("/api/rest/bank?rib=RIB_1", JsonNode.class).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void shouldRejectInvalidRequests() {
        ResponseEntity<JsonNode> invalid = rest.postForEntity("/api/rest/customer/create", Map.of("username", ""), JsonNode.class);
        assertThat(invalid.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(invalid.getBody().at("/message").asText()).isEqualTo("Validation Failed");

        ResponseEntity<JsonNode> negative = rest.postForEntity("/api/rest/transaction/create",
                Map.of("ribFrom", "RIB_1", "ribTo", "RIB_2", "amount", -10, "username", "user1"), JsonNode.class);
        assertThat(negative.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(negative.getBody().at("/details/0").asText()).isEqualTo("the amount of the transfer must be positive");
    }

    @Test
    void shouldListTransactions() {
        JsonNode transactions = rest.getForObject(
                "/api/rest/transaction?rib=RIB_2&dateFrom=2020-01-01 00:00:00&dateTo=2100-01-01 00:00:00", JsonNode.class);
        assertThat(transactions.findValuesAsText("transactionType")).contains("CREDIT", "DEBIT");
    }
}
