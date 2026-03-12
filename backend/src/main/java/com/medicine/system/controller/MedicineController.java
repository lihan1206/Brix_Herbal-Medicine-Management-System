package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.system.entity.Medicine;
import com.medicine.system.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import com.medicine.system.security.CustomUserDetails;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/medicine")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping
    public Result<?> getMedicines(
        @RequestParam(required = false) Long merchantId,
        @RequestParam(required = false) String name,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false, defaultValue = "1") Long pageNum,
        @RequestParam(required = false, defaultValue = "10") Long pageSize) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
            if (user.getMerchantId() != null) {
                merchantId = user.getMerchantId();
            }
        }
        
        // 如果提供分页参数，返回分页数据结构 { records, total }
        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            LambdaQueryWrapper<Medicine> wrapper = new LambdaQueryWrapper<>();
            wrapper.like(name != null && !name.isEmpty(), Medicine::getName, name);
            wrapper.eq(status != null, Medicine::getStatus, status);
            if (merchantId != null) {
                wrapper.eq(Medicine::getMerchantId, merchantId);
            }
            Page<Medicine> page = new Page<>(pageNum, pageSize);
            Page<Medicine> resultPage = medicineService.page(page, wrapper);
            return Result.success(new java.util.HashMap<String, Object>() {{
                put("records", resultPage.getRecords());
                put("total", resultPage.getTotal());
            }});
        } else {
            List<Medicine> medicines = medicineService.getMedicines(merchantId, name, status);
            return Result.success(medicines);
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @PostMapping
    public Result<Long> addMedicine(@Valid @RequestBody Medicine medicine) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
            if (user.getMerchantId() != null) {
                medicine.setMerchantId(user.getMerchantId());
            }
        }
        Long id = medicineService.addMedicine(medicine);
        return Result.success(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @PutMapping("/{id}")
    public Result<Void> updateMedicine(
        @PathVariable Long id,
        @Valid @RequestBody Medicine medicine) {
        
        Long merchantId = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
            merchantId = user.getMerchantId();
        }

        medicineService.updateMedicine(id, medicine, merchantId);
        return Result.success();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @DeleteMapping("/{id}")
    public Result<Void> deleteMedicine(@PathVariable Long id) {
        Long merchantId = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
            merchantId = user.getMerchantId();
        }

        medicineService.deleteMedicine(id, merchantId);
        return Result.success();
    }
}
