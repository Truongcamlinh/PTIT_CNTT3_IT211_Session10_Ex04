package com.ex05.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PromotionRequest {

    @NotBlank(message = "code không được để trống")
    private String code;

    @NotNull(message = "discountPercent không được null")
    @Min(value = 1, message = "discountPercent phải từ 1 đến 100")
    @Max(value = 100, message = "discountPercent phải từ 1 đến 100")
    private Integer discountPercent;

    @NotNull(message = "isActive không được null")
    private Boolean isActive;
}
