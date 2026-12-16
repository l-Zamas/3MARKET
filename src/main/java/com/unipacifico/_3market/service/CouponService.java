package com.unipacifico._3market.service;

import com.unipacifico._3market.model.Coupon;
import com.unipacifico._3market.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CouponService {

    private final CouponRepository couponRepository;

    public Coupon validar(String code) {
        Coupon coupon = couponRepository.findByCode(code.trim())
            .orElseThrow(() -> new IllegalArgumentException("El cupón '" + code + "' no existe"));
        if (coupon.isUsed()) {
            throw new IllegalArgumentException("El cupón '" + code + "' ya fue utilizado");
        }
        return coupon;
    }

    public BigDecimal calcularDescuento(BigDecimal subtotal, Coupon coupon) {
        return subtotal.multiply(BigDecimal.valueOf(coupon.getDiscountPercentage()))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public void redimir(Coupon coupon) {
        coupon.setUsed(true);
        coupon.setUsedAt(LocalDateTime.now());
        couponRepository.save(coupon);
    }
}
