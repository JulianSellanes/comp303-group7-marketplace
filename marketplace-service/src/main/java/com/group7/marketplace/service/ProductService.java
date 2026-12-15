/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.service;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.group7.marketplace.model.*;
import com.group7.marketplace.repository.*;
import reactor.core.publisher.*;
@Service
public class ProductService {
 private final ProductRepository repo; private final SellerRepository sellers;
 public ProductService(ProductRepository repo,SellerRepository sellers){this.repo=repo;this.sellers=sellers;}
 // Returns every product.
 public Flux<Product> getAll(){return repo.findAll();}
 // Counts saved products for the dashboard.
 public Mono<Long> count(){return repo.count();}
 // Finds one product or reports that its ID is missing.
 public Mono<Product> getById(Integer id){return repo.findById(id).switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,"Product "+id+" was not found.")));}
 // Confirms that a seller exists and is active before assignment.
 public Mono<Product> requireSeller(Product p){return sellers.findById(p.getSellerId()).switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,"Seller "+p.getSellerId()+" was not found."))).flatMap(s->s.getStatus()!=SellerStatus.ACTIVE?Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,"Seller "+s.getSellerId()+" is inactive.")):Mono.just(p));}
 // Returns a seller's products or a not-found error for an unknown seller.
 public Flux<Product> getBySeller(Integer id){return sellers.existsById(id).flatMapMany(ok->ok?repo.findBySellerId(id):Flux.error(new ResponseStatusException(HttpStatus.NOT_FOUND,"Seller "+id+" was not found.")));}
 // Searches products using either optional filter or both filters.
 public Flux<Product> search(String name,String category){boolean n=name!=null&&!name.isBlank(),c=category!=null&&!category.isBlank();if(n&&c)return repo.findByProductNameContainingIgnoreCaseAndCategory(name,category);if(n)return repo.findByProductNameContainingIgnoreCase(name);if(c)return repo.findByCategory(category);return repo.findAll();}
 // Assigns a new ID, validates the seller, and saves the product.
 public Mono<Product> create(Product p){p.setProductId(null);applyStockStatus(p);return requireSeller(p).then(repo.findFirstByOrderByProductIdDesc().defaultIfEmpty(new Product()).map(last->{p.setProductId(last.getProductId()==null?1:last.getProductId()+1);return p;})).flatMap(repo::save);}
 // Updates a product and checks seller eligibility only when it changes sellers.
 public Mono<Product> update(Integer id,Product p){return getById(id).flatMap(old->{p.setProductId(id);applyStockStatus(p);Mono<Product> sellerCheck=java.util.Objects.equals(old.getSellerId(),p.getSellerId())?Mono.just(p):requireSeller(p);return sellerCheck.then(repo.save(p));});}
 // Deletes an existing product.
 public Mono<Void> delete(Integer id){return getById(id).flatMap(repo::delete);}
 // Keeps availability aligned with stock while preserving discontinued status.
 public void applyStockStatus(Product p){if(p.getStatus()==ProductStatus.DISCONTINUED)return;if(p.getQuantityAvailable()!=null)p.setStatus(p.getQuantityAvailable()==0?ProductStatus.OUT_OF_STOCK:ProductStatus.AVAILABLE);}
}
