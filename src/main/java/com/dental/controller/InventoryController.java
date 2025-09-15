package com.dental.controller;

import com.dental.entity.InventoryItem;
import com.dental.entity.InventoryItem.ItemStatus;
import com.dental.service.InventoryService;
import com.dental.dto.MessageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/inventory")
@PreAuthorize("hasRole('INVENTORY_MANAGER')")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getInventoryDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalItems", inventoryService.getTotalItems());
        dashboard.put("lowStockItems", inventoryService.getLowStockItemsCount());
        dashboard.put("expiringItems", inventoryService.getExpiringItemsCount(30));
        dashboard.put("lowStockItemsList", inventoryService.getLowStockItems());
        dashboard.put("expiringItemsList", inventoryService.getExpiringItems(30));
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/items")
    public ResponseEntity<List<InventoryItem>> getAllItems() {
        List<InventoryItem> items = inventoryService.getAllItems();
        return ResponseEntity.ok(items);
    }

    @GetMapping("/items/active")
    public ResponseEntity<List<InventoryItem>> getActiveItems() {
        List<InventoryItem> items = inventoryService.getActiveItems();
        return ResponseEntity.ok(items);
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<InventoryItem> getItemById(@PathVariable Long id) {
        Optional<InventoryItem> item = inventoryService.getItemById(id);
        return item.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/items/code/{itemCode}")
    public ResponseEntity<InventoryItem> getItemByCode(@PathVariable String itemCode) {
        Optional<InventoryItem> item = inventoryService.getItemByCode(itemCode);
        return item.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/items/category/{category}")
    public ResponseEntity<List<InventoryItem>> getItemsByCategory(@PathVariable String category) {
        List<InventoryItem> items = inventoryService.getItemsByCategory(category);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/items/low-stock")
    public ResponseEntity<List<InventoryItem>> getLowStockItems() {
        List<InventoryItem> items = inventoryService.getLowStockItems();
        return ResponseEntity.ok(items);
    }

    @GetMapping("/items/expiring")
    public ResponseEntity<List<InventoryItem>> getExpiringItems(@RequestParam(defaultValue = "30") int days) {
        List<InventoryItem> items = inventoryService.getExpiringItems(days);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/items/search")
    public ResponseEntity<List<InventoryItem>> searchItems(@RequestParam String searchTerm) {
        List<InventoryItem> items = inventoryService.searchItems(searchTerm);
        return ResponseEntity.ok(items);
    }

    @PostMapping("/items")
    public ResponseEntity<?> createItem(@RequestBody InventoryItem item) {
        try {
            if (item.getItemCode() == null || item.getItemCode().isEmpty()) {
                item.setItemCode(inventoryService.generateItemCode(item.getCategory()));
            }
            InventoryItem createdItem = inventoryService.createItem(item);
            return ResponseEntity.ok(createdItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<?> updateItem(@PathVariable Long id, @RequestBody InventoryItem itemDetails) {
        try {
            InventoryItem updatedItem = inventoryService.updateItem(id, itemDetails);
            return ResponseEntity.ok(updatedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/items/{id}/status")
    public ResponseEntity<?> updateItemStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            ItemStatus itemStatus = ItemStatus.valueOf(status.toUpperCase());
            InventoryItem updatedItem = inventoryService.updateItemStatus(id, itemStatus);
            return ResponseEntity.ok(updatedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/items/{id}/stock/add")
    public ResponseEntity<?> addStock(
            @PathVariable Long id,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String notes) {
        try {
            InventoryItem updatedItem = inventoryService.addStock(id, quantity, notes);
            return ResponseEntity.ok(updatedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/items/{id}/stock/remove")
    public ResponseEntity<?> removeStock(
            @PathVariable Long id,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String notes) {
        try {
            InventoryItem updatedItem = inventoryService.removeStock(id, quantity, notes);
            return ResponseEntity.ok(updatedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/items/{id}/stock/adjust")
    public ResponseEntity<?> adjustStock(
            @PathVariable Long id,
            @RequestParam Integer newQuantity,
            @RequestParam(required = false) String notes) {
        try {
            InventoryItem updatedItem = inventoryService.adjustStock(id, newQuantity, notes);
            return ResponseEntity.ok(updatedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Long id) {
        try {
            inventoryService.deleteItem(id);
            return ResponseEntity.ok(new MessageResponse("Item deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
