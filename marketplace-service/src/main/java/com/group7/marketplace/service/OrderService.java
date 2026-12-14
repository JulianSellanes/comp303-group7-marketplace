/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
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

/** Business rules for orders. Rule numbers match the Orders rules in TODO.md. */
@Service
public class OrderService {

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private CustomerRepository customerRepository;

	/** Returns every order, newest first. */
	public Flux<CustomerOrder> getAll() {
		return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "orderDate"));
	}

	/** Returns one order, or a 404 error. */
	public Mono<CustomerOrder> getById(Integer id) {
		return orderRepository.findById(id).switchIfEmpty(
				Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Order " + id + " was not found.")));
	}

	/** Returns one customer's orders, newest first. 404 if the customer doesn't exist. */
	public Flux<CustomerOrder> getByCustomer(Integer customerId) {
		return customerRepository.findById(customerId)
				.switchIfEmpty(Mono.error(
						new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer " + customerId + " was not found.")))
				.thenMany(orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId));
	}

	/** Places an order (rule 1). 400 for missing or unknown data, 409 when a product can't be ordered. */
	public Mono<CustomerOrder> placeOrder(CustomerOrder order) {
		// Also checked here for the Thymeleaf form, which doesn't use @Valid
		if (order.getCustomerId() == null) {
			return Mono.error(badRequest("Customer ID is required."));
		}
		if (order.getItems() == null || order.getItems().isEmpty()) {
			return Mono.error(badRequest("An order needs at least one item."));
		}
		Set<Integer> productIds = new HashSet<>();
		for (OrderItem item : order.getItems()) {
			if (item == null || item.getProductId() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
				return Mono.error(badRequest("Every item needs a product ID and a quantity of at least 1."));
			}
			if (!productIds.add(item.getProductId())) {
				return Mono.error(badRequest(
						"Product " + item.getProductId() + " is in the order twice. List it once with the full quantity."));
			}
		}

		return customerRepository.findById(order.getCustomerId())
				.switchIfEmpty(Mono.error(badRequest("Customer " + order.getCustomerId() + " does not exist.")))
				.flatMap(customer -> Flux.fromIterable(order.getItems())
						// concatMap keeps the order, so product i belongs to item i
						.concatMap(item -> productRepository.findById(item.getProductId())
								.switchIfEmpty(Mono.error(badRequest("Product " + item.getProductId() + " does not exist."))))
						.collectList()
						.flatMap(products -> checkStockAndSave(order, customer, products)));
	}

	/** Checks every item before changing any stock, then fills in the order and saves everything. */
	private Mono<CustomerOrder> checkStockAndSave(CustomerOrder order, Customer customer, List<Product> products) {
		List<OrderItem> items = order.getItems();

		for (int i = 0; i < items.size(); i++) {
			Product product = products.get(i);
			int quantity = items.get(i).getQuantity();
			if (product.getStatus() != ProductStatus.AVAILABLE) {
				return Mono.error(conflict(
						product.getProductName() + " is " + product.getStatus() + ", so it cannot be ordered."));
			}
			if (quantity > product.getQuantityAvailable()) {
				return Mono.error(conflict("Not enough stock of " + product.getProductName() + ": " + quantity
						+ " ordered, " + product.getQuantityAvailable() + " left."));
			}
		}

		double total = 0;
		for (int i = 0; i < items.size(); i++) {
			Product product = products.get(i);
			OrderItem item = items.get(i);
			item.setProductName(product.getProductName());
			item.setUnitPrice(product.getPrice());
			item.setSubtotal(roundToCents(product.getPrice() * item.getQuantity()));
			total += item.getSubtotal();
			product.setQuantityAvailable(product.getQuantityAvailable() - item.getQuantity());
			ProductService.applyStockStatus(product);
		}

		order.setTotalAmount(roundToCents(total));
		order.setOrderDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
		order.setStatus(OrderStatus.PLACED);
		if (order.getShippingAddress() == null || order.getShippingAddress().isBlank()) {
			order.setShippingAddress(customer.getShippingAddress() + ", " + customer.getCity());
		}

		return productRepository.saveAll(products)
				.then(nextId())
				.flatMap(id -> {
					order.setOrderId(id);
					return orderRepository.save(order);
				});
	}

	/** Changes the shipping address (rule 4). 409 once the order is past PROCESSING. */
	public Mono<CustomerOrder> updateShippingAddress(Integer id, OrderUpdateRequest request) {
		return getById(id).flatMap(order -> {
			if (!order.getStatus().canChange()) {
				return Mono.error(conflict(
						"Order " + id + " is " + order.getStatus() + ", so its shipping address can no longer change."));
			}
			order.setShippingAddress(request.getShippingAddress().trim());
			return orderRepository.save(order);
		});
	}

	/** Moves the order one step forward (rule 2). Any other move gives a 409 error. */
	public Mono<CustomerOrder> updateStatus(Integer id, OrderStatusRequest request) {
		return getById(id).flatMap(order -> {
			OrderStatus newStatus = request.getStatus();
			if (newStatus == OrderStatus.CANCELLED) {
				return Mono.error(conflict("Order " + id
						+ " can't be set to CANCELLED here. Cancel it instead, which also puts its units back in stock."));
			}
			if (order.getStatus().next() != newStatus) {
				return Mono.error(
						conflict("Order " + id + " cannot go from " + order.getStatus() + " to " + newStatus + "."));
			}
			order.setStatus(newStatus);
			return orderRepository.save(order);
		});
	}

	/** Cancels the order and puts its units back in stock (rule 3). 409 once past PROCESSING. */
	public Mono<CustomerOrder> cancel(Integer id) {
		return getById(id).flatMap(order -> {
			if (!order.getStatus().canChange()) {
				return Mono.error(conflict("Order " + id + " is " + order.getStatus() + ", so it cannot be cancelled."));
			}
			order.setStatus(OrderStatus.CANCELLED);
			return Flux.fromIterable(order.getItems())
					.concatMap(item -> productRepository.findById(item.getProductId())
							.flatMap(product -> {
								product.setQuantityAvailable(product.getQuantityAvailable() + item.getQuantity());
								ProductService.applyStockStatus(product);
								return productRepository.save(product);
							}))
					.then(orderRepository.save(order));
		});
	}

	/** Deletes the order (rule 5). 409 unless it's CANCELLED or DELIVERED. */
	public Mono<Void> delete(Integer id) {
		return getById(id).flatMap(order -> {
			if (order.getStatus() != OrderStatus.CANCELLED && order.getStatus() != OrderStatus.DELIVERED) {
				return Mono.error(conflict(
						"Order " + id + " is " + order.getStatus() + ". Only CANCELLED or DELIVERED orders can be deleted."));
			}
			return orderRepository.deleteById(id);
		});
	}

	/** Returns the highest saved ID plus one, or 1 for the first order. */
	private Mono<Integer> nextId() {
		return orderRepository.findFirstByOrderByOrderIdDesc()
				.map(last -> last.getOrderId() + 1)
				.defaultIfEmpty(1);
	}

	/** Rounds to cents, such as 103.49999 to 103.5. */
	private static double roundToCents(double amount) {
		return Math.round(amount * 100.0) / 100.0;
	}

	/** Builds a 400 error. */
	private static ResponseStatusException badRequest(String message) {
		return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
	}

	/** Builds a 409 error. */
	private static ResponseStatusException conflict(String message) {
		return new ResponseStatusException(HttpStatus.CONFLICT, message);
	}
}
