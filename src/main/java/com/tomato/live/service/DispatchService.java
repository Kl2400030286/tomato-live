package com.tomato.live.service;
import com.tomato.live.entity.*; import com.tomato.live.enums.*; import com.tomato.live.repository.*; import org.springframework.beans.factory.annotation.Value; import org.springframework.scheduling.annotation.Scheduled; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.LocalDateTime; import java.util.*;
@Service
public class DispatchService {
 private final CustomerOrderRepository orders; private final RiderRepository riders; private final RiderOfferRepository offers; private final OrderAssignmentRepository assignments;
 @Value("${app.dispatch.offer-timeout-seconds:30}") private long timeout; @Value("${app.dispatch.rider-offline-seconds:60}") private long offline; @Value("${app.dispatch.search-radius-km:5}") private double radius;
 public DispatchService(CustomerOrderRepository o,RiderRepository r,RiderOfferRepository f,OrderAssignmentRepository a){orders=o;riders=r;offers=f;assignments=a;}
 @Transactional public void dispatch(Long orderId){CustomerOrder order=orders.findByIdForUpdate(orderId).orElseThrow();if(order.getStatus()!=OrderStatus.READY||assignments.existsByOrderId(orderId))return;
  LocalDateTime activeSince=LocalDateTime.now().minusSeconds(offline);Set<Long> already=new HashSet<>();offers.findByOrderId(orderId).forEach(x->already.add(x.getRider().getId()));
  Rider best=riders.findByActiveTrueAndLastSeenAtAfter(activeSince).stream().filter(Rider::hasCapacity).filter(r->r.getLatitude()!=null&&r.getLongitude()!=null&&!already.contains(r.getId()))
   .filter(r->distance(order.getRestaurant().getLatitude(),order.getRestaurant().getLongitude(),r.getLatitude(),r.getLongitude())<=radius)
   .min(Comparator.comparingDouble(r->distance(order.getRestaurant().getLatitude(),order.getRestaurant().getLongitude(),r.getLatitude(),r.getLongitude()))).orElse(null);
  if(best==null)return;RiderOffer offer=new RiderOffer();offer.setOrder(order);offer.setRider(best);offer.setExpiresAt(LocalDateTime.now().plusSeconds(timeout));offers.save(offer);
 }
 @Transactional public boolean accept(Long riderId,Long offerId){RiderOffer f=offers.findByIdForUpdate(offerId).orElseThrow();CustomerOrder o=orders.findByIdForUpdate(f.getOrder().getId()).orElseThrow();Rider r=riders.findByIdForUpdate(riderId).orElseThrow();
  if(!f.getRider().getId().equals(riderId)||f.getStatus()!=OfferStatus.PENDING||f.getExpiresAt().isBefore(LocalDateTime.now())||o.getStatus()!=OrderStatus.READY||assignments.existsByOrderId(o.getId())||!r.hasCapacity())return false;
  f.setStatus(OfferStatus.ACCEPTED);f.setRespondedAt(LocalDateTime.now());OrderAssignment a=new OrderAssignment();a.setOrder(o);a.setRider(r);assignments.save(a);r.setActiveOrders(r.getActiveOrders()+1);return true;
 }
 @Transactional public void expireOffers(){for(RiderOffer f:offers.findByStatusAndExpiresAtBefore(OfferStatus.PENDING,LocalDateTime.now())){f.setStatus(OfferStatus.EXPIRED);f.setRespondedAt(LocalDateTime.now());}}
 @Scheduled(fixedDelay=5000) public void expiryTask(){expireOffers();}
 private double distance(Double a1,Double o1,Double a2,Double o2){if(a1==null||o1==null)return Double.MAX_VALUE;double p1=Math.toRadians(a1),p2=Math.toRadians(a2),dp=Math.toRadians(a2-a1),dl=Math.toRadians(o2-o1);double x=Math.sin(dp/2)*Math.sin(dp/2)+Math.cos(p1)*Math.cos(p2)*Math.sin(dl/2)*Math.sin(dl/2);return 6371*2*Math.atan2(Math.sqrt(x),Math.sqrt(1-x));}
}
