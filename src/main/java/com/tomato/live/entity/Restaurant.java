package com.tomato.live.entity;
import jakarta.persistence.*;
@Entity @Table(name="restaurants")
public class Restaurant {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(optional=false) @JoinColumn(name="user_id",unique=true) private User user;
 @Column(nullable=false) private String restaurantName;
 private String address; private Double latitude; private Double longitude;
 private boolean active=true;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public User getUser(){return user;} public void setUser(User v){user=v;}
 public String getRestaurantName(){return restaurantName;} public void setRestaurantName(String v){restaurantName=v;}
 public String getAddress(){return address;} public void setAddress(String v){address=v;}
 public Double getLatitude(){return latitude;} public void setLatitude(Double v){latitude=v;}
 public Double getLongitude(){return longitude;} public void setLongitude(Double v){longitude=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
