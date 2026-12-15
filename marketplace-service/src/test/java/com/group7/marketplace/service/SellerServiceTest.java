/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: 2026-12-14
 */
package com.group7.marketplace.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.time.LocalDate;
import com.group7.marketplace.model.Seller;
import com.group7.marketplace.repository.ProductRepository;
import com.group7.marketplace.repository.SellerRepository;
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
class SellerServiceTest {
    @Mock SellerRepository sellers;
    @Mock ProductRepository products;
    @InjectMocks SellerService service;

    // Verifies that missing seller returns404.
    @Test void missingSellerReturns404() {
        when(sellers.findById(8)).thenReturn(Mono.empty());
        StepVerifier.create(service.getById(8)).expectErrorSatisfies(error -> {
            assertInstanceOf(ResponseStatusException.class,error);
            assertEquals(HttpStatus.NOT_FOUND,((ResponseStatusException)error).getStatusCode());
        }).verify();
    }

    // Verifies that create assigns next id and today date.
    @Test void createAssignsNextIdAndTodayDate() {
        when(sellers.findFirstByOrderBySellerIdDesc()).thenReturn(Mono.just(seller(4)));
        when(sellers.save(any(Seller.class))).thenAnswer(call -> Mono.just(call.getArgument(0)));
        StepVerifier.create(service.create(new Seller())).assertNext(saved -> {
            assertEquals(5,saved.getSellerId()); assertEquals(LocalDate.now(),saved.getRegistrationDate());
        }).verifyComplete();
    }

    // Verifies that delete with products conflicts without deleting.
    @Test void deleteWithProductsConflictsWithoutDeleting() {
        when(sellers.findById(2)).thenReturn(Mono.just(seller(2)));
        when(products.countBySellerId(2)).thenReturn(Mono.just(3L));
        StepVerifier.create(service.delete(2)).expectErrorSatisfies(error -> assertEquals(HttpStatus.CONFLICT,((ResponseStatusException)error).getStatusCode())).verify();
        verify(sellers,never()).delete(any(Seller.class));
    }

    // Builds a seller with the ID needed by each service test.
    private Seller seller(int id){Seller seller=new Seller();seller.setSellerId(id);return seller;}
}
