package com.ex05.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplyPromotionRequest {

    @NotNull(message = "orderId không được null")
    private Long orderId;

    @NotBlank(message = "promoCode không được để trống")
    private String promoCode;
}