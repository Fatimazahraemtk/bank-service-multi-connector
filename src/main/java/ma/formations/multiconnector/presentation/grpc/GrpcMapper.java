package ma.formations.multiconnector.presentation.grpc;

import ma.formations.multiconnector.dtos.bankaccount.BankAccountDto;
import ma.formations.multiconnector.dtos.customer.CustomerDto;
import ma.formations.multiconnector.dtos.transaction.TransactionDto;
import ma.formations.multiconnector.dtos.user.UserDto;
import ma.formations.multiconnector.grpc.stub.Bank;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Conversion explicite DTO -> messages protobuf.
 * Les setters protobuf refusent null : chaque valeur est protégée.
 */
@Component
public class GrpcMapper {

    public Bank.CustomerDto toProto(CustomerDto dto) {
        Bank.CustomerDto.Builder builder = Bank.CustomerDto.newBuilder()
                .setUsername(text(dto.getUsername()))
                .setIdentityRef(text(dto.getIdentityRef()))
                .setFirstname(text(dto.getFirstname()))
                .setLastname(text(dto.getLastname()));
        if (dto.getId() != null) {
            builder.setId(dto.getId());
        }
        return builder.build();
    }

    public Bank.BankAccountDto toProto(BankAccountDto dto) {
        Bank.BankAccountDto.Builder builder = Bank.BankAccountDto.newBuilder()
                .setRib(text(dto.getRib()))
                .setCreatedAt(text(dto.getCreatedAt()))
                .setAccountStatus(Objects.toString(dto.getAccountStatus(), ""));
        if (dto.getId() != null) {
            builder.setId(dto.getId());
        }
        if (dto.getAmount() != null) {
            builder.setAmount(dto.getAmount());
        }
        if (dto.getCustomer() != null) {
            builder.setCustomer(toProto(dto.getCustomer()));
        }
        return builder.build();
    }

    public Bank.UserDto toProto(UserDto dto) {
        return Bank.UserDto.newBuilder()
                .setUsername(text(dto.getUsername()))
                .setFirstname(text(dto.getFirstname()))
                .setLastname(text(dto.getLastname()))
                .build();
    }

    public Bank.TransactionDto toProto(TransactionDto dto) {
        Bank.TransactionDto.Builder builder = Bank.TransactionDto.newBuilder()
                .setCreatedAt(text(dto.getCreatedAt()))
                .setTransactionType(text(dto.getTransactionType()));
        if (dto.getId() != null) {
            builder.setId(dto.getId());
        }
        if (dto.getAmount() != null) {
            builder.setAmount(dto.getAmount());
        }
        if (dto.getBankAccount() != null) {
            builder.setBankAccount(toProto(dto.getBankAccount()));
        }
        if (dto.getUser() != null) {
            builder.setUser(toProto(dto.getUser()));
        }
        return builder.build();
    }

    private String text(String value) {
        return value == null ? "" : value;
    }
}
