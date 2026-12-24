package ma.formations.multiconnector.presentation.grpc;

import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import ma.formations.multiconnector.dtos.bankaccount.AddBankAccountRequest;
import ma.formations.multiconnector.dtos.bankaccount.AddBankAccountResponse;
import ma.formations.multiconnector.dtos.bankaccount.BankAccountDto;
import ma.formations.multiconnector.dtos.customer.AddCustomerRequest;
import ma.formations.multiconnector.dtos.customer.AddCustomerResponse;
import ma.formations.multiconnector.dtos.customer.CustomerDto;
import ma.formations.multiconnector.dtos.customer.UpdateCustomerRequest;
import ma.formations.multiconnector.dtos.customer.UpdateCustomerResponse;
import ma.formations.multiconnector.dtos.transaction.AddWirerTransferRequest;
import ma.formations.multiconnector.dtos.transaction.AddWirerTransferResponse;
import ma.formations.multiconnector.dtos.transaction.GetTransactionListRequest;
import ma.formations.multiconnector.grpc.stub.Bank;
import ma.formations.multiconnector.grpc.stub.BankServiceGrpc;
import ma.formations.multiconnector.service.IBankAccountService;
import ma.formations.multiconnector.service.ICustomerService;
import ma.formations.multiconnector.service.ITransactionService;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@AllArgsConstructor
public class BankGrpcController extends BankServiceGrpc.BankServiceImplBase {
    private final ICustomerService customerService;
    private final IBankAccountService bankAccountService;
    private final ITransactionService transactionService;
    private final GrpcMapper mapper;

    @Override
    public void customers(Bank.CustomersRequest request,
                          StreamObserver<Bank.CustomersResponse> observer) {
        Bank.CustomersResponse.Builder response = Bank.CustomersResponse.newBuilder();
        customerService.getAllCustomers().forEach(dto -> response.addCustomers(mapper.toProto(dto)));
        reply(observer, response.build());
    }

    @Override
    public void customerByIdentity(Bank.CustomerByIdentityRequest request,
                                   StreamObserver<Bank.CustomerByIdentityResponse> observer) {
        CustomerDto customer = customerService.getCustomByIdentity(request.getIdentityRef());
        reply(observer, Bank.CustomerByIdentityResponse.newBuilder()
                .setCustomer(mapper.toProto(customer))
                .build());
    }

    @Override
    public void createCustomer(Bank.CreateCustomerRequest request,
                               StreamObserver<Bank.CreateCustomerResponse> observer) {
        AddCustomerResponse created = customerService.createCustomer(AddCustomerRequest.builder()
                .username(request.getUsername())
                .identityRef(request.getIdentityRef())
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .build());
        CustomerDto customer = new CustomerDto(created.getId(), created.getUsername(),
                created.getIdentityRef(), created.getFirstname(), created.getLastname());
        reply(observer, Bank.CreateCustomerResponse.newBuilder()
                .setMessage(created.getMessage())
                .setCustomer(mapper.toProto(customer))
                .build());
    }

    @Override
    public void updateCustomer(Bank.UpdateCustomerRequest request,
                               StreamObserver<Bank.UpdateCustomerResponse> observer) {
        Bank.UpdatedCustomerDto changes = request.getUpdatedCustomer();
        UpdateCustomerResponse updated = customerService.updateCustomer(request.getIdentityRef(),
                UpdateCustomerRequest.builder()
                        .username(changes.getUsername())
                        .firstname(changes.getFirstname())
                        .lastname(changes.getLastname())
                        .build());
        CustomerDto customer = new CustomerDto(updated.getId(), updated.getUsername(),
                updated.getIdentityRef(), updated.getFirstname(), updated.getLastname());
        reply(observer, Bank.UpdateCustomerResponse.newBuilder()
                .setMessage(updated.getMessage())
                .setCustomer(mapper.toProto(customer))
                .build());
    }

    @Override
    public void deleteCustomer(Bank.DeleteCustomerRequest request,
                               StreamObserver<Bank.DeleteCustomerResponse> observer) {
        String message = customerService.deleteCustomerByIdentityRef(request.getIdentityRef());
        reply(observer, Bank.DeleteCustomerResponse.newBuilder().setMessage(message).build());
    }

    @Override
    public void bankAccounts(Bank.BankAccountsRequest request,
                             StreamObserver<Bank.BankAccountsResponse> observer) {
        Bank.BankAccountsResponse.Builder response = Bank.BankAccountsResponse.newBuilder();
        bankAccountService.getAllBankAccounts().forEach(dto -> response.addBankAccounts(mapper.toProto(dto)));
        reply(observer, response.build());
    }

    @Override
    public void bankAccountByRib(Bank.BankAccountByRibRequest request,
                                 StreamObserver<Bank.BankAccountByRibResponse> observer) {
        BankAccountDto account = bankAccountService.getBankAccountByRib(request.getRib());
        reply(observer, Bank.BankAccountByRibResponse.newBuilder()
                .setBankAccount(mapper.toProto(account))
                .build());
    }

    @Override
    public void addBankAccount(Bank.AddBankAccountRequest request,
                               StreamObserver<Bank.AddBankAccountResponse> observer) {
        AddBankAccountResponse created = bankAccountService.saveBankAccount(AddBankAccountRequest.builder()
                .rib(request.getRib())
                .amount(request.getAmount())
                .customerIdentityRef(request.getCustomerIdentityRef())
                .build());
        BankAccountDto account = new BankAccountDto(created.getId(), created.getRib(), created.getAmount(),
                created.getCreatedAt(), created.getAccountStatus(), created.getCustomer());
        reply(observer, Bank.AddBankAccountResponse.newBuilder()
                .setMessage(created.getMessage())
                .setBankAccount(mapper.toProto(account))
                .build());
    }

    @Override
    public void addWirerTransfer(Bank.AddWirerTransferRequest request,
                                 StreamObserver<Bank.AddWirerTransferResponse> observer) {
        AddWirerTransferResponse result = transactionService.wiredTransfer(AddWirerTransferRequest.builder()
                .ribFrom(request.getRibFrom())
                .ribTo(request.getRibTo())
                .amount(request.getAmount())
                .username(request.getUsername())
                .build());
        reply(observer, Bank.AddWirerTransferResponse.newBuilder()
                .setMessage(result.getMessage())
                .setTransactionFrom(mapper.toProto(result.getTransactionFrom()))
                .setTransactionTo(mapper.toProto(result.getTransactionTo()))
                .build());
    }

    @Override
    public void getTransactions(Bank.GetTransactionsRequest request,
                                StreamObserver<Bank.GetTransactionsResponse> observer) {
        Bank.GetTransactionsResponse.Builder response = Bank.GetTransactionsResponse.newBuilder();
        transactionService.getTransactions(GetTransactionListRequest.builder()
                        .rib(request.getRib())
                        .dateFrom(request.getDateFrom())
                        .dateTo(request.getDateTo())
                        .build())
                .forEach(dto -> response.addTransactions(mapper.toProto(dto)));
        reply(observer, response.build());
    }

    private <T> void reply(StreamObserver<T> observer, T response) {
        observer.onNext(response);
        observer.onCompleted();
    }
}
