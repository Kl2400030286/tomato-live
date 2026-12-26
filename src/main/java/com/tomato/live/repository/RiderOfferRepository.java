package com.tomato.live.repository;
import com.tomato.live.entity.RiderOffer; import com.tomato.live.enums.OfferStatus; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import jakarta.persistence.LockModeType; import java.util.*;
public interface RiderOfferRepository extends JpaRepository<RiderOffer,Long>{
 List<RiderOffer> findByRiderIdAndStatus(Long riderId,OfferStatus status);
 List<RiderOffer> findByOrderId(Long orderId);
 boolean existsByOrderIdAndRiderId(Long orderId,Long riderId);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select o from RiderOffer o where o.id=:id") Optional<RiderOffer> findByIdForUpdate(@Param("id") Long id);
 List<RiderOffer> findByStatusAndExpiresAtBefore(OfferStatus status,java.time.LocalDateTime time);
}
