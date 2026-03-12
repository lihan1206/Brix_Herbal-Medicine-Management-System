package com.medicine.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicine.system.entity.Medicine;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MedicineMapper extends BaseMapper<Medicine> {
}
