package com.armando.wex.service;

import com.armando.wex.domain.ExchangeRate;
import com.armando.wex.repo.ExchangeRateRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExchangeRateServiceTest {

    @Test
    void importCsv_useEffectiveDate() {
        String csv = String.join("\n",
                "Country - Currency Description,Effective Date,Exchange Rate,Record Date",
                "Brazil-Real,2025-06-01,5.00,2025-06-30"
        );
        MockMultipartFile file = new MockMultipartFile("file", "rates.csv", "text/csv",
                csv.getBytes(StandardCharsets.UTF_8));

        ExchangeRateRepository repo = mock(ExchangeRateRepository.class);
        when(repo.findEligibleByExact(eq("Brazil-Real"),
                any(LocalDate.class), any(LocalDate.class))).thenReturn(List.of());
        when(repo.save(any(ExchangeRate.class))).thenAnswer(inv -> inv.getArgument(0));

        ExchangeRateService svc = new ExchangeRateService(repo);
        var result = svc.importCsv(file);

        assertEquals(1, result.get("inserted"));
        assertEquals(0, result.get("updated"));

        ArgumentCaptor<ExchangeRate> captor = ArgumentCaptor.forClass(ExchangeRate.class);
        verify(repo).save(captor.capture());
        ExchangeRate e = captor.getValue();
        assertEquals("Brazil-Real", e.getDescription());
        assertEquals(LocalDate.parse("2025-06-01"), e.getEffectiveDate()); // usa Effective Date
        assertEquals(new BigDecimal("5.00"), e.getRate());
    }

}
