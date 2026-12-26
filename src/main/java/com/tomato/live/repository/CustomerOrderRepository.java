package com.tomato.live.repository;
import com.tomato.live.entity.CustomerOrder; import com.tomato.live.enums.OrderStatus; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import jakarta.persistence.LockModeType; import java.util.*;
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder,Long>{
 Optional<CustomerOrder> findByCustomerIdAndIdempotencyKey(Long customerId,String key);
 List<CustomerOrder> findByStatus(OrderStatus status);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select o from CustomerOrder o where o.id=:id") Optional<CustomerOrder> findByIdForUpdate(@Param("id") Long id);
}
