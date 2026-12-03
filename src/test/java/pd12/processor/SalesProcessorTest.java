package pd12.processor;

import lombok.SneakyThrows;
import org.junit.jupiter.api.io.TempDir;
import pd12.model.CategoryStats;
import pd12.model.ProductRevenue;
import pd12.model.Sale;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SalesProcessorTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldCalculateTotalRevenue() {
        Sale sale1 = Sale.initialize(
                LocalDate.of(2026, 1, 1),
                "P001",
                "Laptop",
                "Electronics",
                2,
                new BigDecimal("300.00")
        );
        Sale sale2 = Sale.initialize(
                LocalDate.of(2026, 1, 2),
                "P002",
                "Mouse",
                "Accessories",
                4,
                new BigDecimal("50.00")
        );
        List<Sale> sales = List.of(sale1, sale2);
        SalesProcessor processor = new SalesProcessor("yyyy-MM-dd");
        BigDecimal result = processor.calculateTotalRevenue(sales);

        assertEquals(new BigDecimal("800.00"), result);
    }

    @Test
    void shouldReturnTopThreeProductsSortedByRevenue() {
        Sale sale1 = Sale.initialize(
                LocalDate.of(2026, 1, 1),
                "P001", "Laptop", "Electronics",
                2, new BigDecimal("1000.00")
        );
        Sale sale2 = Sale.initialize(
                LocalDate.of(2026, 1, 1),
                "P002", "Mouse", "Accessories",
                5, new BigDecimal("50.00")
        );
        Sale sale3 = Sale.initialize(
                LocalDate.of(2026, 1, 1),
                "P003", "Keyboard", "Accessories",
                3, new BigDecimal("100.00")
        );
        Sale sale4 = Sale.initialize(
                LocalDate.of(2026, 1, 1),
                "P004", "Monitor", "Electronics",
                1, new BigDecimal("500.00")
        );
        List<Sale> sales = List.of(sale1, sale2, sale3, sale4);
        SalesProcessor processor = new SalesProcessor("yyyy-MM-dd");
        List<ProductRevenue> result = processor.calculateTopProducts(sales);

        assertEquals(3, result.size());
        assertEquals("Laptop", result.get(0).getProductName());
        assertEquals(new BigDecimal("2000.00"), result.get(0).getRevenue());
        assertEquals("Monitor", result.get(1).getProductName());
        assertEquals(new BigDecimal("500.00"), result.get(1).getRevenue());
        assertEquals("Keyboard", result.get(2).getProductName());
        assertEquals(new BigDecimal("300.00"), result.get(2).getRevenue());
    }

    @Test
    void shouldCalculateCategoryStats() {
        Sale sale1 = Sale.initialize(
                LocalDate.of(2026, 1, 1),
                "P001", "Laptop", "Electronics",
                2, new BigDecimal("1000.00")
        );
        Sale sale2 = Sale.initialize(
                LocalDate.of(2026, 1, 1),
                "P002", "Mouse", "Accessories",
                5, new BigDecimal("50.00")
        );
        Sale sale3 = Sale.initialize(
                LocalDate.of(2026, 1, 2),
                "P003", "Monitor", "Electronics",
                1, new BigDecimal("500.00")
        );
        List<Sale> sales = List.of(sale1, sale2, sale3);
        SalesProcessor processor = new SalesProcessor("yyyy-MM-dd");
        List<CategoryStats> result = processor.calculateCategoryStats(sales);

        assertEquals(2, result.size());
        assertEquals("Electronics", result.get(0).getCategory());
        assertEquals(new BigDecimal("2500.00"), result.get(0).getRevenue());
        assertEquals(new BigDecimal("750.00"), result.get(0).getAveragePrice());
        assertEquals("Accessories", result.get(1).getCategory());
        assertEquals(new BigDecimal("250.00"), result.get(1).getRevenue());
        assertEquals(new BigDecimal("50.00"), result.get(1).getAveragePrice());
    }

    @Test
    void shouldFindBestSalesDate() {
        Sale sale1 = Sale.initialize(
                LocalDate.of(2026, 1, 1),
                "P001", "Laptop", "Electronics",
                2, new BigDecimal("1000.00")
        );
        Sale sale2 = Sale.initialize(
                LocalDate.of(2026, 1, 1),
                "P002", "Mouse", "Accessories",
                2, new BigDecimal("50.00")
        );
        Sale sale3 = Sale.initialize(
                LocalDate.of(2026, 1, 2),
                "P003", "Monitor", "Electronics",
                3, new BigDecimal("500.00")
        );
        List<Sale> sales = List.of(sale1, sale2, sale3);
        SalesProcessor processor = new SalesProcessor("yyyy-MM-dd");
        Optional<LocalDate> result = processor.findBestSalesDate(sales);

        assertEquals(Optional.of(LocalDate.of(2026, 1, 1)), result);
    }

    @Test
    void shouldHandleEmptySalesList() {
        SalesProcessor processor = new SalesProcessor("yyyy-MM-dd");
        List<Sale> sales = List.of();

        assertEquals(new BigDecimal("0"), processor.calculateTotalRevenue(sales));
        assertEquals(0, processor.calculateTopProducts(sales).size());
        assertEquals(0, processor.calculateCategoryStats(sales).size());
        assertEquals(Optional.empty(), processor.findBestSalesDate(sales));
    }

    @SneakyThrows
    @Test
    void shouldLoadSalesFromCsv() {
        Path csvFile = tempDir.resolve("sales.csv");
        Files.writeString(csvFile,
                "date,product_id,product_name,category,quantity,unit_price\n" +
                        "2026-01-01,P001,Laptop,Electronics,2,3500.00\n" +
                        "2026-01-02,P002,Mouse,Accessories,4,50.00\n"
        );
        SalesProcessor processor = new SalesProcessor("yyyy-MM-dd");
        List<Sale> result = processor.loadSales(csvFile.toString());

        assertEquals(2, result.size());
        assertEquals("Laptop", result.get(0).getProductName());
        assertEquals("Mouse", result.get(1).getProductName());
    }

    @SneakyThrows
    @Test
    void shouldSkipInvalidCsvRows(){
        Path csvFile = tempDir.resolve("invalid-sales.csv");
        Files.writeString(csvFile,
                "date,product_id,product_name,category,quantity,unit_price\n" +
                        "2026-01-01,P001,Laptop,Electronics,2,3500.00\n" +
                        "bledna linia\n" +
                        "2026-01-02,P002,Mouse,Accessories,4,50.00\n"
        );
        SalesProcessor processor = new SalesProcessor("yyyy-MM-dd");
        List<Sale> result = processor.loadSales(csvFile.toString());

        assertEquals(2, result.size());
    }

    @Test
    void shouldThrowExceptionWhenCsvFileDoesNotExist() {
        SalesProcessor processor = new SalesProcessor("yyyy-MM-dd");
        Path missingFile = tempDir.resolve("missing.csv");
        assertThrows(IOException.class, () -> processor.loadSales(missingFile.toString()));
    }
}