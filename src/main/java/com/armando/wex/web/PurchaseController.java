package com.armando.wex.web;

import com.armando.wex.domain.Purchase;
import com.armando.wex.service.ConversionService;
import com.armando.wex.service.PurchaseService;
import com.armando.wex.web.dto.ConvertedPurchaseResponse;
import com.armando.wex.web.dto.CreatePurchaseRequest;
import com.armando.wex.web.dto.PurchaseResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;
    private final ConversionService conversionService;

    public PurchaseController(PurchaseService purchaseService, ConversionService conversionService) {
        this.purchaseService = purchaseService;
        this.conversionService = conversionService;
    }

    @PostMapping
    public ResponseEntity<PurchaseResponse> create(@Valid @RequestBody CreatePurchaseRequest req) {
        Purchase purchase = purchaseService.create(req);
        return ResponseEntity.ok(new PurchaseResponse(purchase.getId(), purchase.getDescription(), purchase.getTransactionDate(), purchase.getAmountUsd()));
    }

    @GetMapping("/{id}/convert")
    public ResponseEntity<ConvertedPurchaseResponse> convert(@PathVariable("id") String id, @RequestParam("currency") String currency) {
        Purchase purchase = purchaseService.getPurchase(id);
        return ResponseEntity.ok(conversionService.convert(purchase, currency));
    }
}
