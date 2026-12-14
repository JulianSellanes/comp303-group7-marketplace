/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.group7.marketplace.model.Customer;
import com.group7.marketplace.model.CustomerOrder;
import com.group7.marketplace.model.OrderItem;
import com.group7.marketplace.model.OrderStatus;
import com.group7.marketplace.model.OrderStatusRequest;
import com.group7.marketplace.model.OrderUpdateRequest;
import com.group7.marketplace.model.Product;
import com.group7.marketplace.model.ProductStatus;
import com.group7.marketplace.repository.CustomerRepository;
import com.group7.marketplace.repository.OrderRepository;
import com.group7.marketplace.repository.ProductRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

/** Tests the order rules with fake repositories, so no database is needed. */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

	@Mock
	private OrderRepository orderRepository;

	@Mock
	private ProductRepository productRepository;

	@Mock
	private CustomerRepository customerRepository;

	// The real service, with the fake repositories injected
	@InjectMocks
	private OrderService orderService;

	/** Placing an order fills in the items, the total, the status, the date, the ID and the address. */
	@Test
	void placeOrderFillsInItemsTotalAndAddress() {
		when(customerRepository.findById(1)).thenReturn(Mono.just(customer(1, "100 Main St", "Toronto")));
		when(productRepository.findById(2)).thenReturn(Mono.just(product(2, "USB-C Charger", 34.5, 25, ProductStatus.AVAILABLE)));
		when(productRepository.findById(5)).thenReturn(Mono.just(product(5, "Desk Lamp", 45.0, 20, ProductStatus.AVAILABLE)));
		when(orderRepository.findFirstByOrderByOrderIdDesc()).thenReturn(Mono.just(order(5, OrderStatus.CANCELLED)));
		savesProductsAndOrders();

		StepVerifier.create(orderService.placeOrder(newOrder(1, "", item(2, 3), item(5, 1))))
				.assertNext(saved -> {
					assertEquals(6, saved.getOrderId());
					assertEquals("USB-C Charger", saved.getItems().get(0).getProductName());
					assertEquals(34.5, saved.getItems().get(0).getUnitPrice());
					assertEquals(103.5, saved.getItems().get(0).getSubtotal());
					assertEquals("Desk Lamp", saved.getItems().get(1).getProductName());
					assertEquals(45.0, saved.getItems().get(1).getSubtotal());
					assertEquals(148.5, saved.getTotalAmount());
					assertEquals(OrderStatus.PLACED, saved.getStatus());
					assertNotNull(saved.getOrderDate());
					assertEquals("100 Main St, Toronto", saved.getShippingAddress());
				})
				.verifyComplete();
	}

	/** Placing an order takes the units out of stock, and 0 units makes a product OUT_OF_STOCK. */
	@Test
	void placeOrderTakesUnitsOutOfStock() {
		Product mouse = product(1, "Wireless Mouse", 24.99, 40, ProductStatus.AVAILABLE);
		Product jacket = product(6, "Rain Jacket", 89.99, 2, ProductStatus.AVAILABLE);
		when(customerRepository.findById(1)).thenReturn(Mono.just(customer(1, "100 Main St", "Toronto")));
		when(productRepository.findById(1)).thenReturn(Mono.just(mouse));
		when(productRepository.findById(6)).thenReturn(Mono.just(jacket));
		when(orderRepository.findFirstByOrderByOrderIdDesc()).thenReturn(Mono.empty());
		savesProductsAndOrders();

		StepVerifier.create(orderService.placeOrder(newOrder(1, "12 Oak St, Toronto", item(1, 5), item(6, 2))))
				.assertNext(saved -> {
					assertEquals(1, saved.getOrderId());
					assertEquals("12 Oak St, Toronto", saved.getShippingAddress());
				})
				.verifyComplete();

		assertEquals(35, mouse.getQuantityAvailable());
		assertEquals(ProductStatus.AVAILABLE, mouse.getStatus());
		assertEquals(0, jacket.getQuantityAvailable());
		assertEquals(ProductStatus.OUT_OF_STOCK, jacket.getStatus());
		verify(productRepository).saveAll(List.of(mouse, jacket));
	}

	/** Too little stock for one item gives 409 and saves nothing. */
	@Test
	void notEnoughStockGivesConflictAndChangesNothing() {
		Product mouse = product(1, "Wireless Mouse", 24.99, 40, ProductStatus.AVAILABLE);
		Product jacket = product(6, "Rain Jacket", 89.99, 3, ProductStatus.AVAILABLE);
		when(customerRepository.findById(1)).thenReturn(Mono.just(customer(1, "100 Main St", "Toronto")));
		when(productRepository.findById(1)).thenReturn(Mono.just(mouse));
		when(productRepository.findById(6)).thenReturn(Mono.just(jacket));

		StepVerifier.create(orderService.placeOrder(newOrder(1, "", item(1, 2), item(6, 5))))
				.expectErrorSatisfies(error -> assertStatus(409, error))
				.verify();

		assertEquals(40, mouse.getQuantityAvailable());
		assertEquals(3, jacket.getQuantityAvailable());
		verify(productRepository, never()).saveAll(ArgumentMatchers.<Product>anyList());
		verify(orderRepository, never()).save(any(CustomerOrder.class));
	}

	/** A DISCONTINUED product can't be ordered (409). */
	@Test
	void discontinuedProductGivesConflict() {
		when(customerRepository.findById(1)).thenReturn(Mono.just(customer(1, "100 Main St", "Toronto")));
		when(productRepository.findById(9))
				.thenReturn(Mono.just(product(9, "Java Programming Book", 49.95, 12, ProductStatus.DISCONTINUED)));

		StepVerifier.create(orderService.placeOrder(newOrder(1, "", item(9, 1))))
				.expectErrorSatisfies(error -> assertStatus(409, error))
				.verify();

		verify(orderRepository, never()).save(any(CustomerOrder.class));
	}

	/** An unknown customer, an unknown product or a repeated product gives 400. */
	@Test
	void unknownCustomerOrProductOrRepeatedProductGivesBadRequest() {
		when(customerRepository.findById(99)).thenReturn(Mono.empty());
		StepVerifier.create(orderService.placeOrder(newOrder(99, "", item(1, 1))))
				.expectErrorSatisfies(error -> assertStatus(400, error))
				.verify();

		when(customerRepository.findById(1)).thenReturn(Mono.just(customer(1, "100 Main St", "Toronto")));
		when(productRepository.findById(99)).thenReturn(Mono.empty());
		StepVerifier.create(orderService.placeOrder(newOrder(1, "", item(99, 1))))
				.expectErrorSatisfies(error -> assertStatus(400, error))
				.verify();

		StepVerifier.create(orderService.placeOrder(newOrder(1, "", item(1, 1), item(1, 2))))
				.expectErrorSatisfies(error -> assertStatus(400, error))
				.verify();

		verify(orderRepository, never()).save(any(CustomerOrder.class));
	}

	/** The status moves PLACED, PROCESSING, SHIPPED, then DELIVERED. */
	@Test
	void statusMovesOneStepForward() {
		when(orderRepository.findById(1)).thenReturn(Mono.just(order(1, OrderStatus.PLACED)));
		when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		for (OrderStatus next : List.of(OrderStatus.PROCESSING, OrderStatus.SHIPPED, OrderStatus.DELIVERED)) {
			StepVerifier.create(orderService.updateStatus(1, statusRequest(next)))
					.assertNext(saved -> assertEquals(next, saved.getStatus()))
					.verifyComplete();
		}
	}

	/** Skipping a step, going back or setting CANCELLED gives 409. */
	@Test
	void otherStatusMovesGiveConflict() {
		when(orderRepository.findById(1)).thenReturn(Mono.just(order(1, OrderStatus.PLACED)));
		StepVerifier.create(orderService.updateStatus(1, statusRequest(OrderStatus.DELIVERED)))
				.expectErrorSatisfies(error -> assertStatus(409, error))
				.verify();
		StepVerifier.create(orderService.updateStatus(1, statusRequest(OrderStatus.CANCELLED)))
				.expectErrorSatisfies(error -> assertStatus(409, error))
				.verify();

		when(orderRepository.findById(2)).thenReturn(Mono.just(order(2, OrderStatus.SHIPPED)));
		StepVerifier.create(orderService.updateStatus(2, statusRequest(OrderStatus.PROCESSING)))
				.expectErrorSatisfies(error -> assertStatus(409, error))
				.verify();

		verify(orderRepository, never()).save(any(CustomerOrder.class));
	}

	/** Cancelling puts the units back in stock and skips deleted products. */
	@Test
	void cancelPutsUnitsBackInStock() {
		Product headphones = product(3, "Noise-Cancelling Headphones", 129.99, 0, ProductStatus.OUT_OF_STOCK);
		when(orderRepository.findById(1)).thenReturn(Mono.just(order(1, OrderStatus.PROCESSING, item(3, 2), item(42, 1))));
		when(productRepository.findById(3)).thenReturn(Mono.just(headphones));
		when(productRepository.findById(42)).thenReturn(Mono.empty());
		when(productRepository.save(any(Product.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
		when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

		StepVerifier.create(orderService.cancel(1))
				.assertNext(saved -> assertEquals(OrderStatus.CANCELLED, saved.getStatus()))
				.verifyComplete();

		assertEquals(2, headphones.getQuantityAvailable());
		assertEquals(ProductStatus.AVAILABLE, headphones.getStatus());
		verify(productRepository, times(1)).save(any(Product.class));
	}

	/** A SHIPPED order can't be cancelled or get a new address (409). */
	@Test
	void shippedOrderCannotBeCancelledOrEdited() {
		when(orderRepository.findById(3)).thenReturn(Mono.just(order(3, OrderStatus.SHIPPED, item(5, 1))));

		StepVerifier.create(orderService.cancel(3))
				.expectErrorSatisfies(error -> assertStatus(409, error))
				.verify();
		StepVerifier.create(orderService.updateShippingAddress(3, addressRequest("12 Oak St, Toronto")))
				.expectErrorSatisfies(error -> assertStatus(409, error))
				.verify();

		verify(productRepository, never()).save(any(Product.class));
		verify(orderRepository, never()).save(any(CustomerOrder.class));
	}

	/** A PLACED order can't be deleted (409), but a DELIVERED one can. */
	@Test
	void onlyCancelledOrDeliveredOrdersCanBeDeleted() {
		when(orderRepository.findById(1)).thenReturn(Mono.just(order(1, OrderStatus.PLACED)));
		StepVerifier.create(orderService.delete(1))
				.expectErrorSatisfies(error -> assertStatus(409, error))
				.verify();
		verify(orderRepository, never()).deleteById(anyInt());

		when(orderRepository.findById(4)).thenReturn(Mono.just(order(4, OrderStatus.DELIVERED)));
		when(orderRepository.deleteById(4)).thenReturn(Mono.empty());
		StepVerifier.create(orderService.delete(4)).verifyComplete();
		verify(orderRepository).deleteById(4);
	}

	/** Makes the fake repositories return what they save. */
	private void savesProductsAndOrders() {
		when(productRepository.saveAll(ArgumentMatchers.<Product>anyList())).thenAnswer(invocation -> {
			List<Product> products = invocation.getArgument(0);
			return Flux.fromIterable(products);
		});
		when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
	}

	/** Builds a customer with an address and a city. */
	private Customer customer(Integer id, String shippingAddress, String city) {
		Customer customer = new Customer();
		customer.setCustomerId(id);
		customer.setShippingAddress(shippingAddress);
		customer.setCity(city);
		return customer;
	}

	/** Builds a product. */
	private Product product(Integer id, String name, Double price, Integer quantityAvailable, ProductStatus status) {
		Product product = new Product();
		product.setProductId(id);
		product.setProductName(name);
		product.setPrice(price);
		product.setQuantityAvailable(quantityAvailable);
		product.setStatus(status);
		return product;
	}

	/** Builds an item as a client sends it, with only the product and the quantity. */
	private OrderItem item(Integer productId, Integer quantity) {
		OrderItem item = new OrderItem();
		item.setProductId(productId);
		item.setQuantity(quantity);
		return item;
	}

	/** Builds a new order as a client sends it. */
	private CustomerOrder newOrder(Integer customerId, String shippingAddress, OrderItem... items) {
		CustomerOrder order = new CustomerOrder();
		order.setCustomerId(customerId);
		order.setShippingAddress(shippingAddress);
		order.setItems(new ArrayList<>(List.of(items)));
		return order;
	}

	/** Builds an order that's already saved. */
	private CustomerOrder order(Integer id, OrderStatus status, OrderItem... items) {
		CustomerOrder order = new CustomerOrder();
		order.setOrderId(id);
		order.setCustomerId(1);
		order.setStatus(status);
		order.setItems(new ArrayList<>(List.of(items)));
		return order;
	}

	/** Builds the body of a status change. */
	private OrderStatusRequest statusRequest(OrderStatus status) {
		OrderStatusRequest request = new OrderStatusRequest();
		request.setStatus(status);
		return request;
	}

	/** Builds the body of an address change. */
	private OrderUpdateRequest addressRequest(String shippingAddress) {
		OrderUpdateRequest request = new OrderUpdateRequest();
		request.setShippingAddress(shippingAddress);
		return request;
	}

	/** Checks that the error is a ResponseStatusException with this status code. */
	private void assertStatus(int expectedStatus, Throwable error) {
		ResponseStatusException exception = assertInstanceOf(ResponseStatusException.class, error);
		assertEquals(expectedStatus, exception.getStatusCode().value());
	}
}
