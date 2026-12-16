/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.group7.marketplace.model.Customer;
import com.group7.marketplace.model.CustomerOrder;
import com.group7.marketplace.model.OrderItem;
import com.group7.marketplace.model.OrderStatusRequest;
import com.group7.marketplace.model.Product;
import com.group7.marketplace.model.ProductStatus;
import com.group7.marketplace.service.CustomerService;
import com.group7.marketplace.service.OrderService;
import com.group7.marketplace.service.ProductService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Place Orders and Order History pages. Moving the status and deleting are for admin only. */
@Controller
public class OrderWebController {

	@Autowired
	private OrderService orderService;

	@Autowired
	private CustomerService customerService;

	@Autowired
	private ProductService productService;

	/** Order History: every order, newest first, or only one customer's when the filter is used. */
	@GetMapping("/orders")
	public Mono<String> list(@RequestParam(name = "customerId", required = false) Integer customerId,
			Model model) {
		model.addAttribute("customerId", customerId);
		Flux<CustomerOrder> orders = customerId == null ? orderService.getAll()
				: orderService.getByCustomer(customerId);
		return Mono.zip(orders.collectList(), customerNames())
				.map(results -> {
					model.addAttribute("orders", results.getT1());
					model.addAttribute("customerNames", results.getT2());
					return "orders/list";
				})
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/orders", ex.getReason())));
	}

	/** Shows one order with its items, total and buttons. An unknown ID goes back to Order History. */
	@GetMapping("/orders/{id}")
	public Mono<String> details(@PathVariable("id") Integer id, Model model) {
		return orderService.getById(id)
				.flatMap(order -> customerService.getById(order.getCustomerId())
						.map(customer -> {
							model.addAttribute("order", order);
							model.addAttribute("customer", customer);
							return "orders/details";
						}))
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/orders", ex.getReason())));
	}

	/** Place Orders: a customer drop-down and a quantity box for every AVAILABLE product. */
	@GetMapping("/orders/new")
	public Mono<String> newForm(@RequestParam(name = "customerId", required = false) Integer customerId,
			Model model) {
		// A customer's page links here with ?customerId=, which picks that customer in the drop-down
		CustomerOrder form = new CustomerOrder();
		form.setCustomerId(customerId);
		return showOrderForm(form, model);
	}

	/** Places the order with the rows that have a quantity. A refused order shows the form again. */
	@PostMapping("/orders")
	public Mono<String> placeOrder(@ModelAttribute("order") CustomerOrder form, BindingResult result,
			Model model) {
		// The form has no @Valid, since the rows left at 0 would fail @Positive. Binding only fails for a
		// quantity that isn't a whole number.
		if (result.hasErrors()) {
			model.addAttribute("error", "Quantities must be whole numbers.");
			return showOrderForm(form, model);
		}
		CustomerOrder order = new CustomerOrder();
		order.setCustomerId(form.getCustomerId());
		order.setShippingAddress(form.getShippingAddress());
		// The rows left at 0 or empty aren't part of the order. OrderService checks everything else.
		for (OrderItem row : form.getItems()) {
			if (row.getQuantity() != null && row.getQuantity() != 0) {
				order.getItems().add(row);
			}
		}
		return orderService.placeOrder(order)
				.map(saved -> Redirects.withMessage("/orders/" + saved.getOrderId(),
						"Order " + saved.getOrderId() + " placed."))
				.onErrorResume(ResponseStatusException.class, ex -> {
					model.addAttribute("error", ex.getReason());
					return showOrderForm(form, model);
				});
	}

	/** Moves the order to the status its button sends. OrderService refuses anything but one step forward. */
	@PostMapping("/orders/{id}/status")
	public Mono<String> updateStatus(@PathVariable("id") Integer id,
			@ModelAttribute("statusRequest") OrderStatusRequest request) {
		return orderService.updateStatus(id, request)
				.map(order -> Redirects.withMessage("/orders/" + id,
						"Order " + id + " is now " + order.getStatus() + "."))
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/orders/" + id, ex.getReason())));
	}

	/** Cancels the order, which puts its units back in stock. Only while it's PLACED or PROCESSING. */
	@PostMapping("/orders/{id}/cancel")
	public Mono<String> cancel(@PathVariable("id") Integer id) {
		return orderService.cancel(id)
				.thenReturn(Redirects.withMessage("/orders/" + id, "Order " + id + " cancelled."))
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/orders/" + id, ex.getReason())));
	}

	/** Deletes a CANCELLED or DELIVERED order and goes back to Order History. */
	@PostMapping("/orders/{id}/delete")
	public Mono<String> delete(@PathVariable("id") Integer id) {
		return orderService.delete(id)
				.thenReturn(Redirects.withMessage("/orders", "Order " + id + " deleted."))
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/orders/" + id, ex.getReason())));
	}

	/** Fills the Place Orders form with one row per AVAILABLE product, keeping any quantity typed before. */
	private Mono<String> showOrderForm(CustomerOrder form, Model model) {
		// The quantities typed before, by product ID. The rows are rebuilt from the products that are
		// AVAILABLE now, so each quantity stays with its own product even if the list changed.
		Map<Integer, Integer> typed = new HashMap<>();
		for (OrderItem row : form.getItems()) {
			if (row.getProductId() != null && row.getQuantity() != null) {
				typed.put(row.getProductId(), row.getQuantity());
			}
		}
		Mono<List<Product>> available = productService.getAll()
				.filter(product -> product.getStatus() == ProductStatus.AVAILABLE)
				.collectList();
		return Mono.zip(available, customerNames())
				.map(results -> {
					List<OrderItem> rows = new ArrayList<>();
					for (Product product : results.getT1()) {
						OrderItem row = new OrderItem();
						row.setProductId(product.getProductId());
						row.setQuantity(typed.getOrDefault(product.getProductId(), 0));
						rows.add(row);
					}
					form.setItems(rows);
					model.addAttribute("order", form);
					model.addAttribute("products", results.getT1());
					model.addAttribute("customerNames", results.getT2());
					return "orders/new";
				});
	}

	/** Maps each customer ID to "First Last", in the order MongoDB returns them, for the drop-downs. */
	private Mono<Map<Integer, String>> customerNames() {
		return customerService.getAll().collectMap(Customer::getCustomerId,
				customer -> customer.getFirstName() + " " + customer.getLastName(), LinkedHashMap::new);
	}
}
