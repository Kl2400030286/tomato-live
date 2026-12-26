package com.tomato.live.entity;
import jakarta.persistence.*;
@Entity @Table(name="customers")
public class Customer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(optional=false) @JoinColumn(name="user_id",unique=true) private User user;
 private String address; private Double latitude; private Double longitude;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public User getUser(){return user;} public void setUser(User v){user=v;}
 public String getAddress(){return address;} public void setAddress(String v){address=v;}
 public Double getLatitude(){return latitude;} public void setLatitude(Double v){latitude=v;}
 public Double getLongitude(){return longitude;} public void setLongitude(Double v){longitude=v;}
}
