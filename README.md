# 微企罗盘 - 微营智策 Agent

面向小微零售门店的 AI 经营诊断与行动智能体。项目将销售、库存和现金流数据转化为可解释的经营风险与每日行动建议，用于 2026 AI 先锋未来人才大赛度小满命题 Demo。

## 核心能力

- 近 7 日经营指标与趋势分析
- 销售、现金流、缺货与库存积压预警
- Spring AI 工具调用，确保回答引用真实经营数据
- BeaAPI `gpt-5.4` 接入
- API 不可用时自动切换规则诊断，保证演示连续性
- MySQL 数据持久化与自动样例数据

## 快速启动

1. 启动 MySQL：

   ```powershell
   docker compose up -d
   ```

2. 设置环境变量。Spring AI 会自动补全 `/v1/chat/completions`，因此基础地址使用 `https://beeapi.ai`：

   ```powershell
   $env:BEEAPI_API_KEY="你的密钥"
   $env:BEEAPI_BASE_URL="https://beeapi.ai"
   $env:BEEAPI_MODEL="gpt-5.4"
   ```

3. 启动项目：

   ```powershell
   mvn spring-boot:run
   ```

4. 打开 `http://localhost:8080`。

不配置 `BEEAPI_API_KEY` 时，项目仍可启动，Agent 使用规则降级模式。

## API

- `GET /api/dashboard`：经营指标、风险、趋势与库存状态
- `POST /api/agent/ask`：AI 经营问答
- `GET /actuator/health`：服务健康状态

问答示例：

```json
{
  "question": "最近销售额为什么下降？今天应该先做什么？"
}
```

## 安全说明

- 密钥仅通过环境变量读取，不写入源码。
- Demo 数据全部为模拟数据。
- 系统输出为经营辅助建议，不提供贷款审批、投资或法律结论。
