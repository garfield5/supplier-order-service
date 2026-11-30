package com.garfield5.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderControllerTest {
    private final OrderService service = mock(OrderService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new OrderController(service))
                .setControllerAdvice(new OrderExceptionHandler())
                .build();
    }

    @Test
    void createsOrder() throws Exception {
        when(service.create(new CreateOrderRequest("SKU-001", 2)))
                .thenReturn(new OrderResponse(1L, "SKU-001", 2));

        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productCode":"SKU-001","quantity":2}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/orders/1"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void retrievesOrder() throws Exception {
        when(service.find(1L)).thenReturn(new OrderResponse(1L, "SKU-001", 2));

        mvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productCode").value("SKU-001"))
                .andExpect(jsonPath("$.quantity").value(2));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"productCode\":\" \",\"quantity\":2}",
            "{\"productCode\":\"SKU-001\",\"quantity\":0}",
            "{\"productCode\":\"SKU-001\"}"
    })
    void rejectsInvalidOrder(String body) throws Exception {
        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void returnsNotFoundForUnknownOrder() throws Exception {
        when(service.find(2L)).thenThrow(new OrderNotFoundException(2L));

        mvc.perform(get("/orders/2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Order 2 was not found"));
    }
}
