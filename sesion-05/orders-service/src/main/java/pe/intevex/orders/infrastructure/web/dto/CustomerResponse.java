package pe.intevex.orders.infrastructure.web.dto;

import pe.intevex.orders.domain.Customer;
import pe.intevex.orders.domain.CustomerType;

import java.math.BigDecimal;

public record CustomerResponse(
        String id,
        String fullName,
        String email,
        CustomerType type,
        BigDecimal discountRate) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getType(),
                customer.getType().discountRate());
    }
}
