package com.medicine.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.system.common.Result;
import com.medicine.system.dto.MerchantAddDTO;
import com.medicine.system.dto.MerchantAuditDTO;
import com.medicine.system.dto.MerchantUpdateDTO;
import com.medicine.system.entity.Merchant;
import com.medicine.system.entity.User;
import com.medicine.system.service.MerchantService;
import com.medicine.system.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/merchant")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private UserService userService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Result<Long> addMerchant(@Valid @RequestBody MerchantAddDTO merchantDTO) {
        Long id = merchantService.addMerchant(merchantDTO);
        return Result.success(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Result<Void> updateMerchant(@PathVariable Long id, @Valid @RequestBody MerchantUpdateDTO merchantDTO) {
        merchantService.updateMerchant(id, merchantDTO);
        return Result.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Result<Void> deleteMerchant(@PathVariable Long id) {
        merchantService.deleteMerchant(id);
        return Result.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/audit")
    public Result<Void> auditMerchant(
        @PathVariable Long id,
        @RequestBody @Valid MerchantAuditDTO auditDTO) {
        merchantService.auditMerchant(id, auditDTO.getStatus(), auditDTO.getRejectReason());
        return Result.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Result<?> getMerchants(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false, defaultValue = "1") Long pageNum,
        @RequestParam(required = false, defaultValue = "10") Long pageSize) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        // If pagination params are provided, return paginated data { records, total }
        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
            wrapper.like(name != null && !name.isEmpty(), Merchant::getName, name);
            wrapper.eq(status != null, Merchant::getStatus, status);
            Page<Merchant> page = new Page<>(pageNum, pageSize);
            Page<Merchant> resultPage = merchantService.page(page, wrapper);
            
            // Populate username for current page records
            List<User> users = userService.list(new QueryWrapper<User>().isNotNull("merchant_id"));
            Map<Long, String> merchantUserMap = users.stream()
                .collect(java.util.stream.Collectors.toMap(User::getMerchantId, User::getUsername, (u1, u2) -> u1));
            for (Merchant m : resultPage.getRecords()) {
                m.setUsername(merchantUserMap.get(m.getId()));
            }
            
            return Result.success(new java.util.HashMap<String, Object>() {{
                put("records", resultPage.getRecords());
                put("total", resultPage.getTotal());
            }});
        } else {
            List<Merchant> merchants = merchantService.list();
            if (!merchants.isEmpty()) {
                List<User> users = userService.list(new QueryWrapper<User>().isNotNull("merchant_id"));
                Map<Long, String> merchantUserMap = users.stream()
                    .collect(java.util.stream.Collectors.toMap(User::getMerchantId, User::getUsername, (u1, u2) -> u1));
                for (Merchant m : merchants) {
                    m.setUsername(merchantUserMap.get(m.getId()));
                }
            }
            return Result.success(merchants);
        }
    }
}
