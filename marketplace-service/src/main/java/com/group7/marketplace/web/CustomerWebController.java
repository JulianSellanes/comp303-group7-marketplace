/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.web;
import com.group7.marketplace.model.Customer; import com.group7.marketplace.service.CustomerService; import com.group7.marketplace.service.OrderService;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid; import reactor.core.publisher.Mono;
@Controller @RequestMapping("/customers")
public class CustomerWebController {
 private final CustomerService service; private final OrderService orders;
 public CustomerWebController(CustomerService s,OrderService o){service=s;orders=o;}
    // Loads all customers for the profile list.
 @GetMapping public Mono<String> list(Model m){return service.getAll().collectList().map(cs->{m.addAttribute("customers",cs);return "customers/list";});}
    // Prepares a blank customer registration form.
 @GetMapping("/new") public String newForm(Model m){m.addAttribute("customer",new Customer());return "customers/form";}
    // Loads a customer and their order history.
 @GetMapping("/{id}") public Mono<String> details(@PathVariable Integer id,Model m){return Mono.zip(service.getById(id),orders.getByCustomer(id).collectList()).map(t->{m.addAttribute("customer",t.getT1());m.addAttribute("orders",t.getT2());return "customers/details";});}
    // Loads the selected customer into the edit form.
 @GetMapping("/{id}/edit") public Mono<String> edit(@PathVariable Integer id,Model m){return service.getById(id).map(c->{m.addAttribute("customer",c);return "customers/form";});}
    // Validates and saves a customer form submission.
 @PostMapping public Mono<String> create(@Valid @ModelAttribute Customer customer,BindingResult errors){if(errors.hasErrors())return Mono.just("customers/form");return service.create(customer).map(c->"redirect:/customers/"+c.getCustomerId()).onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/customers/new?error="+e.getReason()));}
    // Validates and saves changes to the selected customer.
 @PostMapping("/{id}") public Mono<String> update(@PathVariable Integer id,@Valid @ModelAttribute Customer c,BindingResult errors){c.setCustomerId(id);if(errors.hasErrors())return Mono.just("customers/form");return service.update(id,c).thenReturn("redirect:/customers/"+id).onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/customers/"+id+"/edit?error="+e.getReason()));}
    // Deletes the selected customer and reports service errors.
 @PostMapping("/{id}/delete") public Mono<String> delete(@PathVariable Integer id){return service.delete(id).thenReturn("redirect:/customers").onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/customers?error="+e.getReason()));}
}
