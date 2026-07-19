package com.weibiz.copilot.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "daily_metric")
public class DailyMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate businessDate;
    private BigDecimal revenue;
    private BigDecimal grossProfit;
    private BigDecimal cashIn;
    private BigDecimal cashOut;
    private int orderCount;

    protected DailyMetric() {
    }

    public DailyMetric(LocalDate businessDate, BigDecimal revenue, BigDecimal grossProfit,
                       BigDecimal cashIn, BigDecimal cashOut, int orderCount) {
        this.businessDate = businessDate;
        this.revenue = revenue;
        this.grossProfit = grossProfit;
        this.cashIn = cashIn;
        this.cashOut = cashOut;
        this.orderCount = orderCount;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getBusinessDate() {
        return businessDate;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public BigDecimal getGrossProfit() {
        return grossProfit;
    }

    public BigDecimal getCashIn() {
        return cashIn;
    }

    public BigDecimal getCashOut() {
        return cashOut;
    }

    public int getOrderCount() {
        return orderCount;
    }
}
