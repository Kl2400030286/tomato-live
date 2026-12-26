package com.tomato.live.controller;
import com.fasterxml.jackson.databind.JsonNode; import com.fasterxml.jackson.databind.ObjectMapper; import com.tomato.live.service.PaymentService;
import org.springframework.beans.factory.annotation.Value; import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import javax.crypto.Mac; import javax.crypto.spec.SecretKeySpec; import java.nio.charset.StandardCharsets; import java.security.MessageDigest; import java.time.Instant; import java.math.BigDecimal;
@RestController @RequestMapping("/api/payments")
public class PaymentWebhookController {
 private final PaymentService service;private final ObjectMapper mapper=new ObjectMapper();@Value("${app.webhook.secret}") private String secret;
 public PaymentWebhookController(PaymentService s){service=s;}
 @PostMapping("/webhook") public ResponseEntity<?> webhook(@RequestHeader(value="X-Signature",required=false) String signature,@RequestBody String body)throws Exception{
  if(!verify(signature,body))return ResponseEntity.status(401).body("Invalid webhook signature");JsonNode n=mapper.readTree(body);
  if(!"payment.succeeded".equals(n.path("type").asText()))return ResponseEntity.ok("Ignored event");
  JsonNode d=n.path("data");service.succeeded(n.path("id").asText(),d.path("order_id").asLong(),new BigDecimal(d.path("amount").asText()));return ResponseEntity.ok().build();
 }
 private boolean verify(String header,String body)throws Exception{if(header==null)return false;String t=null,v=null;for(String p:header.split(",")){String[] a=p.split("=",2);if(a.length==2){if(a[0].trim().equals("t"))t=a[1].trim();if(a[0].trim().equals("v1"))v=a[1].trim();}}if(t==null||v==null)return false;long ts=Long.parseLong(t);if(Math.abs(Instant.now().getEpochSecond()-ts)>300)return false;Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));String expected=java.util.HexFormat.of().formatHex(mac.doFinal((t+"."+body).getBytes(StandardCharsets.UTF_8)));return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),v.getBytes(StandardCharsets.UTF_8));}
}
