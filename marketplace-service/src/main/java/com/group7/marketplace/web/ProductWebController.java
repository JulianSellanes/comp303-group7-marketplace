/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.web;
import com.group7.marketplace.model.*; import com.group7.marketplace.service.*; import com.group7.marketplace.repository.SellerRepository;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid; import reactor.core.publisher.Mono;
@Controller @RequestMapping("/products")
public class ProductWebController {
 private final ProductService service; private final SellerService sellers;
 public ProductWebController(ProductService p,SellerService s){service=p;sellers=s;}
 private void categories(Model m){m.addAttribute("categories",new String[]{"Electronics","Clothing","Books","Home","Sports","Toys"});}
 @GetMapping public Mono<String> list(@RequestParam(required=false) String name,@RequestParam(required=false) String category,Model m){categories(m);m.addAttribute("name",name);m.addAttribute("category",category);return service.search(name,category).collectList().map(p->{m.addAttribute("products",p);return "products/list";});}
 @GetMapping("/by-seller") public Mono<String> bySeller(@RequestParam(required=false) Integer sellerId,Model m){m.addAttribute("sellerId",sellerId);return sellers.getAll().collectList().flatMap(ss->{m.addAttribute("sellers",ss);return (sellerId==null?reactor.core.publisher.Flux.<Product>empty():service.getBySeller(sellerId)).collectList().map(ps->{m.addAttribute("products",ps);return "products/by-seller";});});}
 @GetMapping("/new") public Mono<String> newForm(Model m){m.addAttribute("product",new Product());categories(m);return sellers.getAll().filter(s->s.getStatus()==SellerStatus.ACTIVE).collectList().map(ss->{m.addAttribute("sellers",ss);return "products/form";});}
 @GetMapping("/{id}") public Mono<String> details(@PathVariable Integer id,Model m){return service.getById(id).map(p->{m.addAttribute("product",p);return "products/details";});}
 @GetMapping("/{id}/edit") public Mono<String> edit(@PathVariable Integer id,Model m){categories(m);return Mono.zip(service.getById(id),sellers.getAll().collectList()).map(t->{m.addAttribute("product",t.getT1());m.addAttribute("sellers",t.getT2().stream().filter(s->s.getStatus()==SellerStatus.ACTIVE||s.getSellerId().equals(t.getT1().getSellerId())).toList());return "products/form";});}
 @PostMapping public Mono<String> create(@Valid @ModelAttribute Product product){return service.create(product).map(p->"redirect:/products/"+p.getProductId()).onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/products/new?error="+e.getReason()));}
 @PostMapping("/{id}") public Mono<String> update(@PathVariable Integer id,@Valid @ModelAttribute Product product){return service.update(id,product).thenReturn("redirect:/products/"+id).onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/products/"+id+"/edit?error="+e.getReason()));}
 @PostMapping("/{id}/delete") public Mono<String> delete(@PathVariable Integer id){return service.delete(id).thenReturn("redirect:/products").onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/products?error="+e.getReason()));}
}
