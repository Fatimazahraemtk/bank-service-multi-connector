package ma.formations.multiconnector.presentation.rest;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import ma.formations.multiconnector.dtos.customer.AddCustomerRequest;
import ma.formations.multiconnector.dtos.customer.AddCustomerResponse;
import ma.formations.multiconnector.dtos.customer.CustomerDto;
import ma.formations.multiconnector.dtos.customer.UpdateCustomerRequest;
import ma.formations.multiconnector.dtos.customer.UpdateCustomerResponse;
import ma.formations.multiconnector.service.ICustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rest/customer")
@CrossOrigin("http://localhost:3000")
@AllArgsConstructor
public class CustomerRestController {
    private final ICustomerService customerService;

    @GetMapping("/all")
    public List<CustomerDto> customers() {
        return customerService.getAllCustomers();
    }

    @GetMapping
    public CustomerDto customerByIdentity(@RequestParam("identity") String identity) {
        return customerService.getCustomByIdentity(identity);
    }

    @PostMapping("/create")
    public ResponseEntity<AddCustomerResponse> createCustomer(@Valid @RequestBody AddCustomerRequest dto) {
        return new ResponseEntity<>(customerService.createCustomer(dto), HttpStatus.CREATED);
    }

    @PutMapping("/update/{identityRef}")
    public ResponseEntity<UpdateCustomerResponse> updateCustomer(@PathVariable("identityRef") String identityRef,
                                                                 @Valid @RequestBody UpdateCustomerRequest dto) {
        return ResponseEntity.ok(customerService.updateCustomer(identityRef, dto));
    }

    @DeleteMapping("/delete/{identityRef}")
    public ResponseEntity<String> deleteCustomer(@PathVariable("identityRef") String identityRef) {
        return ResponseEntity.ok(customerService.deleteCustomerByIdentityRef(identityRef));
    }
}
