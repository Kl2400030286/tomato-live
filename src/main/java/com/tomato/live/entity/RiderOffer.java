package com.tomato.live.entity;
import com.tomato.live.enums.OfferStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="rider_offers", indexes={@Index(name="idx_offer_rider_status",columnList="rider_id,status"),@Index(name="idx_offer_order",columnList="order_id")})
public class RiderOffer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="order_id") private CustomerOrder order;
 @ManyToOne(optional=false) @JoinColumn(name="rider_id") private Rider rider;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private OfferStatus status=OfferStatus.PENDING;
 private LocalDateTime expiresAt; private LocalDateTime createdAt=LocalDateTime.now(); private LocalDateTime respondedAt;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public CustomerOrder getOrder(){return order;} public void setOrder(CustomerOrder v){order=v;}
 public Rider getRider(){return rider;} public void setRider(Rider v){rider=v;}
 public OfferStatus getStatus(){return status;} public void setStatus(OfferStatus v){status=v;}
 public LocalDateTime getExpiresAt(){return expiresAt;} public void setExpiresAt(LocalDateTime v){expiresAt=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getRespondedAt(){return respondedAt;} public void setRespondedAt(LocalDateTime v){respondedAt=v;}
}
