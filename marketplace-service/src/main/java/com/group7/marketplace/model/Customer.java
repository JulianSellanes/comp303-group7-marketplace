/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.*;

@Document(collection="customers")
@JsonPropertyOrder({"customerId","firstName","lastName","email","phone","shippingAddress","city","country"})
public class Customer {
 @Id private Integer customerId;
 @NotBlank(message="First name is required.") private String firstName;
 @NotBlank(message="Last name is required.") private String lastName;
 @NotBlank(message="Email is required.") @Email(message="Email is not a valid address.") private String email;
 @NotBlank(message="Phone is required.") @Pattern(regexp="^[0-9 +()\\-]{7,20}$",message="Phone must contain 7 to 20 valid characters.") private String phone;
 @NotBlank(message="Shipping address is required.") private String shippingAddress;
 @NotBlank(message="City is required.") private String city;
 private String country;
 public Customer() {}
    // Getters and setters.
 public Integer getCustomerId(){return customerId;} public void setCustomerId(Integer v){customerId=v;}
    // Getters and setters.
 public String getFirstName(){return firstName;} public void setFirstName(String v){firstName=v;}
    // Getters and setters.
 public String getLastName(){return lastName;} public void setLastName(String v){lastName=v;}
    // Getters and setters.
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
    // Getters and setters.
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    // Getters and setters.
 public String getShippingAddress(){return shippingAddress;} public void setShippingAddress(String v){shippingAddress=v;}
    // Getters and setters.
 public String getCity(){return city;} public void setCity(String v){city=v;}
    // Getters and setters.
 public String getCountry(){return country;} public void setCountry(String v){country=v;}
}
