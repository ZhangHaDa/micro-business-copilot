package com.weibiz.copilot.service;

import com.weibiz.copilot.api.dto.ApiDtos.DailyTrend;
import com.weibiz.copilot.api.dto.ApiDtos.DashboardSummary;
import com.weibiz.copilot.api.dto.ApiDtos.InventoryView;
import com.weibiz.copilot.api.dto.ApiDtos.RiskAlert;
import com.weibiz.copilot.api.dto.ApiDtos.StoreOverview;
import com.weibiz.copilot.domain.DailyMetric;
import com.weibiz.copilot.domain.InventoryItem;
import com.weibiz.copilot.repository.DailyMetricRepository;
import com.weibiz.copilot.repository.InventoryItemRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class BusinessMetricsService {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private final DailyMetricRepository dailyMetricRepository;
    private final InventoryItemRepository inventoryItemRepository;

    public BusinessMetricsService(DailyMetricRepository dailyMetricRepository,
                                  InventoryItemRepository inventoryItemRepository) {
        this.dailyMetricRepository = dailyMetricRepository;
        this.inventoryItemRepository = inventoryItemRepository;
    }

    public DashboardSummary getDashboard() {
        List<DailyMetric> metrics = dailyMetricRepository.findAllByOrderByBusinessDateAsc();
        List<InventoryItem> inventory = inventoryItemRepository.findAllByOrderByStockQuantityDesc();

        List<DailyMetric> latest = tail(metrics, 7);
        List<DailyMetric> previous = previousWindow(metrics, 7);

        BigDecimal revenue = sum(latest, MetricField.REVENUE);
        BigDecimal previousRevenue = sum(previous, MetricField.REVENUE);
        BigDecimal grossProfit = sum(latest, MetricField.GROSS_PROFIT);
        BigDecimal netCashFlow = sum(latest, MetricField.CASH_IN)
                .subtract(sum(latest, MetricField.CASH_OUT));
        int orders = latest.stream().mapToInt(DailyMetric::getOrderCount).sum();
        BigDecimal growth = percentageChange(revenue, previousRevenue);
        BigDecimal grossMargin = revenue.signum() == 0
                ? BigDecimal.ZERO
                : grossProfit.multiply(ONE_HUNDRED).divide(revenue, 1, RoundingMode.HALF_UP);

        List<InventoryView> inventoryViews = inventory.stream().map(this::toInventoryView).toList();
        int riskItems = (int) inventoryViews.stream().filter(view -> !"健康".equals(view.status())).count();
        BigDecimal inventoryValue = inventory.stream()
                .map(item -> item.getCostPrice().multiply(BigDecimal.valueOf(item.getStockQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        StoreOverview overview = new StoreOverview(money(revenue), growth, grossMargin, money(netCashFlow),
                orders, inventoryValue, riskItems);
        List<RiskAlert> alerts = buildAlerts(overview, inventoryViews);
        List<DailyTrend> trends = latest.stream().map(this::toTrend).toList();
        return new DashboardSummary(overview, alerts, trends, inventoryViews);
    }

    private List<RiskAlert> buildAlerts(StoreOverview overview, List<InventoryView> inventory) {
        List<RiskAlert> alerts = new ArrayList<>();
        if (overview.revenueGrowthRate().compareTo(BigDecimal.valueOf(-5)) < 0) {
            alerts.add(new RiskAlert("高", "销售额连续走弱",
                    "近7日销售额较前7日下降 " + overview.revenueGrowthRate().abs() + "%",
                    "检查客单价与订单量变化，对高复购商品发起定向促销。"));
        }
        if (overview.netCashFlow7d().signum() < 0) {
            alerts.add(new RiskAlert("高", "经营现金流为负",
                    "近7日净现金流为 " + overview.netCashFlow7d() + " 元",
                    "暂停非刚性采购，优先处理滞销库存并核对应收款。"));
        }
        inventory.stream().filter(item -> "缺货风险".equals(item.status())).limit(2).forEach(item ->
                alerts.add(new RiskAlert("中", item.name() + "可能缺货",
                        "预计库存仅可支撑 " + item.stockDays() + " 天",
                        "结合补货周期生成小批量补货单。")));
        inventory.stream().filter(item -> "积压风险".equals(item.status())).limit(2).forEach(item ->
                alerts.add(new RiskAlert("中", item.name() + "库存积压",
                        "预计库存可支撑 " + item.stockDays() + " 天",
                        "降低采购量并设计组合促销，加快资金周转。")));
        if (alerts.isEmpty()) {
            alerts.add(new RiskAlert("低", "经营状态平稳",
                    "当前未发现高优先级异常", "保持每日复盘并关注库存周转。"));
        }
        return alerts;
    }

    private InventoryView toInventoryView(InventoryItem item) {
        BigDecimal stockDays = item.getAverageDailySales().signum() == 0
                ? BigDecimal.valueOf(999)
                : BigDecimal.valueOf(item.getStockQuantity())
                .divide(item.getAverageDailySales(), 1, RoundingMode.HALF_UP);
        String status = stockDays.compareTo(BigDecimal.valueOf(3)) < 0 ? "缺货风险"
                : stockDays.compareTo(BigDecimal.valueOf(30)) > 0 ? "积压风险" : "健康";
        BigDecimal value = item.getCostPrice().multiply(BigDecimal.valueOf(item.getStockQuantity()))
                .setScale(2, RoundingMode.HALF_UP);
        return new InventoryView(item.getSku(), item.getName(), item.getCategory(),
                item.getStockQuantity(), stockDays, value, status);
    }

    private DailyTrend toTrend(DailyMetric metric) {
        return new DailyTrend(metric.getBusinessDate(), money(metric.getRevenue()),
                money(metric.getGrossProfit()), money(metric.getCashIn().subtract(metric.getCashOut())),
                metric.getOrderCount());
    }

    private List<DailyMetric> tail(List<DailyMetric> metrics, int size) {
        return metrics.subList(Math.max(0, metrics.size() - size), metrics.size());
    }

    private List<DailyMetric> previousWindow(List<DailyMetric> metrics, int size) {
        int end = Math.max(0, metrics.size() - size);
        int start = Math.max(0, end - size);
        return metrics.subList(start, end);
    }

    private BigDecimal sum(List<DailyMetric> metrics, MetricField field) {
        return metrics.stream().map(field::value).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal percentageChange(BigDecimal current, BigDecimal previous) {
        if (previous.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return current.subtract(previous).multiply(ONE_HUNDRED)
                .divide(previous, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private enum MetricField {
        REVENUE {
            BigDecimal value(DailyMetric metric) { return metric.getRevenue(); }
        },
        GROSS_PROFIT {
            BigDecimal value(DailyMetric metric) { return metric.getGrossProfit(); }
        },
        CASH_IN {
            BigDecimal value(DailyMetric metric) { return metric.getCashIn(); }
        },
        CASH_OUT {
            BigDecimal value(DailyMetric metric) { return metric.getCashOut(); }
        };

        abstract BigDecimal value(DailyMetric metric);
    }
}
