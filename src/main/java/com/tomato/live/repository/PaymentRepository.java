package com.tomato.live.repository;
import com.tomato.live.entity.Payment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface PaymentRepository extends JpaRepository<Payment,Long>{ Optional<Payment> findByOrderId(Long orderId); Optional<Payment> findByWebhookEventId(String eventId); }
