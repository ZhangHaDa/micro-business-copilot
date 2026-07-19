package com.weibiz.copilot.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weibiz.copilot.api.dto.ApiDtos.DashboardSummary;
import com.weibiz.copilot.service.BusinessMetricsService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class BusinessTools {

    private final BusinessMetricsService businessMetricsService;
    private final ObjectMapper objectMapper;

    public BusinessTools(BusinessMetricsService businessMetricsService, ObjectMapper objectMapper) {
        this.businessMetricsService = businessMetricsService;
        this.objectMapper = objectMapper;
    }

    @Tool(description = "获取门店近7日经营指标、风险、趋势和库存状态。回答经营问题前必须调用。")
    public String getStoreOperatingSnapshot() {
        DashboardSummary dashboard = businessMetricsService.getDashboard();
        try {
            return objectMapper.writeValueAsString(dashboard);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("经营数据序列化失败", exception);
        }
    }
}
