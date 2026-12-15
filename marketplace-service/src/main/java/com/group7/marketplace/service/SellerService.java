/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.service;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.group7.marketplace.model.Seller;
import com.group7.marketplace.repository.SellerRepository;
import com.group7.marketplace.repository.ProductRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
@Service
public class SellerService {
 private final SellerRepository repo; private final ProductRepository products;
 public SellerService(SellerRepository repo,ProductRepository products){this.repo=repo;this.products=products;}
 // Returns every seller.
 public Flux<Seller> getAll(){return repo.findAll();}
 // Counts saved sellers for the dashboard.
 public Mono<Long> count(){return repo.count();}
 // Finds one seller or reports that its ID is missing.
 public Mono<Seller> getById(Integer id){return repo.findById(id).switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,"Seller "+id+" was not found.")));}
 // Assigns the next seller ID and registration date before saving.
 public Mono<Seller> create(Seller s){return repo.findFirstByOrderBySellerIdDesc().defaultIfEmpty(new Seller()).map(last->{s.setSellerId(last.getSellerId()==null?1:last.getSellerId()+1);s.setRegistrationDate(LocalDate.now());if(s.getStatus()==null)s.setStatus(com.group7.marketplace.model.SellerStatus.ACTIVE);return s;}).flatMap(repo::save);}
 // Updates an existing seller while preserving its ID and registration date.
 public Mono<Seller> update(Integer id,Seller s){return getById(id).flatMap(old->{s.setSellerId(id);s.setRegistrationDate(old.getRegistrationDate());return repo.save(s);});}
 // Deletes a seller only when no products refer to it.
 public Mono<Void> delete(Integer id){return getById(id).flatMap(s->products.countBySellerId(id).flatMap(n->n>0?Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,"Seller "+id+" still has "+n+" products. Delete them first.")):repo.delete(s)));}
}
