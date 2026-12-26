package com.tomato.live.controller;
import com.tomato.live.dto.*; import com.tomato.live.service.*; import com.tomato.live.enums.OrderStatus; import jakarta.validation.Valid; import org.springframework.http.*; import com.tomato.live.management.Access; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/orders")
public class OrderController {
 private final OrderService service;private final DispatchService dispatch;
 public OrderController(OrderService s,DispatchService d){service=s;dispatch=d;}
 @PostMapping public ResponseEntity<?> create(Authentication a,@RequestHeader("Idempotency-Key") String key,@Valid @RequestBody CreateOrderRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(a.getName(),key,r));}
 @GetMapping("/{id}") public Object get(@PathVariable Long id,Authentication a){if(a.getAuthorities().stream().noneMatch(x->x.getAuthority().equals("ROLE_ADMIN")))throw new org.springframework.security.access.AccessDeniedException("Admin-only endpoint; use your role-specific order endpoint");return service.get(id);}
 @PostMapping("/{id}/status") public Object status(@PathVariable Long id,@Valid @RequestBody StatusRequest r,Authentication a){Access.role(a,"ADMIN");var out=service.updateStatus(id,r.status());if(r.status()==OrderStatus.READY)dispatch.dispatch(id);return out;}
}
