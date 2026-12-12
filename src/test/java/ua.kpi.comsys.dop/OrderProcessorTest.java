package ua.kpi.comsys.dop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class OrderProcessorTest {

    private OrderProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new OrderProcessor();
    }

    @Test
    void process_PendingStatus_ReturnsExpectedText() {
        OrderStatus status = new Pending();
        String expected = """
                Order Status: PENDING
                Details: Order is currently pending processing.""";

        assertEquals(expected, processor.process(status));
    }

    @Test
    void process_PaidStatus_ReturnsExpectedText() {
        OrderStatus status = new Paid("PAY-12345", new BigDecimal("199.99"));
        String expected = """
                Order Status: PAID
                Details: Payment ID: PAY-12345
                Amount: $199.99""";

        assertEquals(expected, processor.process(status));
    }

    @Test
    void process_ShippedStatus_ReturnsExpectedText() {
        OrderStatus status = new Shipped("TRACK-987", LocalDate.of(2026, 12, 11));
        String expected = """
                Order Status: SHIPPED
                Details: Tracking Code: TRACK-987 Dispatch Date: 2026-12-11""";

        assertEquals(expected, processor.process(status));
    }

    @Test
    void process_CancelledStatus_ReturnsExpectedText() {
        OrderStatus status = new Cancelled("Out of stock");
        String expected = """
                Order Status: CANCELLED
                Details: Reason: Out of stock""";

        assertEquals(expected, processor.process(status));
    }

    @Test
    void process_NullStatus_ThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> processor.process(null)
        );
        assertEquals("Status cannot be null", ex.getMessage());
    }

    @Test
    void paid_InvalidArguments_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Paid(null, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> new Paid("   ", BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> new Paid("PAY-1", null));
        assertThrows(IllegalArgumentException.class, () -> new Paid("PAY-1", BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new Paid("PAY-1", new BigDecimal("-5.00")));
    }

    @Test
    void shipped_InvalidArguments_ThrowsIllegalArgumentException() {
        LocalDate date = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> new Shipped(null, date));
        assertThrows(IllegalArgumentException.class, () -> new Shipped("", date));
        assertThrows(IllegalArgumentException.class, () -> new Shipped("TRACK-1", null));
    }

    @Test
    void cancelled_InvalidArguments_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Cancelled(null));
        assertThrows(IllegalArgumentException.class, () -> new Cancelled("  \t\n "));
    }
}