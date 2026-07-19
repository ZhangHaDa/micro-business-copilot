package com.weibiz.copilot.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ApiDtos {

    private ApiDtos() {
    }

    public record AskRequest(
            @NotBlank(message = "问题不能为空")
            @Size(max = 500, message = "问题不能超过500字")
            String question) {
    }

    public record AgentAnswer(String answer, String mode, List<String> evidence) {
    }

    public record DashboardSummary(StoreOverview overview, List<RiskAlert> alerts,
                                   List<DailyTrend> trend, List<InventoryView> inventory) {
    }

    public record StoreOverview(BigDecimal revenue7d, BigDecimal revenueGrowthRate,
                                BigDecimal grossMarginRate, BigDecimal netCashFlow7d,
                                int orders7d, BigDecimal inventoryValue, int riskItemCount) {
    }

    public record RiskAlert(String level, String title, String detail, String suggestedAction) {
    }

    public record DailyTrend(LocalDate date, BigDecimal revenue, BigDecimal grossProfit,
                             BigDecimal netCashFlow, int orderCount) {
    }

    public record InventoryView(String sku, String name, String category, int stockQuantity,
                                BigDecimal stockDays, BigDecimal inventoryValue, String status) {
    }
}
