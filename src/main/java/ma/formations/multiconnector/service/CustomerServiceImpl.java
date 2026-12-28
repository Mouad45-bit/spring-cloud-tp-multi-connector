package ma.formations.multiconnector.service;

import lombok.AllArgsConstructor;
import ma.formations.multiconnector.dao.BankAccountRepository;
import ma.formations.multiconnector.dao.BankAccountTransactionRepository;
import ma.formations.multiconnector.dao.CustomerRepository;
import ma.formations.multiconnector.dtos.customer.AddCustomerRequest;
import ma.formations.multiconnector.dtos.customer.AddCustomerResponse;
import ma.formations.multiconnector.dtos.customer.CustomerConverter;
import ma.formations.multiconnector.dtos.customer.CustomerDto;
import ma.formations.multiconnector.dtos.customer.UpdateCustomerRequest;
import ma.formations.multiconnector.dtos.customer.UpdateCustomerResponse;
import ma.formations.multiconnector.service.exception.BusinessException;
import ma.formations.multiconnector.service.model.Customer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@AllArgsConstructor
public class CustomerServiceImpl implements ICustomerService {

    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final BankAccountTransactionRepository bankAccountTransactionRepository;
    private final CustomerConverter customerConverter;

    @Override
    public List<CustomerDto> getAllCustomers() {
        return customerConverter.customerDtos(customerRepository.findAll());
    }

    @Override
    public AddCustomerResponse createCustomer(AddCustomerRequest addCustomerRequest) {
        Customer bo = customerConverter.addCustomerRequestToCustomer(addCustomerRequest);
        String identityRef = bo.getIdentityRef();
        String username = bo.getUsername();

        customerRepository.findByIdentityRef(identityRef).ifPresent(a ->
                {
                    throw new BusinessException(String.format("Customer with the same identity [%s] exist", identityRef));
                }
        );

        customerRepository.findByUsername(username).ifPresent(a ->
                {
                    throw new BusinessException(String.format("The username [%s] is already used", username));
                }
        );

        AddCustomerResponse response = customerConverter.customerToAddCustomerResponse(customerRepository.save(bo));
        response.setMessage(String.format("Customer : [identity= %s,First Name= %s, Last Name= %s, username= %s] was created with success",
                response.getIdentityRef(), response.getFirstname(), response.getLastname(), response.getUsername()));
        return response;
    }

    @Override
    public CustomerDto getCustomByIdentity(String identity) {
        return customerConverter.customerToCustomerDTO(customerRepository.findByIdentityRef(identity).orElseThrow(
                () -> new BusinessException(String.format("No Customer with identity [%s] exist ", identity))));
    }

    @Override
    public UpdateCustomerResponse updateCustomer(String identityRef, UpdateCustomerRequest dto) {
        Customer customer = findCustomer(identityRef);
        customerRepository.findByUsername(dto.getUsername())
                .filter(other -> !other.getId().equals(customer.getId()))
                .ifPresent(other -> {
                    throw new BusinessException(String.format("The username [%s] is already used", dto.getUsername()));
                });
        customer.setUsername(dto.getUsername());
        customer.setFirstname(dto.getFirstname());
        customer.setLastname(dto.getLastname());
        UpdateCustomerResponse response = customerConverter.customerToUpdateCustomerResponse(customerRepository.save(customer));
        response.setMessage(String.format("Customer with identity %s was updated with success", identityRef));
        return response;
    }

    @Override
    public String deleteCustomerByIdentityRef(String identityRef) {
        Customer customer = findCustomer(identityRef);
        // Les comptes et l'historique des transactions ne doivent pas être supprimés avec le client
        if (bankAccountRepository.existsByCustomer_Id(customer.getId())) {
            throw new BusinessException(String.format("Customer with identity %s still has bank accounts and can't be removed", identityRef));
        }
        if (bankAccountTransactionRepository.existsByUser_Id(customer.getId())) {
            throw new BusinessException(String.format("Customer with identity %s has transactions and can't be removed", identityRef));
        }
        customerRepository.delete(customer);
        return String.format("Customer with identity %s is removed", identityRef);
    }

    private Customer findCustomer(String identityRef) {
        return customerRepository.findByIdentityRef(identityRef).orElseThrow(
                () -> new BusinessException(String.format("No Customer with identity [%s] exist ", identityRef)));
    }
}
