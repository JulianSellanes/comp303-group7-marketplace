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
import java.util.List;
import com.group7.marketplace.model.*;
import com.group7.marketplace.repository.*;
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
class OrderServiceTest {
    @Mock OrderRepository orders;
    @Mock CustomerRepository customers;
    @Mock ProductRepository products;
    @Mock ProductService productService;
    @InjectMocks OrderService service;

    // Verifies that placing order copies price and reduces stock.
    @Test void placingOrderCopiesPriceAndReducesStock() {
        Customer customer=customer(); Product product=product(2,8,ProductStatus.AVAILABLE);
        when(customers.findById(1)).thenReturn(Mono.just(customer));when(products.findById(2)).thenReturn(Mono.just(product));
        when(products.save(any(Product.class))).thenAnswer(call->Mono.just(call.getArgument(0)));
        when(orders.findFirstByOrderByOrderIdDesc()).thenReturn(Mono.empty());
        when(orders.save(any(CustomerOrder.class))).thenAnswer(call->Mono.just(call.getArgument(0)));
        CustomerOrder request=orderRequest(3);
        StepVerifier.create(service.placeOrder(request)).assertNext(saved->{
            assertEquals(1,saved.getOrderId());assertEquals(30.0,saved.getTotalAmount());assertEquals("Sample item",saved.getItems().get(0).getProductName());
            assertEquals(10.0,saved.getItems().get(0).getUnitPrice());assertEquals(5,product.getQuantityAvailable());assertEquals("10 Main St, Toronto",saved.getShippingAddress());
        }).verifyComplete();
    }

    // Verifies that insufficient stock conflicts without saving anything.
    @Test void insufficientStockConflictsWithoutSavingAnything() {
        when(customers.findById(1)).thenReturn(Mono.just(customer()));when(products.findById(2)).thenReturn(Mono.just(product(2,2,ProductStatus.AVAILABLE)));
        StepVerifier.create(service.placeOrder(orderRequest(3))).expectErrorSatisfies(e->assertEquals(HttpStatus.CONFLICT,((ResponseStatusException)e).getStatusCode())).verify();
        verify(products,never()).save(any(Product.class));verify(orders,never()).save(any(CustomerOrder.class));
    }

    // Verifies that status must advance one step.
    @Test void statusMustAdvanceOneStep() {
        CustomerOrder saved=orderRequest(1);saved.setOrderId(4);saved.setStatus(OrderStatus.PLACED);
        when(orders.findById(4)).thenReturn(Mono.just(saved));when(orders.save(saved)).thenReturn(Mono.just(saved));
        OrderStatusRequest request=new OrderStatusRequest();request.setStatus(OrderStatus.PROCESSING);
        StepVerifier.create(service.updateStatus(4,request)).assertNext(result->assertEquals(OrderStatus.PROCESSING,result.getStatus())).verifyComplete();
        request.setStatus(OrderStatus.DELIVERED);
        StepVerifier.create(service.updateStatus(4,request)).expectErrorSatisfies(e->assertEquals(HttpStatus.CONFLICT,((ResponseStatusException)e).getStatusCode())).verify();
    }

    // Verifies that cancelling restocks and deleting active order conflicts.
    @Test void cancellingRestocksAndDeletingActiveOrderConflicts() {
        CustomerOrder saved=orderRequest(1);saved.setOrderId(5);saved.setStatus(OrderStatus.PLACED);
        Product product=product(2,0,ProductStatus.OUT_OF_STOCK);
        when(orders.findById(5)).thenReturn(Mono.just(saved));when(products.findById(2)).thenReturn(Mono.just(product));
        when(products.save(product)).thenReturn(Mono.just(product));doAnswer(call->{Product p=call.getArgument(0);if(p.getQuantityAvailable()>0)p.setStatus(ProductStatus.AVAILABLE);return null;}).when(productService).applyStockStatus(product);
        when(orders.save(saved)).thenReturn(Mono.just(saved));
        StepVerifier.create(service.cancel(5)).assertNext(result->assertEquals(OrderStatus.CANCELLED,result.getStatus())).verifyComplete();
        assertEquals(1,product.getQuantityAvailable());assertEquals(ProductStatus.AVAILABLE,product.getStatus());
        saved.setStatus(OrderStatus.PLACED);
        StepVerifier.create(service.delete(5)).expectErrorSatisfies(e->assertEquals(HttpStatus.CONFLICT,((ResponseStatusException)e).getStatusCode())).verify();
        verify(orders,never()).delete(saved);
    }

    // Builds a customer with the address used by order placement.
    private Customer customer(){Customer c=new Customer();c.setCustomerId(1);c.setShippingAddress("10 Main St");c.setCity("Toronto");return c;}
    // Builds a product with configurable stock and availability.
    private Product product(int id,int quantity,ProductStatus status){Product p=new Product();p.setProductId(id);p.setProductName("Sample item");p.setPrice(10.0);p.setQuantityAvailable(quantity);p.setStatus(status);return p;}
    // Builds an order request containing one product item.
    private CustomerOrder orderRequest(int quantity){OrderItem item=new OrderItem();item.setProductId(2);item.setQuantity(quantity);CustomerOrder order=new CustomerOrder();order.setCustomerId(1);order.setItems(List.of(item));order.setShippingAddress("");return order;}
}
