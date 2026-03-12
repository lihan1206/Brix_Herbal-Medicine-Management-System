package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.entity.Trace;
import com.medicine.system.service.TraceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import com.medicine.system.security.CustomUserDetails;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/trace")
public class TraceController {
    
    @Autowired
    private TraceService traceService;
    
    @GetMapping("/{medicineId}")
    public Result<List<Trace>> getTracesByMedicineId(@PathVariable Long medicineId) {
        // Need to filter? 
        // Admin: All.
        // Merchant: Own? Or all? Usually trace is public for verification.
        // User: View.
        // So public read is fine, or maybe check ownership if Merchant only wants to see theirs?
        // But trace is "Quality Traceability", usually open.
        // Let's keep it open for now, or maybe add merchantId filter.
        List<Trace> traces = traceService.getTracesByMedicineId(medicineId);
        return Result.success(traces);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @PostMapping
    public Result<Long> addTrace(@Valid @RequestBody Trace trace) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
            if (user.getMerchantId() != null) {
                trace.setMerchantId(user.getMerchantId());
            }
        }
        Long id = traceService.addTrace(trace);
        return Result.success(id);
    }
}
