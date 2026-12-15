/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: 2026-12-14
 */
package com.group7.marketplace.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.group7.marketplace.model.Customer;
import com.group7.marketplace.repository.CustomerRepository;
import com.group7.marketplace.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    @Mock CustomerRepository customers;
    @Mock OrderRepository orders;
    @InjectMocks CustomerService service;

    // Verifies that missing customer returns404.
    @Test void missingCustomerReturns404() {
        when(customers.findById(9)).thenReturn(Mono.empty());
        StepVerifier.create(service.getById(9)).expectErrorSatisfies(e->assertEquals(HttpStatus.NOT_FOUND,((ResponseStatusException)e).getStatusCode())).verify();
    }

    // Verifies that customer with orders cannot be deleted.
    @Test void customerWithOrdersCannotBeDeleted() {
        Customer customer=new Customer();customer.setCustomerId(3);when(customers.findById(3)).thenReturn(Mono.just(customer));when(orders.countByCustomerId(3)).thenReturn(Mono.just(2L));
        StepVerifier.create(service.delete(3)).expectErrorSatisfies(e->assertEquals(HttpStatus.CONFLICT,((ResponseStatusException)e).getStatusCode())).verify();
        verify(customers,never()).delete(customer);
    }
}
