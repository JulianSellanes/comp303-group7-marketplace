/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610>)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.*;

@Document(collection="products")
@JsonPropertyOrder({"productId","productName","description","category","price","quantityAvailable","imageUrl","sellerId","status"})
public class Product {
 @Id private Integer productId;
 @NotBlank(message="Product name is required.") private String productName;
 @NotBlank(message="Description is required.") @Size(max=500,message="Description must be at most 500 characters.") private String description;
 @NotBlank(message="Category is required.") @Pattern(regexp="^(Electronics|Clothing|Books|Home|Sports|Toys)$",message="Category must be one of the listed categories.") private String category;
 @NotNull(message="Price is required.") @Positive(message="Price must be greater than zero.") private Double price;
 @NotNull(message="Quantity is required.") @PositiveOrZero(message="Quantity must be zero or greater.") private Integer quantityAvailable;
 @Pattern(regexp="^$|^https?://.+",message="Image URL must start with http:// or https://.") private String imageUrl;
 @NotNull(message="Seller ID is required.") private Integer sellerId;
 @NotNull(message="Status is required.") private ProductStatus status=ProductStatus.AVAILABLE;
 public Product() {}
    // Getters and setters.
 public Integer getProductId(){return productId;} public void setProductId(Integer v){productId=v;}
    // Getters and setters.
 public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
    // Getters and setters.
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
    // Getters and setters.
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
    // Getters and setters.
 public Double getPrice(){return price;} public void setPrice(Double v){price=v;}
    // Getters and setters.
 public Integer getQuantityAvailable(){return quantityAvailable;} public void setQuantityAvailable(Integer v){quantityAvailable=v;}
    // Getters and setters.
 public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;}
    // Getters and setters.
 public Integer getSellerId(){return sellerId;} public void setSellerId(Integer v){sellerId=v;}
    // Getters and setters.
 public ProductStatus getStatus(){return status;} public void setStatus(ProductStatus v){status=v;}
}
