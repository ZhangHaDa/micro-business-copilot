package com.weibiz.copilot.service;

import com.weibiz.copilot.api.dto.ApiDtos.DashboardSummary;
import com.weibiz.copilot.domain.DailyMetric;
import com.weibiz.copilot.domain.InventoryItem;
import com.weibiz.copilot.repository.DailyMetricRepository;
import com.weibiz.copilot.repository.InventoryItemRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BusinessMetricsServiceTest {

    @Test
    void calculatesDecliningRevenueAndInventoryRisk() {
        DailyMetricRepository metricRepository = mock(DailyMetricRepository.class);
        InventoryItemRepository inventoryRepository = mock(InventoryItemRepository.class);
        when(metricRepository.findAllByOrderByBusinessDateAsc()).thenReturn(metrics());
        when(inventoryRepository.findAllByOrderByStockQuantityDesc()).thenReturn(List.of(
                new InventoryItem("SKU-1", "测试商品", "食品", 2,
                        BigDecimal.ONE, BigDecimal.TEN, BigDecimal.valueOf(15))
        ));

        BusinessMetricsService service = new BusinessMetricsService(metricRepository, inventoryRepository);
        DashboardSummary dashboard = service.getDashboard();

        assertThat(dashboard.overview().revenueGrowthRate()).isNegative();
        assertThat(dashboard.overview().riskItemCount()).isEqualTo(1);
        assertThat(dashboard.alerts()).anyMatch(alert -> alert.title().contains("销售额"));
        assertThat(dashboard.alerts()).anyMatch(alert -> alert.title().contains("缺货"));
    }

    private List<DailyMetric> metrics() {
        List<DailyMetric> result = new ArrayList<>();
        LocalDate start = LocalDate.of(2026, 7, 1);
        for (int i = 0; i < 14; i++) {
            BigDecimal revenue = i < 7 ? BigDecimal.valueOf(1000) : BigDecimal.valueOf(800);
            result.add(new DailyMetric(start.plusDays(i), revenue, revenue.multiply(BigDecimal.valueOf(0.3)),
                    revenue, BigDecimal.valueOf(700), 20));
        }
        return result;
    }
}
