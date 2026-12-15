/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.web;
import com.group7.marketplace.model.Seller; import com.group7.marketplace.service.*; import com.group7.marketplace.service.ProductService;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException; import jakarta.validation.Valid; import reactor.core.publisher.Mono;
@Controller @RequestMapping("/sellers")
public class SellerWebController {
 private final SellerService service; private final ProductService products;
 public SellerWebController(SellerService s,ProductService p){service=s;products=p;}
 @GetMapping public Mono<String> list(Model m){return service.getAll().collectList().map(x->{m.addAttribute("sellers",x);return "sellers/list";});}
 @GetMapping("/new") public String createForm(Model m){m.addAttribute("seller",new Seller());return "sellers/form";}
 @GetMapping("/{id}") public Mono<String> details(@PathVariable Integer id,Model m){return service.getById(id).flatMap(s->products.getBySeller(id).collectList().map(ps->{m.addAttribute("seller",s);m.addAttribute("products",ps);return "sellers/details";}));}
 @GetMapping("/{id}/edit") public Mono<String> edit(@PathVariable Integer id,Model m){return service.getById(id).map(s->{m.addAttribute("seller",s);return "sellers/form";});}
 @PostMapping public Mono<String> create(@Valid @ModelAttribute Seller seller){return service.create(seller).map(s->"redirect:/sellers/"+s.getSellerId()).onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/sellers/new?error="+e.getReason()));}
 @PostMapping("/{id}") public Mono<String> update(@PathVariable Integer id,@Valid @ModelAttribute Seller seller){return service.update(id,seller).map(s->"redirect:/sellers/"+id).onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/sellers/"+id+"/edit?error="+e.getReason()));}
 @PostMapping("/{id}/delete") public Mono<String> delete(@PathVariable Integer id){return service.delete(id).thenReturn("redirect:/sellers").onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/sellers?error="+e.getReason()));}
}
