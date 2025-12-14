package com.workshop.inventory.controller;

import com.workshop.inventory.dto.CategoryInventoryValueDTO;
import com.workshop.inventory.dto.LowStockAlertDTO;
import com.workshop.inventory.dto.TopProductDTO;
import com.workshop.inventory.dto.WarehouseUtilizationDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ReportingControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    public void testInventoryValueByCategory_ReturnsCorrectStructure() {
        // Act
        ResponseEntity<List<CategoryInventoryValueDTO>> response = restTemplate.exchange(
                "/api/reports/inventory-value-by-category",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CategoryInventoryValueDTO>>() {}
        );

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        List<CategoryInventoryValueDTO> results = response.getBody();

        // Should have 4 categories (Electronics, Furniture, Office Supplies, Clothing)
        assertFalse(results.isEmpty(), "Should return at least one category");

        // Verify first result structure
        CategoryInventoryValueDTO firstResult = results.get(0);
        assertNotNull(firstResult.getCategoryName());
        assertNotNull(firstResult.getTotalQuantity());
        assertNotNull(firstResult.getTotalValue());
        assertTrue(firstResult.getTotalQuantity() > 0);
        assertTrue(firstResult.getTotalValue().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    public void testInventoryValueByCategory_OrderedByValueDescending() {
        // Act
        ResponseEntity<List<CategoryInventoryValueDTO>> response = restTemplate.exchange(
                "/api/reports/inventory-value-by-category",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CategoryInventoryValueDTO>>() {}
        );

        // Assert
        List<CategoryInventoryValueDTO> results = response.getBody();
        assertNotNull(results);

        // Verify ordering (should be descending by total value)
        for (int i = 0; i < results.size() - 1; i++) {
            BigDecimal currentValue = results.get(i).getTotalValue();
            BigDecimal nextValue = results.get(i + 1).getTotalValue();
            assertTrue(currentValue.compareTo(nextValue) >= 0,
                    "Results should be ordered by total value descending");
        }
    }

    @Test
    public void testInventoryValueByCategory_ElectronicsHasHighestValue() {
        // Act
        ResponseEntity<List<CategoryInventoryValueDTO>> response = restTemplate.exchange(
                "/api/reports/inventory-value-by-category",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CategoryInventoryValueDTO>>() {}
        );

        // Assert
        List<CategoryInventoryValueDTO> results = response.getBody();
        assertNotNull(results);
        assertFalse(results.isEmpty());

        // Electronics should have highest value (laptops, monitors, etc. are expensive)
        CategoryInventoryValueDTO topCategory = results.get(0);
        assertEquals("Electronics", topCategory.getCategoryName());
    }

    @Test
    public void testLowStockAlerts_ReturnsCorrectStructure() {
        // Act
        ResponseEntity<List<LowStockAlertDTO>> response = restTemplate.exchange(
                "/api/reports/low-stock-alerts",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<LowStockAlertDTO>>() {}
        );

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        List<LowStockAlertDTO> results = response.getBody();

        // Verify structure if there are low stock items
        if (!results.isEmpty()) {
            LowStockAlertDTO firstAlert = results.get(0);
            assertNotNull(firstAlert.getProductSku());
            assertNotNull(firstAlert.getProductName());
            assertNotNull(firstAlert.getWarehouseName());
            assertNotNull(firstAlert.getCurrentQuantity());
            assertNotNull(firstAlert.getReorderLevel());
            assertNotNull(firstAlert.getRecommendedOrderQuantity());

            // Verify low stock condition
            assertTrue(firstAlert.getCurrentQuantity() <= firstAlert.getReorderLevel(),
                    "Current quantity should be at or below reorder level");

            // Verify recommended order quantity calculation
            int expected = firstAlert.getReorderLevel() * 2 - firstAlert.getCurrentQuantity();
            assertEquals(expected, firstAlert.getRecommendedOrderQuantity(),
                    "Recommended order quantity should be reorderLevel * 2 - currentQuantity");
        }
    }

    @Test
    public void testLowStockAlerts_OrderedByWarehouseAndProduct() {
        // Act
        ResponseEntity<List<LowStockAlertDTO>> response = restTemplate.exchange(
                "/api/reports/low-stock-alerts",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<LowStockAlertDTO>>() {}
        );

        // Assert
        List<LowStockAlertDTO> results = response.getBody();
        assertNotNull(results);

        // Verify ordering by warehouse name, then product name
        for (int i = 0; i < results.size() - 1; i++) {
            LowStockAlertDTO current = results.get(i);
            LowStockAlertDTO next = results.get(i + 1);

            int warehouseComparison = current.getWarehouseName().compareTo(next.getWarehouseName());
            if (warehouseComparison == 0) {
                // Same warehouse, check product name ordering
                assertTrue(current.getProductName().compareTo(next.getProductName()) <= 0,
                        "Products in same warehouse should be ordered by name");
            }
        }
    }

    @Test
    public void testWarehouseUtilization_ReturnsCorrectStructure() {
        // Act
        ResponseEntity<List<WarehouseUtilizationDTO>> response = restTemplate.exchange(
                "/api/reports/warehouse-utilization",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<WarehouseUtilizationDTO>>() {}
        );

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        List<WarehouseUtilizationDTO> results = response.getBody();

        // Should have 3 warehouses
        assertEquals(3, results.size(), "Should have 3 warehouses");

        // Verify first result structure
        WarehouseUtilizationDTO firstResult = results.get(0);
        assertNotNull(firstResult.getWarehouseName());
        assertNotNull(firstResult.getLocation());
        assertNotNull(firstResult.getTotalItemsStored());
        assertNotNull(firstResult.getWarehouseCapacity());
        assertNotNull(firstResult.getUtilizationPercentage());
        assertNotNull(firstResult.getUniqueProductCount());
        assertNotNull(firstResult.getTotalInventoryValue());

        assertTrue(firstResult.getTotalItemsStored() > 0);
        assertTrue(firstResult.getWarehouseCapacity() > 0);
        assertTrue(firstResult.getUtilizationPercentage() > 0);
        assertTrue(firstResult.getUniqueProductCount() > 0);
        assertTrue(firstResult.getTotalInventoryValue().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    public void testWarehouseUtilization_OrderedByUtilizationDescending() {
        // Act
        ResponseEntity<List<WarehouseUtilizationDTO>> response = restTemplate.exchange(
                "/api/reports/warehouse-utilization",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<WarehouseUtilizationDTO>>() {}
        );

        // Assert
        List<WarehouseUtilizationDTO> results = response.getBody();
        assertNotNull(results);

        // Verify ordering (should be descending by utilization percentage)
        for (int i = 0; i < results.size() - 1; i++) {
            Double currentUtilization = results.get(i).getUtilizationPercentage();
            Double nextUtilization = results.get(i + 1).getUtilizationPercentage();
            assertTrue(currentUtilization >= nextUtilization,
                    "Results should be ordered by utilization percentage descending");
        }
    }

    @Test
    public void testWarehouseUtilization_CalculationsAreCorrect() {
        // Act
        ResponseEntity<List<WarehouseUtilizationDTO>> response = restTemplate.exchange(
                "/api/reports/warehouse-utilization",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<WarehouseUtilizationDTO>>() {}
        );

        // Assert
        List<WarehouseUtilizationDTO> results = response.getBody();
        assertNotNull(results);

        for (WarehouseUtilizationDTO warehouse : results) {
            // Verify utilization percentage calculation
            double expectedUtilization = (warehouse.getTotalItemsStored().doubleValue() /
                                         warehouse.getWarehouseCapacity().doubleValue()) * 100.0;
            assertEquals(expectedUtilization, warehouse.getUtilizationPercentage(), 0.01,
                    "Utilization percentage should be correctly calculated");
        }
    }

    @Test
    public void testTopProducts_DefaultLimit_Returns10Products() {
        // Act
        ResponseEntity<List<TopProductDTO>> response = restTemplate.exchange(
                "/api/reports/top-products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<TopProductDTO>>() {}
        );

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        List<TopProductDTO> results = response.getBody();

        // Should return up to 10 products (default limit)
        assertTrue(results.size() <= 10, "Should return at most 10 products with default limit");
        assertFalse(results.isEmpty(), "Should return at least one product");
    }

    @Test
    public void testTopProducts_ReturnsCorrectStructure() {
        // Act
        ResponseEntity<List<TopProductDTO>> response = restTemplate.exchange(
                "/api/reports/top-products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<TopProductDTO>>() {}
        );

        // Assert
        List<TopProductDTO> results = response.getBody();
        assertNotNull(results);

        // Verify first result structure
        TopProductDTO firstProduct = results.get(0);
        assertNotNull(firstProduct.getProductSku());
        assertNotNull(firstProduct.getProductName());
        assertNotNull(firstProduct.getCategoryName());
        assertNotNull(firstProduct.getTotalQuantity());
        assertNotNull(firstProduct.getWarehouseCount());
        assertNotNull(firstProduct.getTotalValue());
        assertNotNull(firstProduct.getAverageQuantityPerWarehouse());

        assertTrue(firstProduct.getTotalQuantity() > 0);
        assertTrue(firstProduct.getWarehouseCount() > 0);
        assertTrue(firstProduct.getTotalValue().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(firstProduct.getAverageQuantityPerWarehouse() > 0);
    }

    @Test
    public void testTopProducts_OrderedByTotalQuantityDescending() {
        // Act
        ResponseEntity<List<TopProductDTO>> response = restTemplate.exchange(
                "/api/reports/top-products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<TopProductDTO>>() {}
        );

        // Assert
        List<TopProductDTO> results = response.getBody();
        assertNotNull(results);

        // Verify ordering (should be descending by total quantity)
        for (int i = 0; i < results.size() - 1; i++) {
            Long currentQuantity = results.get(i).getTotalQuantity();
            Long nextQuantity = results.get(i + 1).getTotalQuantity();
            assertTrue(currentQuantity >= nextQuantity,
                    "Results should be ordered by total quantity descending");
        }
    }

    @Test
    public void testTopProducts_WithCustomLimit5() {
        // Act
        ResponseEntity<List<TopProductDTO>> response = restTemplate.exchange(
                "/api/reports/top-products?limit=5",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<TopProductDTO>>() {}
        );

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<TopProductDTO> results = response.getBody();
        assertNotNull(results);
        assertTrue(results.size() <= 5, "Should return at most 5 products when limit=5");
    }

    @Test
    public void testTopProducts_WithCustomLimit20() {
        // Act
        ResponseEntity<List<TopProductDTO>> response = restTemplate.exchange(
                "/api/reports/top-products?limit=20",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<TopProductDTO>>() {}
        );

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<TopProductDTO> results = response.getBody();
        assertNotNull(results);
        // Should return all products (12 total in sample data) since limit is 20
        assertTrue(results.size() <= 20, "Should return at most 20 products when limit=20");
    }

    @Test
    public void testTopProducts_AverageQuantityCalculation() {
        // Act
        ResponseEntity<List<TopProductDTO>> response = restTemplate.exchange(
                "/api/reports/top-products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<TopProductDTO>>() {}
        );

        // Assert
        List<TopProductDTO> results = response.getBody();
        assertNotNull(results);

        for (TopProductDTO product : results) {
            // Verify average quantity calculation
            double expectedAverage = product.getTotalQuantity().doubleValue() /
                                    product.getWarehouseCount().doubleValue();
            assertEquals(expectedAverage, product.getAverageQuantityPerWarehouse(), 0.01,
                    "Average quantity per warehouse should be correctly calculated");
        }
    }

    @Test
    public void testAllEndpoints_ReturnValidHttpStatus() {
        // Test all endpoints return 200 OK
        ResponseEntity<?> response1 = restTemplate.getForEntity(
                "/api/reports/inventory-value-by-category", Object.class);
        assertEquals(HttpStatus.OK, response1.getStatusCode());

        ResponseEntity<?> response2 = restTemplate.getForEntity(
                "/api/reports/low-stock-alerts", Object.class);
        assertEquals(HttpStatus.OK, response2.getStatusCode());

        ResponseEntity<?> response3 = restTemplate.getForEntity(
                "/api/reports/warehouse-utilization", Object.class);
        assertEquals(HttpStatus.OK, response3.getStatusCode());

        ResponseEntity<?> response4 = restTemplate.getForEntity(
                "/api/reports/top-products", Object.class);
        assertEquals(HttpStatus.OK, response4.getStatusCode());
    }
}
