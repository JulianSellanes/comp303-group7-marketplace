/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.web;
import java.util.*; import com.group7.marketplace.model.*; import com.group7.marketplace.service.*;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
@Controller @RequestMapping("/orders")
public class OrderWebController {
 private final OrderService service; private final CustomerService customers; private final ProductService products;
 public OrderWebController(OrderService o,CustomerService c,ProductService p){service=o;customers=c;products=p;}
    // Loads recent orders and applies the optional customer filter.
 @GetMapping public Mono<String> list(@RequestParam(required=false) Integer customerId,Model m){m.addAttribute("customerId",customerId);return Mono.zip(service.getAll().collectList(),customers.getAll().collectList()).map(t->{m.addAttribute("orders",customerId==null?t.getT1():t.getT1().stream().filter(o->customerId.equals(o.getCustomerId())).toList());m.addAttribute("customers",t.getT2());return "orders/list";});}
    // Prepares the order form with customers and available products.
 @GetMapping("/new") public Mono<String> newForm(Model m){return Mono.zip(customers.getAll().collectList(),products.getAll().filter(p->p.getStatus()==ProductStatus.AVAILABLE).collectList()).map(t->{CustomerOrder o=new CustomerOrder();List<OrderItem> items=new ArrayList<>();t.getT2().forEach(p->{OrderItem i=new OrderItem();i.setProductId(p.getProductId());i.setProductName(p.getProductName());i.setUnitPrice(p.getPrice());i.setQuantity(0);items.add(i);});o.setItems(items);m.addAttribute("order",o);m.addAttribute("customers",t.getT1());m.addAttribute("products",t.getT2());return "orders/new";});}
    // Loads one order for its details page.
 @GetMapping("/{id}") public Mono<String> details(@PathVariable Integer id,Model m){return service.getById(id).map(o->{m.addAttribute("order",o);return "orders/details";});}
    // Removes zero-quantity rows and submits the order.
 @PostMapping public Mono<String> create(@ModelAttribute CustomerOrder order){order.setItems(order.getItems().stream().filter(i->i.getQuantity()!=null&&i.getQuantity()>0).toList());return service.placeOrder(order).map(o->"redirect:/orders/"+o.getOrderId()).onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/orders/new?error="+e.getReason()));}
    // Submits the requested next order status.
 @PostMapping("/{id}/status") public Mono<String> status(@PathVariable Integer id,@RequestParam OrderStatus status){OrderStatusRequest r=new OrderStatusRequest();r.setStatus(status);return service.updateStatus(id,r).thenReturn("redirect:/orders/"+id).onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/orders/"+id+"?error="+e.getReason()));}
    // Cancels the order and reports service errors.
 @PostMapping("/{id}/cancel") public Mono<String> cancel(@PathVariable Integer id){return service.cancel(id).thenReturn("redirect:/orders/"+id).onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/orders/"+id+"?error="+e.getReason()));}
    // Deletes the selected order and reports service errors.
 @PostMapping("/{id}/delete") public Mono<String> delete(@PathVariable Integer id){return service.delete(id).thenReturn("redirect:/orders").onErrorResume(ResponseStatusException.class,e->Mono.just("redirect:/orders?error="+e.getReason()));}
}
