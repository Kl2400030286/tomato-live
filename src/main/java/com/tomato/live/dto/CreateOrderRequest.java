package com.tomato.live.dto;
import jakarta.validation.constraints.*; import java.util.List;
public record CreateOrderRequest(@NotNull Long restaurantId,@NotBlank String deliveryAddress,@NotNull Double deliveryLatitude,@NotNull Double deliveryLongitude,@NotEmpty List<Item> items){
 public record Item(@NotBlank String itemName,@Min(1) int quantity,@DecimalMin("0.01") java.math.BigDecimal price){}
}
