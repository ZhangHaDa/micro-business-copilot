const money = new Intl.NumberFormat('zh-CN', {maximumFractionDigits: 0});

const metricGrid = document.querySelector('#metricGrid');
const riskList = document.querySelector('#riskList');
const trendChart = document.querySelector('#trendChart');
const inventoryBody = document.querySelector('#inventoryBody');
const answerBox = document.querySelector('#answer');
const evidenceList = document.querySelector('#evidenceList');
const agentMode = document.querySelector('#agentMode');
const questionInput = document.querySelector('#question');

async function loadDashboard() {
    const response = await fetch('/api/dashboard');
    if (!response.ok) throw new Error('经营数据读取失败');
    const data = await response.json();
    renderMetrics(data.overview);
    renderRisks(data.alerts);
    renderTrend(data.trend);
    renderInventory(data.inventory);
    document.querySelector('#lastUpdated').textContent = `更新于 ${new Date().toLocaleTimeString('zh-CN', {hour: '2-digit', minute: '2-digit'})}`;
}

function renderMetrics(overview) {
    const growthClass = Number(overview.revenueGrowthRate) < 0 ? 'negative' : 'positive';
    const items = [
        ['近7日销售额', `¥${money.format(overview.revenue7d)}`, `环比 ${overview.revenueGrowthRate}%`, growthClass],
        ['综合毛利率', `${overview.grossMarginRate}%`, `${overview.orders7d} 笔订单`, ''],
        ['经营净现金流', `¥${money.format(overview.netCashFlow7d)}`, '销售回款减经营支出', Number(overview.netCashFlow7d) < 0 ? 'negative' : 'positive'],
        ['库存占用资金', `¥${money.format(overview.inventoryValue)}`, `${overview.riskItemCount} 个风险商品`, overview.riskItemCount > 0 ? 'negative' : 'positive']
    ];
    metricGrid.innerHTML = items.map(([label, value, note, css]) => `
        <article class="metric-card">
            <p class="metric-label">${label}</p>
            <p class="metric-value">${value}</p>
            <p class="metric-note ${css}">${note}</p>
        </article>`).join('');
}

function renderRisks(alerts) {
    riskList.innerHTML = alerts.map(alert => `
        <article class="risk-item">
            <div class="risk-top">
                <span class="risk-title">${escapeHtml(alert.title)}</span>
                <span class="tag ${levelClass(alert.level)}">${alert.level}优先级</span>
            </div>
            <p>${escapeHtml(alert.detail)}</p>
            <p><strong>建议：</strong>${escapeHtml(alert.suggestedAction)}</p>
        </article>`).join('');
}

function renderTrend(trend) {
    const maxRevenue = Math.max(...trend.map(item => Number(item.revenue)), 1);
    trendChart.innerHTML = trend.map(item => {
        const height = Math.max(8, Number(item.revenue) / maxRevenue * 128);
        return `<div class="trend-column">
            <div class="bar-wrap"><div class="bar" style="height:${height}px"><span>¥${money.format(item.revenue)}</span></div></div>
            <div class="bar-label">${item.date.slice(5)}<br>${item.orderCount}单</div>
        </div>`;
    }).join('');
}

function renderInventory(inventory) {
    inventoryBody.innerHTML = inventory.map(item => `
        <tr>
            <td><strong>${escapeHtml(item.name)}</strong><br><span class="muted">${escapeHtml(item.sku)}</span></td>
            <td>${escapeHtml(item.category)}</td>
            <td>${item.stockQuantity}</td>
            <td>${item.stockDays}</td>
            <td>¥${money.format(item.inventoryValue)}</td>
            <td class="status-text ${item.status === '健康' ? 'healthy' : 'risk'}">${escapeHtml(item.status)}</td>
        </tr>`).join('');
}

document.querySelector('#agentForm').addEventListener('submit', async event => {
    event.preventDefault();
    const question = questionInput.value.trim();
    if (!question) return;
    const button = document.querySelector('#askButton');
    button.disabled = true;
    button.textContent = '分析中...';
    answerBox.textContent = '正在调用经营数据工具并生成建议...';
    evidenceList.innerHTML = '';
    try {
        const response = await fetch('/api/agent/ask', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({question})
        });
        if (!response.ok) throw new Error('分析请求失败');
        const data = await response.json();
        answerBox.textContent = data.answer;
        agentMode.textContent = data.mode === 'ai' ? 'AI 工具调用' : '规则降级';
        evidenceList.innerHTML = data.evidence.map(item => `<li>${escapeHtml(item)}</li>`).join('');
    } catch (error) {
        answerBox.textContent = `${error.message}，请稍后重试。`;
        agentMode.textContent = '请求失败';
    } finally {
        button.disabled = false;
        button.textContent = '开始分析';
    }
});

document.querySelectorAll('.prompt-chip').forEach(button => {
    button.addEventListener('click', () => {
        questionInput.value = button.dataset.prompt;
        questionInput.focus();
    });
});

document.querySelector('#refreshButton').addEventListener('click', () => loadDashboard().catch(showLoadError));

function levelClass(level) {
    return level === '高' ? 'high' : level === '中' ? 'medium' : 'low';
}

function escapeHtml(value) {
    return String(value).replace(/[&<>'"]/g, char => ({'&':'&amp;','<':'&lt;','>':'&gt;',"'":'&#39;','"':'&quot;'}[char]));
}

function showLoadError(error) {
    metricGrid.innerHTML = `<article class="metric-card"><p class="metric-label">加载失败</p><p>${escapeHtml(error.message)}</p></article>`;
}

loadDashboard().catch(showLoadError);
