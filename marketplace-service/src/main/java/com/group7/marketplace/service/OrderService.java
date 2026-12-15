/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.service;
import java.time.LocalDateTime;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.group7.marketplace.model.*;
import com.group7.marketplace.repository.*;
import reactor.core.publisher.*;
@Service
public class OrderService {
 private final OrderRepository repo; private final CustomerRepository customers; private final ProductRepository products; private final ProductService productService;
 public OrderService(OrderRepository r,CustomerRepository c,ProductRepository p,ProductService ps){repo=r;customers=c;products=p;productService=ps;}
 // Returns all orders with the newest order first.
 public Flux<CustomerOrder> getAll(){return repo.findAll(Sort.by(Sort.Direction.DESC,"orderDate"));}
 // Counts saved orders for the dashboard.
 public Mono<Long> count(){return repo.count();}
 // Finds one order or reports that its ID is missing.
 public Mono<CustomerOrder> getById(Integer id){return repo.findById(id).switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,"Order "+id+" was not found.")));}
 // Returns a customer's orders or reports that the customer is missing.
 public Flux<CustomerOrder> getByCustomer(Integer id){return customers.existsById(id).flatMapMany(ok->ok?repo.findByCustomerIdOrderByOrderDateDesc(id):Flux.error(new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer "+id+" was not found.")));}
 // Validates every order item, reserves stock, calculates totals, and saves the order.
 public Mono<CustomerOrder> placeOrder(CustomerOrder order){
  List<OrderItem> items=order.getItems();
  if(items==null||items.isEmpty())return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,"At least one order item is required."));
  if(items.stream().map(OrderItem::getProductId).distinct().count()!=items.size())return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,"A product may appear only once in an order."));
  return customers.findById(order.getCustomerId()).switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,"Customer "+order.getCustomerId()+" was not found."))).flatMap(customer->Flux.fromIterable(items).flatMap(i->products.findById(i.getProductId()).switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,"Product "+i.getProductId()+" was not found.")))).collectList().flatMap(found->{
   for(OrderItem i:items){Product p=found.stream().filter(x->x.getProductId().equals(i.getProductId())).findFirst().orElseThrow();if(p.getStatus()!=ProductStatus.AVAILABLE) return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,p.getProductName()+" is not available."));if(i.getQuantity()>p.getQuantityAvailable())return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,"Only "+p.getQuantityAvailable()+" units of "+p.getProductName()+" are left."));}
   Map<Integer,Product> byId=new HashMap<>();found.forEach(p->byId.put(p.getProductId(),p));double total=0;
   for(OrderItem i:items){Product p=byId.get(i.getProductId());double sub=BigDecimal.valueOf(p.getPrice()).multiply(BigDecimal.valueOf(i.getQuantity())).setScale(2,java.math.RoundingMode.HALF_UP).doubleValue();i.setProductName(p.getProductName());i.setUnitPrice(p.getPrice());i.setSubtotal(sub);total+=sub;p.setQuantityAvailable(p.getQuantityAvailable()-i.getQuantity());productService.applyStockStatus(p);}
   order.setTotalAmount(BigDecimal.valueOf(total).setScale(2,java.math.RoundingMode.HALF_UP).doubleValue());order.setOrderDate(LocalDateTime.now());order.setStatus(OrderStatus.PLACED);if(order.getShippingAddress()==null||order.getShippingAddress().isBlank())order.setShippingAddress(customer.getShippingAddress()+", "+customer.getCity());
   return Flux.fromIterable(found).flatMap(products::save).then(repo.findFirstByOrderByOrderIdDesc().defaultIfEmpty(new CustomerOrder()).map(last->{order.setOrderId(last.getOrderId()==null?1:last.getOrderId()+1);return order;})).flatMap(repo::save);
  }));
 }
 // Changes the shipping address while the order can still be edited.
 public Mono<CustomerOrder> updateShippingAddress(Integer id,OrderUpdateRequest req){return getById(id).flatMap(o->{if(o.getStatus()!=OrderStatus.PLACED&&o.getStatus()!=OrderStatus.PROCESSING)return conflict("Order "+id+" can no longer be edited.");o.setShippingAddress(req.getShippingAddress());return repo.save(o);});}
 // Advances the order exactly one step through its allowed statuses.
 public Mono<CustomerOrder> updateStatus(Integer id,OrderStatusRequest req){return getById(id).flatMap(o->{OrderStatus next=switch(o.getStatus()){case PLACED->OrderStatus.PROCESSING;case PROCESSING->OrderStatus.SHIPPED;case SHIPPED->OrderStatus.DELIVERED;default->null;};if(next==null||req.getStatus()!=next)return conflict("Order "+id+" cannot go from "+o.getStatus()+" to "+req.getStatus()+".");o.setStatus(next);return repo.save(o);});}
 // Cancels an eligible order and returns remaining product quantities to stock.
 public Mono<CustomerOrder> cancel(Integer id){return getById(id).flatMap(o->{if(o.getStatus()!=OrderStatus.PLACED&&o.getStatus()!=OrderStatus.PROCESSING)return conflict("Order "+id+" cannot be cancelled from "+o.getStatus()+".");return Flux.fromIterable(o.getItems()).flatMap(i->products.findById(i.getProductId()).flatMap(p->{p.setQuantityAvailable(p.getQuantityAvailable()+i.getQuantity());productService.applyStockStatus(p);return products.save(p);})).then(Mono.defer(()->{o.setStatus(OrderStatus.CANCELLED);return repo.save(o);}));});}
 // Deletes an order only after it is cancelled or delivered.
 public Mono<Void> delete(Integer id){return getById(id).flatMap(o->o.getStatus()!=OrderStatus.CANCELLED&&o.getStatus()!=OrderStatus.DELIVERED?Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,"Cancel the order before deleting it.")):repo.delete(o));}
 // Creates a 409 conflict response for invalid order state transitions.
 private <T> Mono<T> conflict(String message){return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,message));}
}
