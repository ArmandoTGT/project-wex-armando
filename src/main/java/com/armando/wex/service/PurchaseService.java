package com.armando.wex.service;

import com.armando.wex.domain.Purchase;
import com.armando.wex.repo.PurchaseRepository;
import com.armando.wex.support.ApiException;
import com.armando.wex.web.dto.CreatePurchaseRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PurchaseService {

    private final PurchaseRepository repo;

    public PurchaseService(PurchaseRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Purchase create(CreatePurchaseRequest req) {
        BigDecimal rounded = req.getAmountUsd().setScale(2, RoundingMode.HALF_UP);
        Purchase p = new Purchase();
        p.setDescription(req.getDescription());
        p.setTransactionDate(req.getTransactionDate());
        p.setAmountUsd(rounded);
        return repo.save(p);
    }

    public Purchase getPurchase(String id) {
        return repo.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "Purchase not found"));
    }
}
