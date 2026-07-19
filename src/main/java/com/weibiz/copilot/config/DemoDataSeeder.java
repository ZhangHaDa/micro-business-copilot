package com.weibiz.copilot.config;

import com.weibiz.copilot.domain.DailyMetric;
import com.weibiz.copilot.domain.InventoryItem;
import com.weibiz.copilot.repository.DailyMetricRepository;
import com.weibiz.copilot.repository.InventoryItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class DemoDataSeeder {

    @Bean
    CommandLineRunner seedDemoData(DailyMetricRepository metricRepository,
                                   InventoryItemRepository inventoryRepository) {
        return args -> {
            if (metricRepository.count() == 0) {
                metricRepository.saveAll(metrics());
            }
            if (inventoryRepository.count() == 0) {
                inventoryRepository.saveAll(inventory());
            }
        };
    }

    private List<DailyMetric> metrics() {
        int[] revenue = {5100, 5250, 4980, 5400, 5320, 5180, 5050, 4920, 4750, 4680, 4410, 4260, 4180, 4010};
        int[] profit = {1530, 1600, 1470, 1670, 1640, 1560, 1510, 1440, 1360, 1320, 1190, 1120, 1080, 1010};
        int[] cashOut = {4200, 4300, 4100, 4350, 4250, 4180, 4200, 4100, 4450, 4700, 3950, 6100, 3900, 3700};
        int[] orders = {126, 130, 122, 134, 132, 127, 125, 121, 118, 114, 109, 105, 102, 98};
        LocalDate start = LocalDate.now().minusDays(13);
        List<DailyMetric> result = new ArrayList<>();
        for (int i = 0; i < revenue.length; i++) {
            result.add(new DailyMetric(start.plusDays(i), bd(revenue[i]), bd(profit[i]),
                    bd(revenue[i] - 120), bd(cashOut[i]), orders[i]));
        }
        return result;
    }

    private List<InventoryItem> inventory() {
        return List.of(
                item("DRK-001", "无糖乌龙茶", "饮料", 8, 3.5, 3.2, 5.5),
                item("DRK-002", "气泡水", "饮料", 96, 2.1, 2.8, 5.0),
                item("FOO-001", "全麦面包", "食品", 5, 2.4, 4.0, 7.5),
                item("FOO-002", "每日坚果", "食品", 58, 1.2, 6.8, 11.9),
                item("HOU-001", "抽纸三连包", "日用", 42, 3.1, 8.5, 13.9),
                item("HOU-002", "洗衣凝珠", "日用", 75, 1.5, 12.0, 19.9),
                item("ICE-001", "香草冰淇淋", "冷冻", 9, 4.2, 3.5, 6.5),
                item("DAI-001", "鲜牛奶", "乳品", 7, 3.0, 4.2, 6.8)
        );
    }

    private InventoryItem item(String sku, String name, String category, int stock,
                               double dailySales, double cost, double price) {
        return new InventoryItem(sku, name, category, stock, bd(dailySales), bd(cost), bd(price));
    }

    private BigDecimal bd(double value) {
        return BigDecimal.valueOf(value);
    }
}
