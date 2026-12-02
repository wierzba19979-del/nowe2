package pd12.exporter;

import lombok.SneakyThrows;
import pd12.model.Report;
import pd12.model.ProductRevenue;
import pd12.model.CategoryStats;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReportExporterTest {

    @TempDir
    Path tempDir;

    @SneakyThrows
    @Test
    void shouldExportReportToJson(){
        ProductRevenue product = ProductRevenue.initialize(
                "P001",
                "Laptop",
                new BigDecimal("7000.00")
        );
        CategoryStats category = CategoryStats.initialize(
                "Electronics",
                new BigDecimal("7000.00"),
                new BigDecimal("3500.00")
        );
        Report report = Report.initialize(
                new BigDecimal("7000.00"),
                List.of(product),
                List.of(category),
                LocalDate.of(2026, 1, 1)
        );
        ReportExporter exporter = new ReportExporter();
        exporter.exportJson(report, tempDir.toString());
        Path jsonFile = tempDir.resolve("report.json");

        assertTrue(Files.exists(jsonFile));
        String json = Files.readString(jsonFile);
        assertTrue(json.contains("\"totalRevenue\""));
        assertTrue(json.contains("7000.00"));
        assertTrue(json.contains("Laptop"));
        assertTrue(json.contains("2026-01-01"));
    }

    @SneakyThrows
    @Test
    void shouldExportSummaryToCsv() {
        List<CategoryStats> categories = List.of(
                CategoryStats.initialize(
                        "Electronics",
                        new BigDecimal("7000.00"),
                        new BigDecimal("3500.00")
                ),
                CategoryStats.initialize(
                        "Books",
                        new BigDecimal("500.00"),
                        new BigDecimal("50.00")
                )
        );
        ReportExporter exporter = new ReportExporter();
        exporter.exportSummaryCsv(categories, tempDir.toString());
        Path csvFile = tempDir.resolve("summary.csv");

        assertTrue(Files.exists(csvFile));
        String csv = Files.readString(csvFile);
        assertTrue(csv.contains("category,revenue,average_price"));
        assertTrue(csv.contains("Electronics,7000.00,3500.00"));
        assertTrue(csv.contains("Books,500.00,50.00"));
    }

    @SneakyThrows
    @Test
    void shouldCreateOutputDirectoryIfItDoesNotExist(){
        Path outputDirectory = tempDir.resolve("new-output");
        ReportExporter exporter = new ReportExporter();
        exporter.exportJson(
                Report.initialize(
                        new BigDecimal("0"),
                        List.of(),
                        List.of(),
                        null
                ),
                outputDirectory.toString()
        );

        assertTrue(Files.exists(outputDirectory));
        assertTrue(Files.exists(outputDirectory.resolve("report.json")));
    }
}
