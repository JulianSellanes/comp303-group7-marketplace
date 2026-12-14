/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.group7.marketplace.model.Customer;
import com.group7.marketplace.model.CustomerOrder;
import com.group7.marketplace.model.OrderItem;
import com.group7.marketplace.model.OrderStatus;
import com.group7.marketplace.model.Product;
import com.group7.marketplace.model.ProductStatus;
import com.group7.marketplace.model.Seller;
import com.group7.marketplace.model.SellerStatus;
import com.group7.marketplace.repository.CustomerRepository;
import com.group7.marketplace.repository.OrderRepository;
import com.group7.marketplace.repository.ProductRepository;
import com.group7.marketplace.repository.SellerRepository;

import reactor.core.publisher.Mono;

/** Saves sample data at startup, but only when all four collections are empty. */
@Component
public class DataSeeder implements CommandLineRunner {

	@Autowired
	private SellerRepository sellerRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private OrderRepository orderRepository;

	/** Saves the samples in the background and prints how it went. */
	@Override
	public void run(String... args) {
		Mono.zip(sellerRepository.count(), productRepository.count(), customerRepository.count(),
				orderRepository.count())
				.flatMap(counts -> {
					long saved = counts.getT1() + counts.getT2() + counts.getT3() + counts.getT4();
					if (saved > 0) {
						return Mono.just("The database already has data, so no sample data was added.");
					}
					return sellerRepository.saveAll(sampleSellers())
							.thenMany(productRepository.saveAll(sampleProducts()))
							.thenMany(customerRepository.saveAll(sampleCustomers()))
							.thenMany(orderRepository.saveAll(sampleOrders()))
							.then(Mono.just("Sample data saved: 3 sellers, 9 products, 4 customers and 5 orders."));
				})
				.subscribe(
						message -> System.out.println(message),
						error -> System.out.println(
								"Sample data was not added because the database could not be reached: " + error.getMessage()));
	}

	/** Builds the three sample sellers. Prairie Books is INACTIVE. */
	private List<Seller> sampleSellers() {
		return List.of(
				seller(1, "Sofia Martin", "Maple Tech", "sofia.martin@example.com", "416-555-0101",
						"15 Market St, Toronto", LocalDate.of(2026, 9, 15), SellerStatus.ACTIVE),
				seller(2, "Liam Chen", "Northern Threads", "liam.chen@example.com", "604-555-0102",
						"88 Harbour Rd, Vancouver", LocalDate.of(2026, 10, 2), SellerStatus.ACTIVE),
				seller(3, "Ava Singh", "Prairie Books", "ava.singh@example.com", "403-555-0103",
						"310 Prairie Way, Calgary", LocalDate.of(2026, 8, 20), SellerStatus.INACTIVE));
	}

	/** Builds the nine sample products, including one OUT_OF_STOCK and one DISCONTINUED. */
	private List<Product> sampleProducts() {
		return List.of(
				product(1, "Wireless Mouse", "Compact wireless mouse with a USB receiver and a long battery life.",
						"Electronics", 24.99, 40, 1, ProductStatus.AVAILABLE),
				product(2, "USB-C Charger", "65 W USB-C wall charger for laptops, tablets and phones.",
						"Electronics", 34.50, 25, 1, ProductStatus.AVAILABLE),
				product(3, "Noise-Cancelling Headphones",
						"Over-ear Bluetooth headphones with noise cancelling and a 30-hour battery.", "Electronics",
						129.99, 0, 1, ProductStatus.OUT_OF_STOCK),
				product(4, "Wool Sweater", "Warm crew-neck sweater made of merino wool.",
						"Clothing", 59.00, 15, 2, ProductStatus.AVAILABLE),
				product(5, "Desk Lamp", "LED desk lamp with three brightness levels and an adjustable arm.",
						"Home", 45.00, 20, 1, ProductStatus.AVAILABLE),
				product(6, "Rain Jacket", "Light waterproof jacket with a hood that packs into its own pocket.",
						"Clothing", 89.99, 8, 2, ProductStatus.AVAILABLE),
				product(7, "Yoga Mat", "Non-slip 6 mm yoga mat with a carrying strap.",
						"Sports", 29.99, 30, 2, ProductStatus.AVAILABLE),
				product(8, "Building Blocks Set", "Set of 500 colourful building blocks for ages 6 and up.",
						"Toys", 39.99, 10, 2, ProductStatus.AVAILABLE),
				product(9, "Java Programming Book", "Beginner's guide to Java, from variables to classes.",
						"Books", 49.95, 12, 3, ProductStatus.DISCONTINUED));
	}

	/** Builds the four sample customers. Lucas Garcia has no orders and no country. */
	private List<Customer> sampleCustomers() {
		return List.of(
				customer(1, "Emma", "Brown", "emma.brown@example.com", "416-555-0201", "100 Main St", "Toronto", "Canada"),
				customer(2, "Noah", "Wilson", "noah.wilson@example.com", "514-555-0202", "25 Maple Ave", "Montreal", "Canada"),
				customer(3, "Olivia", "Taylor", "olivia.taylor@example.com", "613-555-0203", "8 River Rd", "Ottawa", "Canada"),
				customer(4, "Lucas", "Garcia", "lucas.garcia@example.com", "905-555-0204", "42 Lakeview Dr", "Mississauga", null));
	}

	/** Builds the five sample orders, one in each status. */
	private List<CustomerOrder> sampleOrders() {
		return List.of(
				order(1, 1, LocalDateTime.of(2026, 12, 1, 10, 12), "100 Main St, Toronto", OrderStatus.PLACED,
						item(1, "Wireless Mouse", 24.99, 2)),
				order(2, 2, LocalDateTime.of(2026, 12, 3, 14, 5), "25 Maple Ave, Montreal", OrderStatus.PROCESSING,
						item(4, "Wool Sweater", 59.00, 1),
						item(7, "Yoga Mat", 29.99, 1)),
				order(3, 3, LocalDateTime.of(2026, 12, 5, 9, 40), "8 River Rd, Ottawa", OrderStatus.SHIPPED,
						item(5, "Desk Lamp", 45.00, 1)),
				order(4, 1, LocalDateTime.of(2026, 12, 7, 16, 25), "100 Main St, Toronto", OrderStatus.DELIVERED,
						item(2, "USB-C Charger", 34.50, 1),
						item(8, "Building Blocks Set", 39.99, 2)),
				order(5, 2, LocalDateTime.of(2026, 12, 9, 11, 50), "25 Maple Ave, Montreal", OrderStatus.CANCELLED,
						item(6, "Rain Jacket", 89.99, 1)));
	}

	/** Builds one sample seller. */
	private Seller seller(Integer id, String sellerName, String businessName, String email, String phone,
			String businessAddress, LocalDate registrationDate, SellerStatus status) {
		Seller seller = new Seller();
		seller.setSellerId(id);
		seller.setSellerName(sellerName);
		seller.setBusinessName(businessName);
		seller.setEmail(email);
		seller.setPhone(phone);
		seller.setBusinessAddress(businessAddress);
		seller.setRegistrationDate(registrationDate);
		seller.setStatus(status);
		return seller;
	}

	/** Builds one sample product. */
	private Product product(Integer id, String productName, String description, String category, Double price,
			Integer quantityAvailable, Integer sellerId, ProductStatus status) {
		Product product = new Product();
		product.setProductId(id);
		product.setProductName(productName);
		product.setDescription(description);
		product.setCategory(category);
		product.setPrice(price);
		product.setQuantityAvailable(quantityAvailable);
		product.setSellerId(sellerId);
		product.setStatus(status);
		return product;
	}

	/** Builds one sample customer. */
	private Customer customer(Integer id, String firstName, String lastName, String email, String phone,
			String shippingAddress, String city, String country) {
		Customer customer = new Customer();
		customer.setCustomerId(id);
		customer.setFirstName(firstName);
		customer.setLastName(lastName);
		customer.setEmail(email);
		customer.setPhone(phone);
		customer.setShippingAddress(shippingAddress);
		customer.setCity(city);
		customer.setCountry(country);
		return customer;
	}

	/** Builds one sample order item with its subtotal. */
	private OrderItem item(Integer productId, String productName, Double unitPrice, Integer quantity) {
		OrderItem item = new OrderItem();
		item.setProductId(productId);
		item.setProductName(productName);
		item.setUnitPrice(unitPrice);
		item.setQuantity(quantity);
		item.setSubtotal(Math.round(unitPrice * quantity * 100.0) / 100.0);
		return item;
	}

	/** Builds one sample order with its total. */
	private CustomerOrder order(Integer id, Integer customerId, LocalDateTime orderDate, String shippingAddress,
			OrderStatus status, OrderItem... items) {
		double total = 0;
		for (OrderItem item : items) {
			total += item.getSubtotal();
		}
		CustomerOrder order = new CustomerOrder();
		order.setOrderId(id);
		order.setCustomerId(customerId);
		order.setItems(List.of(items));
		order.setTotalAmount(Math.round(total * 100.0) / 100.0);
		order.setOrderDate(orderDate);
		order.setShippingAddress(shippingAddress);
		order.setStatus(status);
		return order;
	}
}
