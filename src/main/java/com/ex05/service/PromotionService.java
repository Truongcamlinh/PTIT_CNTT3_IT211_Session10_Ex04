package com.ex05.service;

import com.ex05.dto.ApplyPromotionRequest;
import com.ex05.dto.PromotionRequest;
import com.ex05.entity.Order;
import com.ex05.entity.Promotion;
import com.ex05.exception.BusinessException;
import com.ex05.repository.OrderRepository;
import com.ex05.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final OrderRepository orderRepository;

    public Promotion createPromotion(PromotionRequest request) {
        log.info("Creating promotion: code={}, discountPercent={}, isActive={}",
                request.getCode(), request.getDiscountPercent(), request.getIsActive());

        if (promotionRepository.existsByCode(request.getCode())) {
            log.warn("Create promotion failed. Code already exists: code={}", request.getCode());
            throw new BusinessException("PROMO_INVALID", "Mã khuyến mãi đã tồn tại");
        }

        Promotion promotion = Promotion.builder()
                .code(request.getCode())
                .discountPercent(request.getDiscountPercent())
                .isActive(request.getIsActive())
                .build();

        Promotion savedPromotion = promotionRepository.save(promotion);

        log.info("Create promotion success: promotionId={}, code={}",
                savedPromotion.getId(), savedPromotion.getCode());

        return savedPromotion;
    }

    @Transactional
    public Order applyPromotion(ApplyPromotionRequest request) {
        log.info("Applying promotion: orderId={}, promoCode={}",
                request.getOrderId(), request.getPromoCode());

        if ("EXPIRED".equalsIgnoreCase(request.getPromoCode())) {
            log.warn("Apply promotion failed. Simulated expired promoCode={}", request.getPromoCode());
            throw new BusinessException("PROMO_INVALID", "Mã khuyến mãi đã hết hạn hoặc bị vô hiệu hóa");
        }

        if ("CRASH".equalsIgnoreCase(request.getPromoCode())) {
            log.info("Simulating system crash for promoCode={}", request.getPromoCode());
            throw new NullPointerException("Simulated NullPointerException when applying promo code");
        }

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> {
                    log.warn("Apply promotion failed. Order not found: orderId={}", request.getOrderId());
                    return new BusinessException("PROMO_INVALID", "Không tìm thấy đơn hàng");
                });

        Promotion promotion = promotionRepository.findByCode(request.getPromoCode())
                .orElseThrow(() -> {
                    log.warn("Apply promotion failed. Promo code not found: promoCode={}", request.getPromoCode());
                    return new BusinessException("PROMO_INVALID", "Mã khuyến mãi không tồn tại");
                });

        if (!Boolean.TRUE.equals(promotion.getIsActive())) {
            log.warn("Apply promotion failed. Promo inactive: promoCode={}", promotion.getCode());
            throw new BusinessException("PROMO_INVALID", "Mã khuyến mãi đã hết hạn hoặc bị vô hiệu hóa");
        }

        double discountAmount = order.getTotalAmount() * promotion.getDiscountPercent() / 100;
        double finalAmount = order.getTotalAmount() - discountAmount;

        order.setDiscountAmount(discountAmount);
        order.setFinalAmount(finalAmount);

        Order savedOrder = orderRepository.save(order);

        log.info("Apply promotion success: orderId={}, promoCode={}, discountAmount={}, finalAmount={}",
                savedOrder.getId(), promotion.getCode(), discountAmount, finalAmount);

        return savedOrder;
    }
}