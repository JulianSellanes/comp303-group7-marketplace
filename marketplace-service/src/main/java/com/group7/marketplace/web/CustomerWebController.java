/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import com.group7.marketplace.model.Customer;
import com.group7.marketplace.service.CustomerService;
import com.group7.marketplace.service.OrderService;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

/** Customer Profiles pages. Everyone can register a customer. Editing and deleting are for admin only. */
@Controller
public class CustomerWebController {

	@Autowired
	private CustomerService customerService;

	@Autowired
	private OrderService orderService;

	/** Lists every customer. */
	@GetMapping("/customers")
	public Mono<String> list(Model model) {
		return customerService.getAll().collectList()
				.map(customers -> {
					model.addAttribute("customers", customers);
					return "customers/list";
				});
	}

	/** Shows one customer and their order history. An unknown ID goes back to the list with the 404 message. */
	@GetMapping("/customers/{id}")
	public Mono<String> details(@PathVariable("id") Integer id, Model model) {
		return customerService.getById(id)
				.flatMap(customer -> orderService.getByCustomer(id).collectList()
						.map(orders -> {
							model.addAttribute("customer", customer);
							model.addAttribute("orders", orders);
							return "customers/details";
						}))
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/customers", ex.getReason())));
	}

	/** Shows an empty form to register a customer. */
	@GetMapping("/customers/new")
	public String newForm(Model model) {
		model.addAttribute("customer", new Customer());
		return "customers/form";
	}

	/** Saves a new customer and opens their page, or shows the form again with the problems. */
	@PostMapping("/customers")
	public Mono<String> create(@Valid @ModelAttribute("customer") Customer customer, BindingResult result,
			Model model) {
		if (result.hasErrors()) {
			return Mono.just("customers/form");
		}
		return customerService.create(customer)
				.map(saved -> Redirects.withMessage("/customers/" + saved.getCustomerId(),
						"Customer " + saved.getCustomerId() + " saved."))
				.onErrorResume(ResponseStatusException.class, ex -> {
					model.addAttribute("error", ex.getReason());
					return Mono.just("customers/form");
				});
	}

	/** Shows the form filled in with one customer. */
	@GetMapping("/customers/{id}/edit")
	public Mono<String> editForm(@PathVariable("id") Integer id, Model model) {
		return customerService.getById(id)
				.map(customer -> {
					model.addAttribute("customer", customer);
					return "customers/form";
				})
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/customers", ex.getReason())));
	}

	/** Saves the changes and opens the customer's page, or shows the form again with the problems. */
	@PostMapping("/customers/{id}")
	public Mono<String> update(@PathVariable("id") Integer id, @Valid @ModelAttribute("customer") Customer customer,
			BindingResult result, Model model) {
		// The form has no ID field, and the template needs the ID to post back to this URL
		customer.setCustomerId(id);
		if (result.hasErrors()) {
			return Mono.just("customers/form");
		}
		return customerService.update(id, customer)
				.thenReturn(Redirects.withMessage("/customers/" + id, "Customer " + id + " saved."))
				.onErrorResume(ResponseStatusException.class, ex -> {
					model.addAttribute("error", ex.getReason());
					return Mono.just("customers/form");
				});
	}

	/** Deletes a customer and goes back to the list. A customer with orders gives the 409 message. */
	@PostMapping("/customers/{id}/delete")
	public Mono<String> delete(@PathVariable("id") Integer id) {
		return customerService.delete(id)
				.thenReturn(Redirects.withMessage("/customers", "Customer " + id + " deleted."))
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/customers", ex.getReason())));
	}
}
