package com.tomato.live.entity;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDateTime;
@Entity @Table(name="menu_items") public class MenuItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="restaurant_id") private Restaurant restaurant;
 @Column(nullable=false) private String name; @Column(length=1000) private String description;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal price; private String category; private boolean available=true; private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public void setId(Long v){id=v;} public Restaurant getRestaurant(){return restaurant;} public void setRestaurant(Restaurant v){restaurant=v;} public String getName(){return name;} public void setName(String v){name=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;} public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;} public String getCategory(){return category;} public void setCategory(String v){category=v;} public boolean isAvailable(){return available;} public void setAvailable(boolean v){available=v;}
}