package com.armando.wex.service;

import com.armando.wex.domain.ExchangeRate;
import com.armando.wex.domain.Purchase;
import com.armando.wex.support.ApiException;
import com.armando.wex.web.dto.ConvertedPurchaseResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class ConversionService {

    private final ExchangeRateService exchangeRateService;

    public ConversionService(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    public ConvertedPurchaseResponse convert(Purchase purchase, String currencyDescription) {
        Optional<ExchangeRate> rateOpt = exchangeRateService.resolveEligibleRate(currencyDescription, purchase.getTransactionDate());
        if (rateOpt.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "No eligible exchange rate within 6 months on or before purchase date");
        }
        ExchangeRate r = rateOpt.get();
        BigDecimal converted = purchase.getAmountUsd().multiply(r.getRate()).setScale(2, RoundingMode.HALF_UP);
        String target = r.getDescription();
        return new ConvertedPurchaseResponse(
                purchase.getId(), purchase.getDescription(), purchase.getTransactionDate(), purchase.getAmountUsd(),
                target, r.getRate(), converted
        );
    }
}
