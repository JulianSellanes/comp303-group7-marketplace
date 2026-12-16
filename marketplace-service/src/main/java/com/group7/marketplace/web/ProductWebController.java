/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.web;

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

import com.group7.marketplace.model.Product;
import com.group7.marketplace.model.Seller;
import com.group7.marketplace.model.SellerStatus;
import com.group7.marketplace.service.ProductService;
import com.group7.marketplace.service.SellerService;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

/** Manage Products and View Products by Seller pages. Adding, editing and deleting are for admin only. */
@Controller
public class ProductWebController {

	// The six categories Product accepts, in the order the drop-downs show them
	private static final List<String> CATEGORIES = List.of("Electronics", "Clothing", "Books", "Home", "Sports",
			"Toys");

	@Autowired
	private ProductService productService;

	@Autowired
	private SellerService sellerService;

	/** Lists the products, narrowed by the search form's name and category when they're filled in. */
	@GetMapping("/products")
	public Mono<String> list(@RequestParam(name = "name", required = false) String name,
			@RequestParam(name = "category", required = false) String category, Model model) {
		// The search form keeps what was searched
		model.addAttribute("searchName", name);
		model.addAttribute("searchCategory", category);
		model.addAttribute("categories", CATEGORIES);
		return Mono.zip(productService.search(name, category).collectList(), sellerNames())
				.map(results -> {
					model.addAttribute("products", results.getT1());
					model.addAttribute("sellerNames", results.getT2());
					return "products/list";
				});
	}

	/** Shows one product and its seller. An unknown ID goes back to the list with the 404 message. */
	@GetMapping("/products/{id}")
	public Mono<String> details(@PathVariable("id") Integer id, Model model) {
		return productService.getById(id)
				.flatMap(product -> sellerService.getById(product.getSellerId())
						.map(seller -> {
							model.addAttribute("product", product);
							model.addAttribute("seller", seller);
							return "products/details";
						}))
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/products", ex.getReason())));
	}

	/** View Products by Seller: a drop-down of every seller, and the products of the one picked. */
	@GetMapping("/products/by-seller")
	public Mono<String> bySeller(@RequestParam(name = "sellerId", required = false) Integer sellerId, Model model) {
		model.addAttribute("sellerId", sellerId);
		// Until a seller is picked, the table stays empty
		Mono<List<Product>> products = sellerId == null ? Mono.just(List.of())
				: productService.getBySeller(sellerId).collectList();
		return Mono.zip(sellerService.getAll().collectList(), products)
				.map(results -> {
					model.addAttribute("sellers", results.getT1());
					model.addAttribute("products", results.getT2());
					return "products/by-seller";
				})
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/products/by-seller", ex.getReason())));
	}

	/** Shows an empty form to add a product. */
	@GetMapping("/products/new")
	public Mono<String> newForm(Model model) {
		Product product = new Product();
		model.addAttribute("product", product);
		return showForm(product, model);
	}

	/** Saves a new product and opens its page, or shows the form again with the problems. */
	@PostMapping("/products")
	public Mono<String> create(@Valid @ModelAttribute("product") Product product, BindingResult result,
			Model model) {
		if (result.hasErrors()) {
			return showForm(product, model);
		}
		return productService.create(product)
				.map(saved -> Redirects.withMessage("/products/" + saved.getProductId(),
						"Product " + saved.getProductId() + " saved."))
				.onErrorResume(ResponseStatusException.class, ex -> {
					model.addAttribute("error", ex.getReason());
					return showForm(product, model);
				});
	}

	/** Shows the form filled in with one product. */
	@GetMapping("/products/{id}/edit")
	public Mono<String> editForm(@PathVariable("id") Integer id, Model model) {
		return productService.getById(id)
				.flatMap(product -> {
					model.addAttribute("product", product);
					return showForm(product, model);
				})
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/products", ex.getReason())));
	}

	/** Saves the changes and opens the product's page, or shows the form again with the problems. */
	@PostMapping("/products/{id}")
	public Mono<String> update(@PathVariable("id") Integer id, @Valid @ModelAttribute("product") Product product,
			BindingResult result, Model model) {
		// The form has no ID field, and the template needs the ID to post back to this URL
		product.setProductId(id);
		if (result.hasErrors()) {
			return showForm(product, model);
		}
		return productService.update(id, product)
				.thenReturn(Redirects.withMessage("/products/" + id, "Product " + id + " saved."))
				.onErrorResume(ResponseStatusException.class, ex -> {
					model.addAttribute("error", ex.getReason());
					return showForm(product, model);
				});
	}

	/** Deletes a product and goes back to the list. Old orders keep their own copy of it. */
	@PostMapping("/products/{id}/delete")
	public Mono<String> delete(@PathVariable("id") Integer id) {
		return productService.delete(id)
				.thenReturn(Redirects.withMessage("/products", "Product " + id + " deleted."))
				.onErrorResume(ResponseStatusException.class,
						ex -> Mono.just(Redirects.withError("/products", ex.getReason())));
	}

	/** Adds the form's drop-downs and returns its name. The sellers are the ACTIVE ones plus the product's own. */
	private Mono<String> showForm(Product product, Model model) {
		model.addAttribute("categories", CATEGORIES);
		return sellerService.getAll()
				.filter(seller -> seller.getStatus() == SellerStatus.ACTIVE
						|| seller.getSellerId().equals(product.getSellerId()))
				.collectList()
				.map(sellers -> {
					model.addAttribute("sellers", sellers);
					return "products/form";
				});
	}

	/** Maps each seller ID to the business name, for the Seller column of the list. */
	private Mono<Map<Integer, String>> sellerNames() {
		return sellerService.getAll().collectMap(Seller::getSellerId, Seller::getBusinessName);
	}
}
