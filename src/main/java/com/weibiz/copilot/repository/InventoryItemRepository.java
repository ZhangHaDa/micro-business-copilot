package com.weibiz.copilot.repository;

import com.weibiz.copilot.domain.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    List<InventoryItem> findAllByOrderByStockQuantityDesc();
}
