/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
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

	/** Builds the nine sample products and their images, including one OUT_OF_STOCK and one DISCONTINUED. */
	private List<Product> sampleProducts() {
		return List.of(
				product(1, "Wireless Mouse", "Compact wireless mouse with a USB receiver and a long battery life.",
						"Electronics", 24.99, 40, 1, ProductStatus.AVAILABLE,
						"https://imgs.search.brave.com/UTk1157B1NN_kt-9aQjaGM6DyqNsWL72_N60FMGnYfo/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9weXhp/cy5ueW1hZy5jb20v/djEvaW1ncy80NWMv/MWRkL2VkOGRiZGI0/NTIyNzQ5YWM3YWEz/Yzc4ODFjZDE0OWQy/OTYucnNxdWFyZS53/NjAwLmpwZw"),
				product(2, "USB-C Charger", "65 W USB-C wall charger for laptops, tablets and phones.",
						"Electronics", 34.50, 25, 1, ProductStatus.AVAILABLE,
						"https://imgs.search.brave.com/mUI0VU6XH2oIfh-L4-sy7etuW_GAVB56TJmmApyHOkY/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9waXNj/ZXMuYmJ5c3RhdGlj/LmNvbS9pbWFnZTIv/QmVzdEJ1eV9VUy9p/bWFnZXMvcHJvZHVj/dHMvMWNjY2M0ZTct/YzAyZi00MDhiLWFj/NWQtYWRjYzM5ZTVk/ZGRmLmpwZw"),
				product(3, "Noise-Cancelling Headphones",
						"Over-ear Bluetooth headphones with noise cancelling and a 30-hour battery.", "Electronics",
						129.99, 0, 1, ProductStatus.OUT_OF_STOCK,
						"https://imgs.search.brave.com/xXyAbpuorXecO6soPlxx4zk5pKPKqsg1nh2gxtMiRXA/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9pNS53/YWxtYXJ0aW1hZ2Vz/LmNvbS9zZW8vQm9z/ZS1RdWlldENvbWZv/cnQtSGVhZHBob25l/cy1Ob2lzZS1DYW5j/ZWxsaW5nLU92ZXIt/RWFyLVdpcmVsZXNz/LUJsdWV0b290aC1I/ZWFkcGhvbmVzLUJs/YWNrXzNhNjA2ZTI2/LWRlMDItNDA2OS1i/ODliLWI3ZmE2YTM5/Y2U5YS4xZmEzMjdk/ZjYzMGZiOWM5Nzk3/NWVlN2YxYmI1ZDcy/ZS5qcGVnP29kbkhl/aWdodD01NzYmb2Ru/V2lkdGg9NTc2Jm9k/bkJnPUZGRkZGRg"),
				product(4, "Wool Sweater", "Warm crew-neck sweater made of merino wool.",
						"Clothing", 59.00, 15, 2, ProductStatus.AVAILABLE,
						"https://imgs.search.brave.com/qxLt8hnUSQt57J2CXi5V9J4OggYveCFwQrvw1nJWSAM/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9pbWFn/ZS5obS5jb20vYXNz/ZXRzL2htL2EzL2E1/L2EzYTVkM2MyY2Zh/NzQ3MjFmMmUyYzQ1/NWVjZDM0MDFhYjk4/MDIxZDguanBn"),
				product(5, "Desk Lamp", "LED desk lamp with three brightness levels and an adjustable arm.",
						"Home", 45.00, 20, 1, ProductStatus.AVAILABLE,
						"https://imgs.search.brave.com/hVDhuQu6LpmF6n6UTpbBVnMUBuNmRF_AjdCC-Skkdvg/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly93d3cu/bGFtcHNleHBvLmNv/bS9jZG4vc2hvcC9m/aWxlcy82MTM4MDhf/ZDk2NzdiZmQtMWUy/Yi00NTNhLWE4MTYt/ZTQ4MmY3Mjk0MjY0/XzUxMng1MTIuanBn/P3Y9MTc5MTUyOTg2/NQ"),
				product(6, "Rain Jacket", "Light waterproof jacket with a hood that packs into its own pocket.",
						"Clothing", 89.99, 8, 2, ProductStatus.AVAILABLE,
						"https://imgs.search.brave.com/-m8cksm782v4t-6_FosvolZhDvV6hYcojmhyi9akbpU/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9tLm1l/ZGlhLWFtYXpvbi5j/b20vaW1hZ2VzL0kv/NzFtMFR0MXlNWkwu/anBn"),
				product(7, "Yoga Mat", "Non-slip 6 mm yoga mat with a carrying strap.",
						"Sports", 29.99, 30, 2, ProductStatus.AVAILABLE,
						"https://imgs.search.brave.com/HJJsrMqQ96pFg9JV97tYEJc19_gjzuoupHLbiYrAeks/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly95b2xv/aGF5b2dhLmNvbS9j/ZG4vc2hvcC9maWxl/cy9BdXJhLUNvcmst/WW9nYS1NYXQuanBn/P3Y9MTY5NTkxMTQx/MyZ3aWR0aD0yMDAw"),
				product(8, "Building Blocks Set", "Set of 500 colourful building blocks for ages 6 and up.",
						"Toys", 39.99, 10, 2, ProductStatus.AVAILABLE,
						"https://imgs.search.brave.com/cl3y11hUoRslfvDhrqV0u7sbocKMfAT5ir4m80HaZmQ/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly93d3cu/YmVsbGFsdW5hdG95/cy5jb20vY2RuL3No/b3AvZmlsZXMvY29s/b3JlZC1idWlsZGlu/Zy1ibG9ja3MtODVw/Yy1zZXQtMjAxMDky/MTAwMS0xX2VmNGJk/YjI0LWUzM2MtNDRi/OC05NzYwLWMzODcw/NDQyMDgxNS5qcGc_/dj0xNzY4NDM2NzI3/JndpZHRoPTEwODA"),
				product(9, "Java Programming Book", "Beginner's guide to Java, from variables to classes.",
						"Books", 49.95, 12, 3, ProductStatus.DISCONTINUED,
						"https://imgs.search.brave.com/EcyThAW20RRsPxLwsyUCLLhZL3ZXJruQ7i78ZlbpVFg/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9jZG4u/c2hvcGlmeS5jb20v/cy9maWxlcy8xLzA2/NzQvNTQzMy83MjY1/L2ZpbGVzLzk3ODEz/OTQyODkyNDBfcDAu/anBnP3Y9MTc2NTI2/NjM1NyZ3aWR0aD00/MjImaGVpZ2h0PTUz/MCZjcm9wPWNlbnRl/cg"));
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
			Integer quantityAvailable, Integer sellerId, ProductStatus status, String imageUrl) {
		Product product = new Product();
		product.setProductId(id);
		product.setProductName(productName);
		product.setDescription(description);
		product.setCategory(category);
		product.setPrice(price);
		product.setQuantityAvailable(quantityAvailable);
		product.setImageUrl(imageUrl);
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
