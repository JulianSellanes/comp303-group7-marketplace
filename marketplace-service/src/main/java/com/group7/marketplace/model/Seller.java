/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.model;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.*;

@Document(collection="sellers")
@JsonPropertyOrder({"sellerId","sellerName","businessName","email","phone","businessAddress","registrationDate","status"})
public class Seller {
 @Id private Integer sellerId;
 @NotBlank(message="Seller name is required.") private String sellerName;
 @NotBlank(message="Business name is required.") private String businessName;
 @NotBlank(message="Email is required.") @Email(message="Email is not a valid address.") private String email;
 @NotBlank(message="Phone is required.") @Pattern(regexp="^[0-9 +()\\-]{7,20}$",message="Phone must contain 7 to 20 valid characters.") private String phone;
 @NotBlank(message="Business address is required.") private String businessAddress;
 private LocalDate registrationDate;
 @NotNull(message="Status is required.") private SellerStatus status=SellerStatus.ACTIVE;
 public Seller() {}
    // Getters and setters.
 public Integer getSellerId(){return sellerId;} public void setSellerId(Integer v){sellerId=v;}
    // Getters and setters.
 public String getSellerName(){return sellerName;} public void setSellerName(String v){sellerName=v;}
    // Getters and setters.
 public String getBusinessName(){return businessName;} public void setBusinessName(String v){businessName=v;}
    // Getters and setters.
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
    // Getters and setters.
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    // Getters and setters.
 public String getBusinessAddress(){return businessAddress;} public void setBusinessAddress(String v){businessAddress=v;}
    // Getters and setters.
 public LocalDate getRegistrationDate(){return registrationDate;} public void setRegistrationDate(LocalDate v){registrationDate=v;}
    // Getters and setters.
 public SellerStatus getStatus(){return status;} public void setStatus(SellerStatus v){status=v;}
}
