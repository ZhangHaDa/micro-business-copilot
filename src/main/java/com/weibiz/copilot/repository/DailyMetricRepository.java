package com.weibiz.copilot.repository;

import com.weibiz.copilot.domain.DailyMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DailyMetricRepository extends JpaRepository<DailyMetric, Long> {
    List<DailyMetric> findAllByOrderByBusinessDateAsc();
}
