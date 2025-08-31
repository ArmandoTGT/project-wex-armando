package com.armando.wex.web;

import com.armando.wex.repo.ExchangeRateRepository;
import com.armando.wex.service.ExchangeRateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/rates")
public class RatesController {

    private final ExchangeRateService exchangeRateService;
    private final ExchangeRateRepository exchangeRateRepository;

    public RatesController(ExchangeRateService exchangeRateService, ExchangeRateRepository exchangeRateRepository) {
        this.exchangeRateService = exchangeRateService;
        this.exchangeRateRepository = exchangeRateRepository;
    }

    @PostMapping("/import")
    public ResponseEntity<?> importCsv(@RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(exchangeRateService.importCsv(file));
    }

    @GetMapping
    public ResponseEntity<?> search(@RequestParam("description") String description) {
        return ResponseEntity.ok(exchangeRateRepository.search(description));
    }
}
