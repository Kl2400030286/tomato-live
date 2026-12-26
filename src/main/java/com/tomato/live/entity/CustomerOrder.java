package com.tomato.live.entity;
import com.tomato.live.enums.OrderStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="orders", uniqueConstraints=@UniqueConstraint(name="uk_order_customer_idempotency", columnNames={"customer_id","idempotency_key"}), indexes=@Index(name="idx_order_status",columnList="status"))
public class CustomerOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="customer_id") private Customer customer;
 @ManyToOne(optional=false) @JoinColumn(name="restaurant_id") private Restaurant restaurant;
 @Column(name="idempotency_key",nullable=false) private String idempotencyKey;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private OrderStatus status=OrderStatus.PENDING_PAYMENT;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal total;
 private String deliveryAddress; private Double deliveryLatitude; private Double deliveryLongitude;
 private LocalDateTime createdAt=LocalDateTime.now(); private LocalDateTime updatedAt=LocalDateTime.now();
 @Version private Long version;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Customer getCustomer(){return customer;} public void setCustomer(Customer v){customer=v;}
 public Restaurant getRestaurant(){return restaurant;} public void setRestaurant(Restaurant v){restaurant=v;}
 public String getIdempotencyKey(){return idempotencyKey;} public void setIdempotencyKey(String v){idempotencyKey=v;}
 public OrderStatus getStatus(){return status;} public void setStatus(OrderStatus v){status=v;updatedAt=LocalDateTime.now();}
 public BigDecimal getTotal(){return total;} public void setTotal(BigDecimal v){total=v;}
 public String getDeliveryAddress(){return deliveryAddress;} public void setDeliveryAddress(String v){deliveryAddress=v;}
 public Double getDeliveryLatitude(){return deliveryLatitude;} public void setDeliveryLatitude(Double v){deliveryLatitude=v;}
 public Double getDeliveryLongitude(){return deliveryLongitude;} public void setDeliveryLongitude(Double v){deliveryLongitude=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
