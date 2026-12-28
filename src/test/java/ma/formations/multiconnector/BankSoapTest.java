package ma.formations.multiconnector;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;

class BankSoapTest extends AbstractConnectorTest {

    private static final String URL = "/api/soap/BankService";

    @Autowired
    private TestRestTemplate rest;

    @Test
    void shouldPublishWsdl() {
        assertThat(rest.getForObject(URL + "?wsdl", String.class)).contains("BankWS", "changeCustomer", "deleteCustomer");
    }

    @Test
    void shouldReturnCustomersAndAccountsWithoutXmlCycle() {
        assertThat(call("customers", "")).contains("RIB_1", "A100").doesNotContain("Fault");
        assertThat(call("bankAccountByRib", "<rib>RIB_1</rib>")).contains("RIB_1", "A100").doesNotContain("Fault");
    }

    @Test
    void shouldCreateUpdateAndDeleteCustomer() {
        assertThat(call("createCustomer", "<Customer><p:username>soap1</p:username><p:identityRef>S1</p:identityRef></Customer>"))
                .contains("was created with success");
        assertThat(call("changeCustomer", "<identityRef>S1</identityRef><dto><p:username>soap2</p:username></dto>"))
                .contains("soap2");
        assertThat(call("deleteCustomer", "<identityRef>S1</identityRef>")).contains("Customer with identity S1 is removed");
    }

    @Test
    void shouldReturnFaultWhenCustomerIsUnknown() {
        assertThat(call("customerByIdentity", "<identity>ZZ</identity>")).contains("Fault", "No Customer with identity [ZZ] exist");
    }

    private String call(String operation, String body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);
        String envelope = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                  xmlns:p="http://soap.presentation.multiconnector.formations.ma/">
                  <soapenv:Body><p:%1$s>%2$s</p:%1$s></soapenv:Body>
                </soapenv:Envelope>""".formatted(operation, body);
        return rest.postForObject(URL, new HttpEntity<>(envelope, headers), String.class);
    }
}
