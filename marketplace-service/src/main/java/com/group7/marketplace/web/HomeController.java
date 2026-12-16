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
import org.springframework.web.bind.annotation.GetMapping;

import com.group7.marketplace.service.CustomerService;
import com.group7.marketplace.service.OrderService;
import com.group7.marketplace.service.ProductService;
import com.group7.marketplace.service.SellerService;

import reactor.core.publisher.Mono;

/** The Home page. */
@Controller
public class HomeController {

	@Autowired
	private SellerService sellerService;

	@Autowired
	private ProductService productService;

	@Autowired
	private CustomerService customerService;

	@Autowired
	private OrderService orderService;

	/** Shows index.html with the number of sellers, products, customers and orders. */
	@GetMapping("/")
	public Mono<String> home(Model model) {
		// The four counts run at the same time, and the page shows once all of them are in
		return Mono.zip(sellerService.getAll().count(), productService.getAll().count(),
				customerService.getAll().count(), orderService.getAll().count())
				.map(counts -> {
					model.addAttribute("sellerCount", counts.getT1());
					model.addAttribute("productCount", counts.getT2());
					model.addAttribute("customerCount", counts.getT3());
					model.addAttribute("orderCount", counts.getT4());
					return "index";
				});
	}
}
