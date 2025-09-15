package com.dental.service;

import com.dental.entity.InventoryItem;
import com.dental.entity.StockMovement;
import com.dental.entity.InventoryItem.ItemStatus;
import com.dental.entity.StockMovement.MovementType;
import com.dental.repository.InventoryItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class
InventoryService {

    @Autowired
    private InventoryItemRepository inventoryItemRepository;

    public List<InventoryItem> getAllItems() {
        return inventoryItemRepository.findAll();
    }

    public Optional<InventoryItem> getItemById(Long id) {
        return inventoryItemRepository.findById(id);
    }

    public Optional<InventoryItem> getItemByCode(String itemCode) {
        return inventoryItemRepository.findByItemCode(itemCode);
    }

    public List<InventoryItem> getItemsByCategory(String category) {
        return inventoryItemRepository.findByCategory(category);
    }

    public List<InventoryItem> getActiveItems() {
        return inventoryItemRepository.findByStatus(ItemStatus.ACTIVE);
    }

    public List<InventoryItem> getLowStockItems() {
        return inventoryItemRepository.findLowStockItems();
    }

    public List<InventoryItem> getExpiringItems(int days) {
        LocalDateTime expiryDate = LocalDateTime.now().plusDays(days);
        return inventoryItemRepository.findExpiringItems(expiryDate);
    }

    public InventoryItem createItem(InventoryItem item) {
        return inventoryItemRepository.save(item);
    }

    public InventoryItem updateItem(Long id, InventoryItem itemDetails) {
        Optional<InventoryItem> itemOpt = inventoryItemRepository.findById(id);
        if (itemOpt.isPresent()) {
            InventoryItem item = itemOpt.get();
            item.setItemName(itemDetails.getItemName());
            item.setDescription(itemDetails.getDescription());
            item.setCategory(itemDetails.getCategory());
            item.setUnitPrice(itemDetails.getUnitPrice());
            item.setMinimumStock(itemDetails.getMinimumStock());
            item.setMaximumStock(itemDetails.getMaximumStock());
            item.setUnitOfMeasure(itemDetails.getUnitOfMeasure());
            item.setSupplier(itemDetails.getSupplier());
            item.setExpiryDate(itemDetails.getExpiryDate());
            item.setStatus(itemDetails.getStatus());
            return inventoryItemRepository.save(item);
        }
        throw new RuntimeException("Item not found with id: " + id);
    }

    public InventoryItem updateItemStatus(Long id, ItemStatus status) {
        Optional<InventoryItem> itemOpt = inventoryItemRepository.findById(id);
        if (itemOpt.isPresent()) {
            InventoryItem item = itemOpt.get();
            item.setStatus(status);
            return inventoryItemRepository.save(item);
        }
        throw new RuntimeException("Item not found with id: " + id);
    }

    public void deleteItem(Long id) {
        inventoryItemRepository.deleteById(id);
    }

    public List<InventoryItem> searchItems(String searchTerm) {
        return inventoryItemRepository.findByNameOrCodeContaining(searchTerm, searchTerm);
    }

    public InventoryItem addStock(Long itemId, Integer quantity, String notes) {
        Optional<InventoryItem> itemOpt = inventoryItemRepository.findById(itemId);
        if (itemOpt.isPresent()) {
            InventoryItem item = itemOpt.get();
            item.setCurrentStock(item.getCurrentStock() + quantity);
            
            // Create stock movement record
            StockMovement movement = new StockMovement(item, MovementType.STOCK_IN, quantity, notes);
            item.getStockMovements().add(movement);
            
            return inventoryItemRepository.save(item);
        }
        throw new RuntimeException("Item not found with id: " + itemId);
    }

    public InventoryItem removeStock(Long itemId, Integer quantity, String notes) {
        Optional<InventoryItem> itemOpt = inventoryItemRepository.findById(itemId);
        if (itemOpt.isPresent()) {
            InventoryItem item = itemOpt.get();
            if (item.getCurrentStock() >= quantity) {
                item.setCurrentStock(item.getCurrentStock() - quantity);
                
                // Create stock movement record
                StockMovement movement = new StockMovement(item, MovementType.STOCK_OUT, quantity, notes);
                item.getStockMovements().add(movement);
                
                // Check if item is out of stock
                if (item.getCurrentStock() == 0) {
                    item.setStatus(ItemStatus.OUT_OF_STOCK);
                }
                
                return inventoryItemRepository.save(item);
            } else {
                throw new RuntimeException("Insufficient stock. Available: " + item.getCurrentStock());
            }
        }
        throw new RuntimeException("Item not found with id: " + itemId);
    }

    public InventoryItem adjustStock(Long itemId, Integer newQuantity, String notes) {
        Optional<InventoryItem> itemOpt = inventoryItemRepository.findById(itemId);
        if (itemOpt.isPresent()) {
            InventoryItem item = itemOpt.get();
            Integer difference = newQuantity - item.getCurrentStock();
            item.setCurrentStock(newQuantity);
            
            // Create stock movement record
            StockMovement movement = new StockMovement(item, MovementType.ADJUSTMENT, Math.abs(difference), notes);
            item.getStockMovements().add(movement);
            
            return inventoryItemRepository.save(item);
        }
        throw new RuntimeException("Item not found with id: " + itemId);
    }

    public String generateItemCode(String category) {
        String prefix = category.substring(0, Math.min(3, category.length())).toUpperCase();
        String timestamp = String.valueOf(System.currentTimeMillis());
        return prefix + timestamp.substring(timestamp.length() - 6);
    }

    public long getTotalItems() {
        return inventoryItemRepository.count();
    }

    public long getLowStockItemsCount() {
        return inventoryItemRepository.findLowStockItems().size();
    }

    public long getExpiringItemsCount(int days) {
        return getExpiringItems(days).size();
    }
}
