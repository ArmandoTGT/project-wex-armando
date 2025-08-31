package com.armando.wex.web;

import com.armando.wex.domain.Purchase;
import com.armando.wex.service.ConversionService;
import com.armando.wex.service.PurchaseService;
import com.armando.wex.web.dto.PurchaseResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PurchaseControllerTest {

    @Test
    void create_purchase_fail() throws Exception {
        PurchaseService svc = Mockito.mock(PurchaseService.class);
        ConversionService conv = Mockito.mock(ConversionService.class);

        PurchaseController controller = new PurchaseController(svc, conv);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        String body = """
      { "description": "%s", "transactionDate":"2025-06-20", "amountUsd": 10.00 }
      """.formatted("X".repeat(51));

        mvc.perform(post("/api/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_purchase() throws Exception {
        PurchaseService svc = Mockito.mock(PurchaseService.class);
        ConversionService conv = Mockito.mock(ConversionService.class);

        Purchase p = new Purchase();
        p.setDescription("Ok");
        p.setTransactionDate(LocalDate.parse("2025-06-20"));
        p.setAmountUsd(new BigDecimal("10.00"));

        Mockito.when(svc.create(Mockito.any())).thenReturn(p);

        PurchaseController controller = new PurchaseController(svc, conv);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        String body = """
      { "description": "Ok", "transactionDate":"2025-06-20", "amountUsd": 10.00 }
      """;

        mvc.perform(post("/api/purchases")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Ok"));
    }
}
