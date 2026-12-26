package com.tomato.live.controller;
import com.tomato.live.repository.*; import com.tomato.live.entity.CustomerOrder; import org.springframework.http.MediaType; import org.springframework.web.bind.annotation.*; import org.springframework.web.servlet.mvc.method.annotation.SseEmitter; import java.io.IOException; import java.util.concurrent.*;
@RestController @RequestMapping("/api/orders")
public class TrackingController {
 private final CustomerOrderRepository orders;private final OrderAssignmentRepository assignments;
 public TrackingController(CustomerOrderRepository o,OrderAssignmentRepository a){orders=o;assignments=a;}
 @GetMapping(value="/{id}/track",produces=MediaType.TEXT_EVENT_STREAM_VALUE) public SseEmitter track(@PathVariable Long id){CustomerOrder order=orders.findById(id).orElseThrow();SseEmitter emitter=new SseEmitter(0L);
  Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(()->{try{var a=assignments.findByOrderId(id);var data=new java.util.LinkedHashMap<String,Object>();data.put("orderId",id);data.put("status",orders.findById(id).map(x->x.getStatus()).orElse(null));a.ifPresent(x->{data.put("riderId",x.getRider().getId());data.put("latitude",x.getRider().getLatitude());data.put("longitude",x.getRider().getLongitude());});emitter.send(SseEmitter.event().name("tracking").data(data));if(order.getStatus()==com.tomato.live.enums.OrderStatus.DELIVERED||order.getStatus()==com.tomato.live.enums.OrderStatus.CANCELLED)emitter.complete();}catch(Exception e){emitter.completeWithError(e);}},0,5,TimeUnit.SECONDS);
  emitter.onCompletion(()->{});return emitter;
 }
}
