package com.tomato.live.controller;
import com.tomato.live.dto.LocationRequest; import com.tomato.live.service.RiderService; import com.tomato.live.repository.*; import com.tomato.live.enums.OfferStatus; import jakarta.validation.Valid; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/riders")
public class RiderController {
 private final RiderService service;private final RiderRepository riders;private final RiderOfferRepository offers;
 public RiderController(RiderService s,RiderRepository r,RiderOfferRepository o){service=s;riders=r;offers=o;}
 private Long riderId(String email){return riders.findAll().stream().filter(r->r.getUser().getEmail().equals(email)).map(r->r.getId()).findFirst().orElseThrow(()->new NoSuchElementException("Rider profile not found"));}
 @PostMapping("/{id}/location") public Map<String,String> location(@PathVariable Long id,Authentication a,@Valid @RequestBody LocationRequest r){Long own=riderId(a.getName());if(!own.equals(id))throw new org.springframework.security.access.AccessDeniedException("Cannot update another rider");service.location(id,r);return Map.of("message","Location updated");}
 @GetMapping("/{id}/offers") public Map<String,Object> getOffers(@PathVariable Long id,Authentication a){Long own=riderId(a.getName());if(!own.equals(id))throw new org.springframework.security.access.AccessDeniedException("Cannot view another rider");return Map.of("offers",offers.findByRiderIdAndStatus(id,OfferStatus.PENDING).stream().map(o->Map.of("offer_id",o.getId(),"order_id",o.getOrder().getId())).toList());}
}
