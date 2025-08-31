package com.armando.wex;

import com.armando.wex.web.dto.CreatePurchaseRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    String base() { return "http://localhost:" + port; }

    @Test
    void convert() {
        var req = new CreatePurchaseRequest();
        req.setDescription("Headset");
        req.setTransactionDate(LocalDate.parse("2025-06-15"));
        req.setAmountUsd(new BigDecimal("100.00"));

        ResponseEntity<Map> post = rest.postForEntity(base()+"/api/purchases", req, Map.class);
        assertEquals(HttpStatus.OK, post.getStatusCode());
        String id = (String) post.getBody().get("id");
        assertNotNull(id);

        ResponseEntity<Map> conv = rest.getForEntity(base()+"/api/purchases/"+id+"/convert?currency=Brazil-Real", Map.class);
        assertEquals(HttpStatus.OK, conv.getStatusCode());
        assertEquals("Brazil-Real", conv.getBody().get("targetCurrency"));
        assertEquals(500.00, conv.getBody().get("convertedAmount"));
    }

    @Test
    void convert_fail() {
        var req = new CreatePurchaseRequest();
        req.setDescription("Old Book");
        req.setTransactionDate(LocalDate.parse("2026-01-20"));
        req.setAmountUsd(new BigDecimal("10.00"));

        ResponseEntity<Map> post = rest.postForEntity(base()+"/api/purchases", req, Map.class);
        String id = (String) post.getBody().get("id");

        ResponseEntity<Map> conv = rest.getForEntity(base()+"/api/purchases/"+id+"/convert?currency=Brazil-Real", Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, conv.getStatusCode());
        assertTrue(String.valueOf(conv.getBody().get("error")).toLowerCase().contains("no eligible exchange rate"));
    }
}
