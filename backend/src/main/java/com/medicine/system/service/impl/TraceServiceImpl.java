package com.medicine.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicine.system.entity.Trace;
import com.medicine.system.mapper.TraceMapper;
import com.medicine.system.service.TraceService;
import com.medicine.system.exception.BusinessException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TraceServiceImpl extends ServiceImpl<TraceMapper, Trace> implements TraceService {

    @Override
    public List<Trace> getTracesByMedicineId(Long medicineId) {
        LambdaQueryWrapper<Trace> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Trace::getMedicineId, medicineId)
                .eq(Trace::getDeleted, 0)
                .orderByDesc(Trace::getOperateTime); // 按操作时间倒序
        return list(wrapper);
    }

    @Override
    public Long addTrace(Trace trace) {
        LambdaQueryWrapper<Trace> uniq = new LambdaQueryWrapper<>();
        uniq.eq(Trace::getTraceNo, trace.getTraceNo())
            .eq(Trace::getDeleted, 0);
        if (count(uniq) > 0) {
            throw new BusinessException(400, "追溯编号已存在");
        }
        save(trace);
        return trace.getId();
    }
}
