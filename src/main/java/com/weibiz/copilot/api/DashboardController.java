package com.weibiz.copilot.api;

import com.weibiz.copilot.ai.AiAdvisorService;
import com.weibiz.copilot.api.dto.ApiDtos.AgentAnswer;
import com.weibiz.copilot.api.dto.ApiDtos.AskRequest;
import com.weibiz.copilot.api.dto.ApiDtos.DashboardSummary;
import com.weibiz.copilot.service.BusinessMetricsService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final BusinessMetricsService businessMetricsService;
    private final AiAdvisorService aiAdvisorService;

    public DashboardController(BusinessMetricsService businessMetricsService,
                               AiAdvisorService aiAdvisorService) {
        this.businessMetricsService = businessMetricsService;
        this.aiAdvisorService = aiAdvisorService;
    }

    @GetMapping("/dashboard")
    public DashboardSummary dashboard() {
        return businessMetricsService.getDashboard();
    }

    @PostMapping("/agent/ask")
    public AgentAnswer ask(@Valid @RequestBody AskRequest request) {
        return aiAdvisorService.ask(request.question().trim());
    }
}
