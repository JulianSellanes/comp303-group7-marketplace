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

import com.group7.marketplace.model.Seller;
import com.group7.marketplace.service.ProductService;
import com.group7.marketplace.service.SellerService;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

/** Manage Sellers pages. Adding, editing and deleting are for admin only, see SecurityConfig. */
@Controller
public class SellerWebController {

	@Autowired
	private SellerService sellerService;

	@Autowired
	private ProductService productService;

	/** Lists every seller. */
	@GetMapping("/sellers")
	public Mono<String> list(Model model) {
		return sellerService.getAll().collectList()
				.map(sellers -> {
					model.addAttribute("sellers", sellers);
					return "sellers/list";
				});
	}

	/** Shows one seller and their products. An unknown ID goes back to the list with the 404 message. */
	@GetMapping("/sellers/{id}")
	public Mono<String> details(@PathVariable("id") Integer id, Model model) {
		return sellerService.getById(id)
				.flatMap(seller -> productService.getBySeller(id).collectList()
						.map(products -> {
							model.addAttribute("seller", seller);
							model.addAttribute("products", products);
							return "sellers/details";
						}))
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/sellers", ex.getReason())));
	}

	/** Shows an empty form to add a seller. */
	@GetMapping("/sellers/new")
	public String newForm(Model model) {
		model.addAttribute("seller", new Seller());
		return "sellers/form";
	}

	/** Saves a new seller and opens their page, or shows the form again with the problems. */
	@PostMapping("/sellers")
	public Mono<String> create(@Valid @ModelAttribute("seller") Seller seller, BindingResult result, Model model) {
		if (result.hasErrors()) {
			return Mono.just("sellers/form");
		}
		return sellerService.create(seller)
				.map(saved -> Redirects.withMessage("/sellers/" + saved.getSellerId(),
						"Seller " + saved.getSellerId() + " saved."))
				.onErrorResume(ResponseStatusException.class, ex -> {
					model.addAttribute("error", ex.getReason());
					return Mono.just("sellers/form");
				});
	}

	/** Shows the form filled in with one seller. */
	@GetMapping("/sellers/{id}/edit")
	public Mono<String> editForm(@PathVariable("id") Integer id, Model model) {
		return sellerService.getById(id)
				.map(seller -> {
					model.addAttribute("seller", seller);
					return "sellers/form";
				})
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/sellers", ex.getReason())));
	}

	/** Saves the changes and opens the seller's page, or shows the form again with the problems. */
	@PostMapping("/sellers/{id}")
	public Mono<String> update(@PathVariable("id") Integer id, @Valid @ModelAttribute("seller") Seller seller,
			BindingResult result, Model model) {
		// The form has no ID field, and the template needs the ID to post back to this URL
		seller.setSellerId(id);
		if (result.hasErrors()) {
			return Mono.just("sellers/form");
		}
		return sellerService.update(id, seller)
				.thenReturn(Redirects.withMessage("/sellers/" + id, "Seller " + id + " saved."))
				.onErrorResume(ResponseStatusException.class, ex -> {
					model.addAttribute("error", ex.getReason());
					return Mono.just("sellers/form");
				});
	}

	/** Deletes a seller and goes back to the list. A seller who still has products gives the 409 message. */
	@PostMapping("/sellers/{id}/delete")
	public Mono<String> delete(@PathVariable("id") Integer id) {
		return sellerService.delete(id)
				.thenReturn(Redirects.withMessage("/sellers", "Seller " + id + " deleted."))
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/sellers", ex.getReason())));
	}
}
