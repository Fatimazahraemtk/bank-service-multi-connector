package ma.formations.multiconnector.service;

import lombok.AllArgsConstructor;
import ma.formations.multiconnector.dao.CustomerRepository;
import ma.formations.multiconnector.dtos.customer.*;
import ma.formations.multiconnector.service.exception.BusinessException;
import ma.formations.multiconnector.service.model.Customer;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@AllArgsConstructor
public class CustomerServiceImpl implements ICustomerService {

    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<CustomerDto> getAllCustomers() {
        return customerRepository.findAll().stream().
                map(customer -> modelMapper.map(customer, CustomerDto.class)).
                collect(Collectors.toList());
    }

    @Override
    public AddCustomerResponse createCustomer(AddCustomerRequest addCustomerRequest) {
        Customer bo = modelMapper.map(addCustomerRequest, Customer.class);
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
        AddCustomerResponse response = modelMapper.map(customerRepository.save(bo), AddCustomerResponse.class);
        response.setMessage(String.format("Customer : [identity= %s,First Name= %s, Last Name= %s, username= %s] was created with success",
                response.getIdentityRef(), response.getFirstname(), response.getLastname(), response.getUsername()));
        return response;
    }


    @Override
    public UpdateCustomerResponse updateCustomer(String identityRef, UpdateCustomerRequest request) {
        Customer customer = customerRepository.findByIdentityRef(identityRef).orElseThrow(
                () -> new BusinessException(String.format("No Customer with identity [%s] exist !", identityRef)));

        if (StringUtils.hasText(request.getUsername()) && !request.getUsername().equals(customer.getUsername())) {
            customerRepository.findByUsername(request.getUsername()).ifPresent(other -> {
                throw new BusinessException(String.format("The username [%s] is already used", request.getUsername()));
            });
            customer.setUsername(request.getUsername());
        }
        if (StringUtils.hasText(request.getFirstname()))
            customer.setFirstname(request.getFirstname());
        if (StringUtils.hasText(request.getLastname()))
            customer.setLastname(request.getLastname());

        UpdateCustomerResponse response = modelMapper.map(customerRepository.save(customer), UpdateCustomerResponse.class);
        response.setMessage(String.format("Customer identity %s is updated with success", identityRef));
        return response;
    }

    @Override
    public CustomerDto getCustomByIdentity(String identity) {
        return modelMapper.map(customerRepository.findByIdentityRef(identity).orElseThrow(
                        () -> new BusinessException(String.format("No Customer with identity [%s] exist !", identity))),
                CustomerDto.class);
    }

    @Override
    public String deleteCustomerByIdentityRef(String identityRef) {
        if (identityRef == null || identityRef.isEmpty())
            throw new BusinessException("Enter a correct identity customer");
        Customer customerFound = customerRepository.findByIdentityRef(identityRef).orElseThrow(
                () -> new BusinessException(String.format("No customer with identity %s exist in database", identityRef)));
        if (hasElements(customerFound.getBankAccounts()) || hasElements(customerFound.getBankAccountTransactionList()))
            throw new BusinessException(String.format("Customer %s still has bank accounts or transactions and cannot be deleted", identityRef));
        customerRepository.delete(customerFound);
        return String.format("Customer with identity %s is deleted with success", identityRef);

    }

    private boolean hasElements(List<?> list) {
        return list != null && !list.isEmpty();
    }
}
