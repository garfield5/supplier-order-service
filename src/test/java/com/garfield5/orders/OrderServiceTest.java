package com.garfield5.orders;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrderServiceTest {
    private final OrderRepository repository = mock(OrderRepository.class);
    private final OrderService service = new OrderService(repository);

    @Test
    void createsOrderAndUsesGeneratedId() {
        Order saved = persistedOrder();
        when(repository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            assertEquals("SKU-001", order.getProductCode());
            assertEquals(2, order.getQuantity());
            return saved;
        });

        assertEquals(new OrderResponse(1L, "SKU-001", 2),
                service.create(new CreateOrderRequest("SKU-001", 2)));
    }

    @Test
    void retrievesOrder() {
        Order order = persistedOrder();
        when(repository.findById(1L)).thenReturn(Optional.of(order));

        assertEquals(new OrderResponse(1L, "SKU-001", 2), service.find(1L));
    }

    @Test
    void rejectsUnknownOrder() {
        when(repository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.find(2L));
    }

    private Order persistedOrder() {
        Order order = mock(Order.class);
        when(order.getId()).thenReturn(1L);
        when(order.getProductCode()).thenReturn("SKU-001");
        when(order.getQuantity()).thenReturn(2);
        return order;
    }
}
