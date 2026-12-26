package com.tomato.live.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="order_assignments",uniqueConstraints=@UniqueConstraint(name="uk_assignment_order",columnNames="order_id"))
public class OrderAssignment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(optional=false) @JoinColumn(name="order_id",unique=true) private CustomerOrder order;
 @ManyToOne(optional=false) @JoinColumn(name="rider_id") private Rider rider;
 private LocalDateTime assignedAt=LocalDateTime.now(); private LocalDateTime pickedUpAt; private LocalDateTime deliveredAt;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public CustomerOrder getOrder(){return order;} public void setOrder(CustomerOrder v){order=v;}
 public Rider getRider(){return rider;} public void setRider(Rider v){rider=v;}
 public LocalDateTime getAssignedAt(){return assignedAt;}
}
