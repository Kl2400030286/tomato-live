package com.tomato.live.controller;
import com.tomato.live.service.DispatchService; import com.tomato.live.repository.RiderRepository; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/riders/{riderId}/offers")
public class OfferController {private final DispatchService dispatch;private final RiderRepository riders;public OfferController(DispatchService d,RiderRepository r){dispatch=d;riders=r;}
 @PostMapping("/{offerId}/accept") public Map<String,Object> accept(@PathVariable Long riderId,@PathVariable Long offerId,Authentication a){Long own=riders.findAll().stream().filter(r->r.getUser().getEmail().equals(a.getName())).map(r->r.getId()).findFirst().orElseThrow(()->new NoSuchElementException("Rider not found"));if(!own.equals(riderId))throw new org.springframework.security.access.AccessDeniedException("Cannot accept for another rider");return Map.of("accepted",dispatch.accept(riderId,offerId));}
}
