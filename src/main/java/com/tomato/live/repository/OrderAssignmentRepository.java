package com.tomato.live.repository;
import com.tomato.live.entity.OrderAssignment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface OrderAssignmentRepository extends JpaRepository<OrderAssignment,Long>{ boolean existsByOrderId(Long orderId); Optional<OrderAssignment> findByOrderId(Long orderId); }
