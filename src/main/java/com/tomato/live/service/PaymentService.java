package com.tomato.live.service;
import com.tomato.live.entity.*; import com.tomato.live.enums.*; import com.tomato.live.repository.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.math.BigDecimal; import java.time.LocalDateTime;
@Service public class PaymentService {
 private final PaymentRepository payments; private final CustomerOrderRepository orders;
 public PaymentService(PaymentRepository p,CustomerOrderRepository o){payments=p;orders=o;}
 @Transactional public void succeeded(String eventId,Long orderId,BigDecimal amount){if(payments.findByWebhookEventId(eventId).isPresent())return;CustomerOrder o=orders.findByIdForUpdate(orderId).orElseThrow();if(o.getStatus()!=OrderStatus.PENDING_PAYMENT)throw new IllegalStateException("Order is not awaiting payment");if(o.getTotal().compareTo(amount)!=0)throw new IllegalArgumentException("Payment amount does not match order total");
  Payment p=payments.findByOrderId(orderId).orElseGet(Payment::new);p.setOrder(o);p.setAmount(amount);p.setStatus(PaymentStatus.SUCCESS);p.setWebhookEventId(eventId);p.setPaidAt(LocalDateTime.now());payments.save(p);o.setStatus(OrderStatus.PLACED);
 }
}
