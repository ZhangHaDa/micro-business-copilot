package com.weibiz.copilot.ai;

import com.weibiz.copilot.api.dto.ApiDtos.AgentAnswer;
import com.weibiz.copilot.api.dto.ApiDtos.DashboardSummary;
import com.weibiz.copilot.api.dto.ApiDtos.RiskAlert;
import com.weibiz.copilot.service.BusinessMetricsService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AiAdvisorService {

    private static final String SYSTEM_PROMPT = """
            你是面向小微零售门店的经营顾问。你的目标不是闲聊，而是根据真实经营数据给出可执行建议。
            回答规则：
            1. 必须先调用经营数据工具，不得编造销售额、库存或现金流。
            2. 先给结论，再列数据依据、原因判断和今日行动清单。
            3. 不提供贷款审批、投资或法律结论；涉及融资时只提示风险并建议咨询专业人员。
            4. 使用简洁中文，行动建议不超过3条，每条包含负责人建议和验证指标。
            """;

    private final ChatClient chatClient;
    private final BusinessTools businessTools;
    private final BusinessMetricsService businessMetricsService;
    private final boolean aiEnabled;

    public AiAdvisorService(ChatClient.Builder chatClientBuilder, BusinessTools businessTools,
                            BusinessMetricsService businessMetricsService,
                            @Value("${app.ai.enabled:true}") boolean aiEnabled,
                            @Value("${app.ai.api-key:demo-key-not-set}") String apiKey) {
        this.chatClient = chatClientBuilder.build();
        this.businessTools = businessTools;
        this.businessMetricsService = businessMetricsService;
        this.aiEnabled = aiEnabled && !"demo-key-not-set".equals(apiKey);
    }

    public AgentAnswer ask(String question) {
        if (!aiEnabled) {
            return fallbackAnswer("未配置 BeaAPI 密钥，当前使用可演示的规则降级模式。", "fallback");
        }
        try {
            String content = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(question)
                    .tools(businessTools)
                    .call()
                    .content();
            return new AgentAnswer(content, "ai", evidence());
        } catch (RuntimeException exception) {
            return fallbackAnswer("模型服务暂时不可用，已自动切换为规则诊断。", "fallback");
        }
    }

    private AgentAnswer fallbackAnswer(String notice, String mode) {
        DashboardSummary dashboard = businessMetricsService.getDashboard();
        RiskAlert primary = dashboard.alerts().get(0);
        String answer = "%s\n\n结论：%s。\n数据依据：%s\n今日行动：%s\n验证指标：明日复盘销售额、库存周转天数与净现金流。"
                .formatted(notice, primary.title(), primary.detail(), primary.suggestedAction());
        return new AgentAnswer(answer, mode, evidence());
    }

    private List<String> evidence() {
        DashboardSummary dashboard = businessMetricsService.getDashboard();
        return List.of(
                "近7日销售额：" + dashboard.overview().revenue7d() + "元",
                "销售额环比：" + dashboard.overview().revenueGrowthRate() + "%",
                "净现金流：" + dashboard.overview().netCashFlow7d() + "元",
                "风险商品：" + dashboard.overview().riskItemCount() + "个"
        );
    }
}
