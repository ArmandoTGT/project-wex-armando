package com.armando.wex.service;

import com.armando.wex.domain.ExchangeRate;
import com.armando.wex.domain.Purchase;
import com.armando.wex.support.ApiException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConversionServiceTest {

    @Test
    void convert_ok_arredondaDuasCasas() {
        ExchangeRateService rateSvc = mock(ExchangeRateService.class);
        ConversionService conv = new ConversionService(rateSvc);

        Purchase p = new Purchase();
        p.setDescription("Mouse");
        p.setTransactionDate(LocalDate.parse("2025-06-15"));
        p.setAmountUsd(new BigDecimal("12.345"));

        ExchangeRate r = new ExchangeRate();
        r.setDescription("Brazil-Real");
        r.setEffectiveDate(LocalDate.parse("2025-06-01"));
        r.setRate(new BigDecimal("5.00"));

        when(rateSvc.resolveEligibleRate(eq("Brazil-Real"), eq(p.getTransactionDate())))
                .thenReturn(Optional.of(r));

        var resp = conv.convert(p, "Brazil-Real");
        assertEquals(new BigDecimal("61.73"), resp.getConvertedAmount()); // 12.345 * 5 = 61.725 -> 61.73
        assertEquals(new BigDecimal("5.00"), resp.getExchangeRate());
    }

    @Test
    void convert_falha_quandoNaoHaTaxaElegivel() {
        ExchangeRateService rateSvc = mock(ExchangeRateService.class);
        ConversionService conv = new ConversionService(rateSvc);

        Purchase p = new Purchase();
        p.setDescription("Book");
        p.setTransactionDate(LocalDate.parse("2026-01-20"));
        p.setAmountUsd(new BigDecimal("10.00"));

        when(rateSvc.resolveEligibleRate(anyString(), any()))
                .thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class, () -> conv.convert(p, "Brazil-Real"));
        assertTrue(ex.getMessage().toLowerCase().contains("no eligible exchange rate"));
    }
}
