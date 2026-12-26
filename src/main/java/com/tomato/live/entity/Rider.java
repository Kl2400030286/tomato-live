package com.tomato.live.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="riders")
public class Rider {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(optional=false) @JoinColumn(name="user_id",unique=true) private User user;
 private int capacity=2; private int activeOrders=0; private boolean available=true; private boolean active=true;
 private Double latitude; private Double longitude; private LocalDateTime lastSeenAt;
 @Version private Long version;
 public boolean hasCapacity(){return active && available && activeOrders<capacity;}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public User getUser(){return user;} public void setUser(User v){user=v;}
 public int getCapacity(){return capacity;} public void setCapacity(int v){capacity=v;}
 public int getActiveOrders(){return activeOrders;} public void setActiveOrders(int v){activeOrders=v;}
 public boolean isAvailable(){return available;} public void setAvailable(boolean v){available=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 public Double getLatitude(){return latitude;} public void setLatitude(Double v){latitude=v;}
 public Double getLongitude(){return longitude;} public void setLongitude(Double v){longitude=v;}
 public LocalDateTime getLastSeenAt(){return lastSeenAt;} public void setLastSeenAt(LocalDateTime v){lastSeenAt=v;}
}
