package ma.formations.multiconnector.dtos.customer;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

/**
 * Sérialise le client d'un compte sans la liste de ses comptes, pour éviter le cycle client -> comptes -> client en XML.
 */
public class CustomerSummaryAdapter extends XmlAdapter<CustomerDto, CustomerDto> {

    @Override
    public CustomerDto unmarshal(CustomerDto customer) {
        return customer;
    }

    @Override
    public CustomerDto marshal(CustomerDto customer) {
        if (customer == null) {
            return null;
        }
        return CustomerDto.builder()
                .id(customer.getId())
                .username(customer.getUsername())
                .identityRef(customer.getIdentityRef())
                .firstname(customer.getFirstname())
                .lastname(customer.getLastname())
                .build();
    }
}
