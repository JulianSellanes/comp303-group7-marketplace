/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import com.group7.marketplace.service.*;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class HomeController {

    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

    private final SellerService sellers; private final ProductService products; private final CustomerService customers; private final OrderService orders;
    public HomeController(SellerService sellers, ProductService products, CustomerService customers, OrderService orders) { this.sellers=sellers; this.products=products; this.customers=customers; this.orders=orders; }

    @GetMapping("/")
    public Mono<String> home(Model model) {
        return Mono.zip(
                countOrUnavailable("sellers", sellers.count()),
                countOrUnavailable("products", products.count()),
                countOrUnavailable("customers", customers.count()),
                countOrUnavailable("orders", orders.count())
        ).map(counts -> {
            model.addAttribute("sellerCount",counts.getT1()); model.addAttribute("productCount",counts.getT2());
            model.addAttribute("customerCount",counts.getT3()); model.addAttribute("orderCount",counts.getT4());
            model.addAttribute("dashboardUnavailable", counts.getT1()<0 || counts.getT2()<0 || counts.getT3()<0 || counts.getT4()<0);
            return "index";
        });
    }

    private Mono<Long> countOrUnavailable(String collection, Mono<Long> count) {
        return count.onErrorResume(error -> {
            logger.error("Could not load the {} dashboard count from MongoDB.", collection, error);
            return Mono.just(-1L);
        });
    }
}
