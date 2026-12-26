package com.tomato.live.service;
import com.tomato.live.dto.*; import com.tomato.live.entity.*; import com.tomato.live.enums.OrderStatus; import com.tomato.live.repository.*;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.math.BigDecimal; import java.util.*;
@Service
public class OrderService {
 private final CustomerOrderRepository orders; private final CustomerRepository customers; private final RestaurantRepository restaurants; private final OrderItemRepository items;
 public OrderService(CustomerOrderRepository o,CustomerRepository c,RestaurantRepository r,OrderItemRepository i){orders=o;customers=c;restaurants=r;items=i;}
 @Transactional public Map<String,Object> create(String email,String key,CreateOrderRequest req){
  if(key==null||key.isBlank())throw new IllegalArgumentException("Idempotency-Key header is required");
  Customer customer=customers.findAll().stream().filter(c->c.getUser().getEmail().equals(email)).findFirst().orElseThrow(()->new NoSuchElementException("Customer profile not found"));
  var old=orders.findByCustomerIdAndIdempotencyKey(customer.getId(),key);if(old.isPresent())return view(old.get());
  Restaurant restaurant=restaurants.findById(req.restaurantId()).orElseThrow(()->new NoSuchElementException("Restaurant not found"));if(!restaurant.isActive())throw new IllegalStateException("Restaurant is not approved or active");
  BigDecimal total=BigDecimal.ZERO;for(var i:req.items()){if(i.price().signum()<=0)throw new IllegalArgumentException("Item price must be positive");total=total.add(i.price().multiply(BigDecimal.valueOf(i.quantity())));}
  CustomerOrder o=new CustomerOrder();o.setCustomer(customer);o.setRestaurant(restaurant);o.setIdempotencyKey(key);o.setTotal(total);o.setDeliveryAddress(req.deliveryAddress());o.setDeliveryLatitude(req.deliveryLatitude());o.setDeliveryLongitude(req.deliveryLongitude());orders.save(o);
  for(var x:req.items()){OrderItem it=new OrderItem();it.setOrder(o);it.setItemName(x.itemName());it.setQuantity(x.quantity());it.setPrice(x.price());items.save(it);}
  return view(o);
 }
 public Map<String,Object> get(Long id){return view(orders.findById(id).orElseThrow(()->new NoSuchElementException("Order not found")));}
 @Transactional public Map<String,Object> updateStatus(Long id,OrderStatus next){CustomerOrder o=orders.findByIdForUpdate(id).orElseThrow(()->new NoSuchElementException("Order not found"));boolean ok=switch(o.getStatus()){
  case PENDING_PAYMENT -> next==OrderStatus.PLACED||next==OrderStatus.PAYMENT_FAILED||next==OrderStatus.CANCELLED;
  case PLACED -> next==OrderStatus.ACCEPTED||next==OrderStatus.CANCELLED;
  case ACCEPTED -> next==OrderStatus.READY||next==OrderStatus.CANCELLED;
  case READY -> next==OrderStatus.PICKED_UP||next==OrderStatus.CANCELLED;
  case PICKED_UP -> next==OrderStatus.DELIVERED;
  default -> false;};
  if(!ok)throw new IllegalStateException("Illegal order status transition: "+o.getStatus()+" -> "+next);o.setStatus(next);return view(o);
 }
 public Map<String,Object> view(CustomerOrder o){Map<String,Object> m=new LinkedHashMap<>();m.put("id",o.getId());m.put("status",o.getStatus());m.put("total",o.getTotal());m.put("customerId",o.getCustomer().getId());m.put("restaurantId",o.getRestaurant().getId());m.put("deliveryAddress",o.getDeliveryAddress());m.put("items",items.findByOrderId(o.getId()).stream().map(i->Map.of("id",i.getId(),"itemName",i.getItemName(),"quantity",i.getQuantity(),"price",i.getPrice())).toList());m.put("createdAt",o.getCreatedAt());return m;}
}
