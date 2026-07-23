package com.nepse.tracker.controller;

import com.nepse.tracker.dto.CalculatorDto;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@RestController
@RequestMapping("/api/calculator")
public class CalculatorRestController {

    @PostMapping("/compute")
    public CalculatorDto compute(@RequestBody CalculatorDto req) {
        BigDecimal qty = BigDecimal.valueOf(req.qty);
        BigDecimal totalAmount = qty.multiply(req.price);

        // 1. Calculate Commission (Tiered)
        BigDecimal commRate;
        double total = totalAmount.doubleValue();
        if (total <= 50000) commRate = BigDecimal.valueOf(0.0036);
        else if (total <= 500000) commRate = BigDecimal.valueOf(0.0033);
        else if (total <= 2000000) commRate = BigDecimal.valueOf(0.0031);
        else if (total <= 10000000) commRate = BigDecimal.valueOf(0.0027);
        else commRate = BigDecimal.valueOf(0.0024);

        BigDecimal commission = totalAmount.multiply(commRate).setScale(2, RoundingMode.HALF_UP);
        if (commission.compareTo(BigDecimal.TEN) < 0) commission = BigDecimal.TEN;

        // 2. Fees
        BigDecimal sebonFee = totalAmount.multiply(BigDecimal.valueOf(0.00015)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal dpCharge = BigDecimal.valueOf(25.00);

        req.totalAmount = totalAmount;
        req.commission = commission;
        req.sebonFee = sebonFee;
        req.dpCharge = dpCharge;

        // 3. Buy vs Sell Logic
        if ("buy".equalsIgnoreCase(req.mode)) {
            req.finalAmount = totalAmount.add(commission).add(sebonFee).add(dpCharge);
            req.costPerShare = req.finalAmount.divide(qty, 2, RoundingMode.HALF_UP);
        } else {
            BigDecimal netAmount = totalAmount.subtract(commission).subtract(sebonFee).subtract(dpCharge);
            BigDecimal investment = qty.multiply(req.wacc != null ? req.wacc : BigDecimal.ZERO);
            BigDecimal profit = netAmount.subtract(investment);

            BigDecimal cgt = BigDecimal.ZERO;
            if (profit.compareTo(BigDecimal.ZERO) > 0 && req.wacc.compareTo(BigDecimal.ZERO) > 0) {
                cgt = profit.multiply(req.cgtRate.divide(BigDecimal.valueOf(100)));
            }

            req.cgtAmount = cgt.setScale(2, RoundingMode.HALF_UP);
            req.netProfit = profit.setScale(2, RoundingMode.HALF_UP);
            req.finalAmount = netAmount.subtract(req.cgtAmount);
            req.costPerShare = req.finalAmount.divide(qty, 2, RoundingMode.HALF_UP);
        }

        return req;
    }
}