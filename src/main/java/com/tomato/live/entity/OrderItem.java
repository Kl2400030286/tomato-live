package com.tomato.live.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="order_items")
public class OrderItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="order_id") private CustomerOrder order;
 @Column(nullable=false) private String itemName; private int quantity;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal price;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public CustomerOrder getOrder(){return order;} public void setOrder(CustomerOrder v){order=v;}
 public String getItemName(){return itemName;} public void setItemName(String v){itemName=v;}
 public int getQuantity(){return quantity;} public void setQuantity(int v){quantity=v;}
 public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;}
}
