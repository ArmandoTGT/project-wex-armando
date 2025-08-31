package com.armando.wex.service;

import com.armando.wex.domain.Purchase;
import com.armando.wex.repo.PurchaseRepository;
import com.armando.wex.web.dto.CreatePurchaseRequest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PurchaseServiceTest {

    @Test
    void create_rounded() {
        PurchaseRepository repo = mock(PurchaseRepository.class);
        when(repo.save(any(Purchase.class))).thenAnswer(inv -> inv.getArgument(0));

        PurchaseService svc = new PurchaseService(repo);

        CreatePurchaseRequest req = new CreatePurchaseRequest();
        req.setDescription("Notebook");
        req.setTransactionDate(LocalDate.parse("2025-06-30"));
        req.setAmountUsd(new BigDecimal("123.4567"));

        Purchase saved = svc.create(req);
        assertEquals(new BigDecimal("123.46"), saved.getAmountUsd());

        ArgumentCaptor<Purchase> cap = ArgumentCaptor.forClass(Purchase.class);
        verify(repo).save(cap.capture());
        assertEquals("Notebook", cap.getValue().getDescription());
    }

    @Test
    void getPurchase_fail() {
        PurchaseRepository repo = mock(PurchaseRepository.class);
        PurchaseService svc = new PurchaseService(repo);

        assertThrows(RuntimeException.class, () -> svc.getPurchase("nope"));
    }
}
