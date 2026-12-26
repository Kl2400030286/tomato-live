package com.tomato.live.entity;
import com.tomato.live.enums.PaymentStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="payments",uniqueConstraints={@UniqueConstraint(name="uk_payment_order",columnNames="order_id"),@UniqueConstraint(name="uk_payment_event",columnNames="webhook_event_id")})
public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(optional=false) @JoinColumn(name="order_id",unique=true) private CustomerOrder order;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private PaymentStatus status=PaymentStatus.PENDING;
 @Column(name="webhook_event_id",unique=true) private String webhookEventId;
 private LocalDateTime paidAt; private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public CustomerOrder getOrder(){return order;} public void setOrder(CustomerOrder v){order=v;}
 public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
 public PaymentStatus getStatus(){return status;} public void setStatus(PaymentStatus v){status=v;}
 public String getWebhookEventId(){return webhookEventId;} public void setWebhookEventId(String v){webhookEventId=v;}
 public LocalDateTime getPaidAt(){return paidAt;} public void setPaidAt(LocalDateTime v){paidAt=v;}
}
