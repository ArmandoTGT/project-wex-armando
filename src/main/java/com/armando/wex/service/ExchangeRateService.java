package com.armando.wex.service;

import com.opencsv.CSVReaderHeaderAware;
import com.armando.wex.domain.ExchangeRate;
import com.armando.wex.repo.ExchangeRateRepository;
import com.armando.wex.support.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ExchangeRateService {

    private final ExchangeRateRepository repo;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final List<String> DESC_COLUMNS = List.of(
            "Country - Currency Description"
    );
    private static final List<String> RATE_COLUMNS = List.of("Exchange Rate");
    private static final List<String> DATE_COLUMNS = List.of("Effective Date");

    public ExchangeRateService(ExchangeRateRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Map<String, Object> importCsv(MultipartFile file) {
        int inserted = 0;
        int updated = 0;
        try (Reader reader = new InputStreamReader(file.getInputStream())) {
            CSVReaderHeaderAware csv = new CSVReaderHeaderAware(reader);
            Map<String, String> row;
            while ((row = csv.readMap()) != null) {
                String desc = firstNonNull(row, DESC_COLUMNS);
                String rateStr = firstNonNull(row, RATE_COLUMNS);
                String dateStr = firstNonNull(row, DATE_COLUMNS);
                if (desc == null || rateStr == null || dateStr == null) continue;

                final String descTrim = desc.trim();
                BigDecimal rate = new BigDecimal(rateStr.trim());
                LocalDate date = LocalDate.parse(dateStr.trim(), FMT);

                var eligible = repo.findEligibleByExact(descTrim,
                        date, date.minusMonths(6));

                var sameDay = eligible.stream()
                        .filter(e -> e.getEffectiveDate().equals(date))
                        .findFirst();

                if (sameDay.isPresent()) {
                    var e = sameDay.get();
                    e.setRate(rate);
                    repo.save(e);
                    updated++;
                } else {
                    var e = new ExchangeRate();
                    e.setDescription(descTrim);
                    e.setEffectiveDate(date);
                    e.setRate(rate);
                    repo.save(e);
                    inserted++;
                }
            }
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Failed to import CSV: " + ex.getMessage());
        }
        return Map.of("inserted", inserted, "updated", updated);
    }

    public Optional<ExchangeRate> resolveEligibleRate(String descriptionRaw, LocalDate purchaseDate) {
        final String description = descriptionRaw.trim().toLowerCase(Locale.ROOT);
        var exact = repo.findEligibleByExact(description, purchaseDate, purchaseDate.minusMonths(6));
        if (!exact.isEmpty()) return Optional.of(exact.get(0));

        return Optional.empty();
    }

    private static String firstNonNull(Map<String, String> row, List<String> keys) {
        for (String k : keys) {
            if (row.containsKey(k) && row.get(k) != null && !row.get(k).isBlank()) {
                return row.get(k);
            }
        }
        return null;
    }
}
