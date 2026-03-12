package com.medicine.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medicine.system.entity.Trace;

import java.util.List;

public interface TraceService extends IService<Trace> {
    
    /**
     * 查询药材追溯记录
     * @param medicineId 药材ID
     * @return 追溯记录列表
     */
    List<Trace> getTracesByMedicineId(Long medicineId);
    
    /**
     * 新增追溯记录
     * @param trace 追溯信息
     * @return 追溯ID
     */
    Long addTrace(Trace trace);
}
