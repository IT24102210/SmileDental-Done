package com.dental.repository;

import com.dental.entity.InventoryItem;
import com.dental.entity.InventoryItem.ItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    Optional<InventoryItem> findByItemCode(String itemCode);
    List<InventoryItem> findByCategory(String category);
    List<InventoryItem> findByStatus(ItemStatus status);
    
    @Query("SELECT i FROM InventoryItem i WHERE i.currentStock <= i.minimumStock")
    List<InventoryItem> findLowStockItems();
    
    @Query("SELECT i FROM InventoryItem i WHERE i.expiryDate <= :date AND i.status = 'ACTIVE'")
    List<InventoryItem> findExpiringItems(LocalDateTime date);
    
    @Query("SELECT i FROM InventoryItem i WHERE i.itemName LIKE %:name% OR i.itemCode LIKE %:code%")
    List<InventoryItem> findByNameOrCodeContaining(String name, String code);
}
