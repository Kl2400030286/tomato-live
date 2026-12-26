package com.tomato.live.service;
import com.tomato.live.dto.LocationRequest; import com.tomato.live.entity.Rider; import com.tomato.live.repository.RiderRepository; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.LocalDateTime; import java.util.*;
@Service public class RiderService {
 private final RiderRepository riders;
 public RiderService(RiderRepository r){riders=r;}
 @Transactional public void location(Long id,LocationRequest req){Rider r=riders.findByIdForUpdate(id).orElseThrow(()->new NoSuchElementException("Rider not found"));r.setLatitude(req.latitude());r.setLongitude(req.longitude());r.setLastSeenAt(LocalDateTime.now());}
}
