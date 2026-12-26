package com.tomato.live.dto;
import com.tomato.live.enums.OrderStatus; import jakarta.validation.constraints.NotNull;
public record StatusRequest(@NotNull OrderStatus status){}
