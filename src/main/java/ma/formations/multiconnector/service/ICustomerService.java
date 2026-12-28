package ma.formations.multiconnector.service;

import ma.formations.multiconnector.dtos.customer.AddCustomerRequest;
import ma.formations.multiconnector.dtos.customer.AddCustomerResponse;
import ma.formations.multiconnector.dtos.customer.CustomerDto;

import java.util.List;

public interface ICustomerService {
    List<CustomerDto> getAllCustomers();
    AddCustomerResponse createCustomer(AddCustomerRequest addCustomerRequest);
    CustomerDto getCustomByIdentity(String identity);
}
