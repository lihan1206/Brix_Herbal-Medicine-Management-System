package com.medicine.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medicine.system.entity.Medicine;

import java.util.List;

public interface MedicineService extends IService<Medicine> {

    /**
     * 查询药材列表
     * @param merchantId 商户ID
     * @param name 药材名称（模糊查询）
     * @param status 状态
     * @return 药材列表
     */
    List<Medicine> getMedicines(Long merchantId, String name, Integer status);

    /**
     * 新增药材
     * @param medicine 药材信息
     * @return 药材ID
     */
    Long addMedicine(Medicine medicine);

    /**
     * 修改药材
     * @param id 药材ID
     * @param medicine 药材信息
     * @param merchantId 商户ID（用于权限校验，可为null）
     */
    void updateMedicine(Long id, Medicine medicine, Long merchantId);

    /**
     * 删除药材
     * @param id 药材ID
     * @param merchantId 商户ID（用于权限校验，可为null）
     */
    void deleteMedicine(Long id, Long merchantId);
}
