package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.system.dto.InventoryUpdateDTO;
import com.medicine.system.entity.Inventory;
import com.medicine.system.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import com.medicine.system.security.CustomUserDetails;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {
    
    @Autowired
    private InventoryService inventoryService;
    
    @GetMapping
    public Result<?> getInventories(
        @RequestParam(required = false) Long medicineId,
        @RequestParam(required = false) Long merchantId,
        @RequestParam(required = false, defaultValue = "1") Long pageNum,
        @RequestParam(required = false, defaultValue = "10") Long pageSize) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
            if (user.getMerchantId() != null) {
                merchantId = user.getMerchantId();
            }
        }
        
        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
            if (medicineId != null) {
                wrapper.eq(Inventory::getMedicineId, medicineId);
            }
            if (merchantId != null) {
                wrapper.eq(Inventory::getMerchantId, merchantId);
            }
            wrapper.eq(Inventory::getDeleted, 0);
            Page<Inventory> page = new Page<>(pageNum, pageSize);
            Page<Inventory> resultPage = inventoryService.page(page, wrapper);
            return Result.success(new java.util.HashMap<String, Object>() {{
                put("records", resultPage.getRecords());
                put("total", resultPage.getTotal());
            }});
        } else {
            List<Inventory> inventories = inventoryService.getInventories(medicineId, merchantId);
            return Result.success(inventories);
        }
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @PostMapping
    public Result<Long> addInventory(@Valid @RequestBody Inventory inventory) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
            if (user.getMerchantId() != null) {
                inventory.setMerchantId(user.getMerchantId());
            }
        }
        Long id = inventoryService.addInventory(inventory);
        return Result.success(id);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @PutMapping("/{id}")
    public Result<Void> updateInventory(
        @PathVariable Long id,
        @RequestBody @Valid InventoryUpdateDTO updateDTO) {
        // In real app, check ownership
        inventoryService.updateInventory(id, updateDTO.getQuantity());
        return Result.success();
    }
}
