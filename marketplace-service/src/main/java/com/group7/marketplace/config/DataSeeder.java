/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.config;

import java.time.*;
import java.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.group7.marketplace.model.*;
import com.group7.marketplace.repository.*;
import reactor.core.publisher.Mono;

@Configuration
public class DataSeeder {
    @Bean
    // Seeds sample data only when every collection is empty.
    public CommandLineRunner seedData(SellerRepository sellers, ProductRepository products, CustomerRepository customers, OrderRepository orders) {
        return args -> Mono.zip(sellers.count(), products.count(), customers.count(), orders.count())
            .filter(counts -> counts.getT1()==0 && counts.getT2()==0 && counts.getT3()==0 && counts.getT4()==0)
            .flatMap(ignored -> sellers.saveAll(sampleSellers()).collectList())
            .flatMap(ignored -> products.saveAll(sampleProducts()).collectList())
            .flatMap(ignored -> customers.saveAll(sampleCustomers()).collectList())
            .flatMap(ignored -> orders.saveAll(sampleOrders()).collectList())
            .subscribe();
    }

    // Builds sample sellers with one inactive account.
    private List<Seller> sampleSellers() {
        Seller a=seller(1,"Morgan Lee","Northstar Goods","morgan@example.com","555-0101","10 King St, Toronto",SellerStatus.ACTIVE);
        Seller b=seller(2,"Jamie Park","Maple Market","jamie@example.com","555-0102","20 Queen St, Toronto",SellerStatus.ACTIVE);
        Seller c=seller(3,"Taylor Reed","Harbour House","taylor@example.com","555-0103","30 Bay St, Toronto",SellerStatus.INACTIVE);
        return List.of(a,b,c);
    }
    // Builds sample products covering all categories and statuses.
    private List<Product> sampleProducts() {
        return List.of(product(1,"USB-C Charger","Compact 30W charger.","Electronics",34.50,11,1,ProductStatus.AVAILABLE),product(2,"Cotton T-shirt","Everyday cotton shirt.","Clothing",22.00,18,1,ProductStatus.AVAILABLE),product(3,"City Garden Guide","A practical gardening guide.","Books",18.75,7,2,ProductStatus.AVAILABLE),product(4,"Desk Lamp","Adjustable LED desk lamp.","Home",45.00,5,2,ProductStatus.AVAILABLE),product(5,"Yoga Mat","Non-slip exercise mat.","Sports",29.95,0,1,ProductStatus.OUT_OF_STOCK),product(6,"Wooden Puzzle","Maple wood puzzle.","Toys",16.00,12,2,ProductStatus.AVAILABLE),product(7,"Wireless Mouse","Ergonomic wireless mouse.","Electronics",27.50,3,1,ProductStatus.AVAILABLE),product(8,"Wool Scarf","Soft winter scarf.","Clothing",39.00,0,3,ProductStatus.DISCONTINUED));
    }
    // Builds four made-up customer profiles.
    private List<Customer> sampleCustomers() {
        return List.of(customer(1,"Alex","Chen","alex@example.com","555-0201","100 Main St","Toronto"),customer(2,"Sam","Patel","sam@example.com","555-0202","200 Main St","Ottawa"),customer(3,"Riley","Brown","riley@example.com","555-0203","300 Main St","Hamilton"),customer(4,"Casey","Wilson","casey@example.com","555-0204","400 Main St","London"));
    }
    // Builds one sample order for each order status.
    private List<CustomerOrder> sampleOrders() {
        LocalDateTime now=LocalDateTime.now();
        return List.of(order(1,1,now.minusDays(4),OrderStatus.PLACED,1,1,34.50,"USB-C Charger"),order(2,2,now.minusDays(3),OrderStatus.PROCESSING,3,2,18.75,"City Garden Guide"),order(3,3,now.minusDays(2),OrderStatus.SHIPPED,4,1,45.00,"Desk Lamp"),order(4,4,now.minusDays(1),OrderStatus.DELIVERED,6,2,16.00,"Wooden Puzzle"),order(5,1,now,OrderStatus.CANCELLED,7,1,27.50,"Wireless Mouse"));
    }
    // Builds a seller record for the sample database.
    private Seller seller(int id,String name,String business,String email,String phone,String address,SellerStatus status){Seller s=new Seller();s.setSellerId(id);s.setSellerName(name);s.setBusinessName(business);s.setEmail(email);s.setPhone(phone);s.setBusinessAddress(address);s.setRegistrationDate(LocalDate.now());s.setStatus(status);return s;}
    // Builds a product record for the sample database.
    private Product product(int id,String name,String description,String category,double price,int qty,int sellerId,ProductStatus status){Product p=new Product();p.setProductId(id);p.setProductName(name);p.setDescription(description);p.setCategory(category);p.setPrice(price);p.setQuantityAvailable(qty);p.setSellerId(sellerId);p.setStatus(status);return p;}
    // Builds a customer record for the sample database.
    private Customer customer(int id,String first,String last,String email,String phone,String address,String city){Customer c=new Customer();c.setCustomerId(id);c.setFirstName(first);c.setLastName(last);c.setEmail(email);c.setPhone(phone);c.setShippingAddress(address);c.setCity(city);c.setCountry("Canada");return c;}
    // Builds an order with a consistent item subtotal and total.
    private CustomerOrder order(int id,int customerId,LocalDateTime date,OrderStatus status,int productId,int qty,double price,String name){OrderItem i=new OrderItem();i.setProductId(productId);i.setProductName(name);i.setUnitPrice(price);i.setQuantity(qty);i.setSubtotal(Math.round(price*qty*100.0)/100.0);CustomerOrder o=new CustomerOrder();o.setOrderId(id);o.setCustomerId(customerId);o.setItems(List.of(i));o.setTotalAmount(i.getSubtotal());o.setOrderDate(date);o.setShippingAddress("100 Main St, Toronto");o.setStatus(status);return o;}
}
