package com.ex05.controller;

import com.ex05.dto.ApplyPromotionRequest;
import com.ex05.dto.PromotionRequest;
import com.ex05.entity.Order;
import com.ex05.entity.Promotion;
import com.ex05.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promo")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    @PostMapping
    public Promotion createPromotion(@Valid @RequestBody PromotionRequest request) {
        return promotionService.createPromotion(request);
    }

    @PostMapping("/apply")
    public Order applyPromotion(@Valid @RequestBody ApplyPromotionRequest request) {
        return promotionService.applyPromotion(request);
    }
}