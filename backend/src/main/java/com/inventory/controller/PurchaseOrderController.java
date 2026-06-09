package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PageResult;
import com.inventory.entity.PurchaseOrder;
import com.inventory.entity.PurchaseOrderItem;
import com.inventory.entity.StockInRecord;
import com.inventory.entity.Supplier;
import com.inventory.entity.Warehouse;
import com.inventory.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<Map<String, Object>>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(name = "status", required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(purchaseOrderService.list(page, pageSize, status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(purchaseOrderService.getDetail(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PurchaseOrder>> create(
            @RequestBody Map<String, Object> request) {
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderCode(request.get("orderCode") != null && !((String) request.get("orderCode")).isEmpty()
                ? (String) request.get("orderCode")
                : "PO-" + System.currentTimeMillis());
        order.setSupplierId(toLong(request.get("supplierId")));
        order.setWarehouseId(toLong(request.get("warehouseId")));
        if (request.get("expectedDate") != null) {
            order.setExpectedDate(java.time.LocalDate.parse((String) request.get("expectedDate")));
        }
        order.setNotes((String) request.get("notes"));
        order.setCreatedBy(1L);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itemMaps = (List<Map<String, Object>>) request.get("items");
        List<PurchaseOrderItem> items = new java.util.ArrayList<>();
        if (itemMaps != null) {
            for (Map<String, Object> im : itemMaps) {
                PurchaseOrderItem item = new PurchaseOrderItem();
                item.setProductId(toLong(im.get("productId")));
                item.setQuantity(toInt(im.get("quantity")));
                if (im.get("unitPrice") != null) {
                    item.setUnitPrice(new java.math.BigDecimal(im.get("unitPrice").toString()));
                }
                item.setReceivedQuantity(0);
                items.add(item);
            }
        }

        return ResponseEntity.ok(ApiResponse.ok(purchaseOrderService.create(order, items)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PurchaseOrder>> update(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        PurchaseOrder existing = purchaseOrderService.getById(id);
        if (request.containsKey("orderCode")) {
            existing.setOrderCode((String) request.get("orderCode"));
        }
        if (request.containsKey("supplierId")) {
            existing.setSupplierId(toLong(request.get("supplierId")));
        }
        if (request.containsKey("warehouseId")) {
            existing.setWarehouseId(toLong(request.get("warehouseId")));
        }
        if (request.get("expectedDate") != null) {
            existing.setExpectedDate(java.time.LocalDate.parse((String) request.get("expectedDate")));
        }
        if (request.containsKey("notes")) {
            existing.setNotes((String) request.get("notes"));
        }
        return ResponseEntity.ok(ApiResponse.ok(purchaseOrderService.update(existing)));
    }

    @PutMapping("/{id}/items")
    public ResponseEntity<ApiResponse<?>> updateItems(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itemMaps = (List<Map<String, Object>>) request.get("items");
        List<PurchaseOrderItem> items = new java.util.ArrayList<>();
        if (itemMaps != null) {
            for (Map<String, Object> im : itemMaps) {
                PurchaseOrderItem item = new PurchaseOrderItem();
                item.setProductId(toLong(im.get("productId")));
                item.setQuantity(toInt(im.get("quantity")));
                if (im.get("unitPrice") != null) {
                    item.setUnitPrice(new java.math.BigDecimal(im.get("unitPrice").toString()));
                }
                item.setReceivedQuantity(0);
                items.add(item);
            }
        }
        purchaseOrderService.updateItems(id, items);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<?>> changeStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        purchaseOrderService.changeStatus(id, request.get("status"));
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PutMapping("/{id}/receive")
    public ResponseEntity<ApiResponse<StockInRecord>> receive(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(purchaseOrderService.receive(id)));
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).longValue();
        return Long.parseLong(value.toString());
    }

    private Integer toInt(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).intValue();
        return Integer.parseInt(value.toString());
    }
}
