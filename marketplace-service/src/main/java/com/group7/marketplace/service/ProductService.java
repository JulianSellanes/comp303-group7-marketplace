/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.group7.marketplace.model.Product;
import com.group7.marketplace.model.ProductStatus;
import com.group7.marketplace.model.Seller;
import com.group7.marketplace.model.SellerStatus;
import com.group7.marketplace.repository.ProductRepository;
import com.group7.marketplace.repository.SellerRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Business rules for products, including the stock rule. */
@Service
public class ProductService {

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private SellerRepository sellerRepository;

	/** Returns every product. */
	public Flux<Product> getAll() {
		return productRepository.findAll();
	}

	/** Returns one product, or a 404 error. */
	public Mono<Product> getById(Integer id) {
		return productRepository.findById(id).switchIfEmpty(
				Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " was not found.")));
	}

	/** Returns one seller's products. 404 if the seller doesn't exist. */
	public Flux<Product> getBySeller(Integer sellerId) {
		return sellerRepository.findById(sellerId)
				.switchIfEmpty(Mono.error(
						new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller " + sellerId + " was not found.")))
				.thenMany(productRepository.findBySellerId(sellerId));
	}

	/** Searches by part of the name, ignoring case, and by category. Both are optional. */
	public Flux<Product> search(String name, String category) {
		boolean hasName = name != null && !name.isBlank();
		boolean hasCategory = category != null && !category.isBlank();
		if (hasName && hasCategory) {
			return productRepository.findByProductNameContainingIgnoreCaseAndCategory(name.trim(), category.trim());
		}
		if (hasName) {
			return productRepository.findByProductNameContainingIgnoreCase(name.trim());
		}
		if (hasCategory) {
			return productRepository.findByCategory(category.trim());
		}
		return productRepository.findAll();
	}

	/** Saves a new product with the next ID. 400 if the seller doesn't exist, 409 if it's INACTIVE. */
	public Mono<Product> create(Product product) {
		return findSeller(product.getSellerId())
				.flatMap(seller -> {
					if (seller.getStatus() != SellerStatus.ACTIVE) {
						return Mono.error(inactiveSeller(seller));
					}
					return nextId();
				})
				.flatMap(id -> {
					product.setProductId(id);
					applyStockStatus(product);
					return productRepository.save(product);
				});
	}

	/** Replaces a product's data. Moving it to another seller needs that seller to be ACTIVE. */
	public Mono<Product> update(Integer id, Product product) {
		return getById(id).flatMap(existing -> findSeller(product.getSellerId()).flatMap(seller -> {
			boolean movesToAnotherSeller = !seller.getSellerId().equals(existing.getSellerId());
			if (movesToAnotherSeller && seller.getStatus() != SellerStatus.ACTIVE) {
				return Mono.error(inactiveSeller(seller));
			}
			product.setProductId(id);
			applyStockStatus(product);
			return productRepository.save(product);
		}));
	}

	/** Deletes a product, or gives a 404 error. Old orders keep their own copy of it. */
	public Mono<Void> delete(Integer id) {
		return getById(id).then(productRepository.deleteById(id));
	}

	/** Sets OUT_OF_STOCK at 0 units and AVAILABLE above 0. DISCONTINUED never changes. */
	public static void applyStockStatus(Product product) {
		if (product.getStatus() == ProductStatus.DISCONTINUED) {
			return;
		}
		if (product.getQuantityAvailable() > 0) {
			product.setStatus(ProductStatus.AVAILABLE);
		} else {
			product.setStatus(ProductStatus.OUT_OF_STOCK);
		}
	}

	/** Returns the product's seller, or a 400 error since the seller ID came in the body. */
	private Mono<Seller> findSeller(Integer sellerId) {
		return sellerRepository.findById(sellerId).switchIfEmpty(Mono.error(
				new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seller " + sellerId + " does not exist.")));
	}

	/** Builds the 409 error for an INACTIVE seller. */
	private ResponseStatusException inactiveSeller(Seller seller) {
		return new ResponseStatusException(HttpStatus.CONFLICT,
				"Seller " + seller.getSellerId() + " is INACTIVE, so it can't list new products.");
	}

	/** Returns the highest saved ID plus one, or 1 for the first product. */
	private Mono<Integer> nextId() {
		return productRepository.findFirstByOrderByProductIdDesc()
				.map(last -> last.getProductId() + 1)
				.defaultIfEmpty(1);
	}
}
