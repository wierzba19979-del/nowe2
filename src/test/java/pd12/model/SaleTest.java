package pd12.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SaleTest {

    @Test
    void shouldCalculateRevenue() {
        Sale sale = Sale.initialize(
                LocalDate.of(2026, 1, 1),
                "P001",
                "Laptop",
                "Electronics",
                2,
                new BigDecimal("3500.00")
        );
        assertEquals(new BigDecimal("7000.00"), sale.getRevenue()
        );
    }
}