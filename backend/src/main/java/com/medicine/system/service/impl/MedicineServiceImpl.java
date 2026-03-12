package com.medicine.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicine.system.entity.Medicine;
import com.medicine.system.exception.BusinessException;
import com.medicine.system.mapper.MedicineMapper;
import com.medicine.system.service.MedicineService;
import com.medicine.system.entity.Inventory;
import com.medicine.system.mapper.InventoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Service
public class MedicineServiceImpl extends ServiceImpl<MedicineMapper, Medicine> implements MedicineService {

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private com.medicine.system.service.MerchantService merchantService;

    @Override
    public List<Medicine> getMedicines(Long merchantId, String name, Integer status) {
        LambdaQueryWrapper<Medicine> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), Medicine::getName, name);
        wrapper.eq(status != null, Medicine::getStatus, status);
        if (merchantId != null) {
            wrapper.eq(Medicine::getMerchantId, merchantId);
        }
        return this.list(wrapper);
    }

    @Override
    public Long addMedicine(Medicine medicine) {
        // 检查编码是否重复
        if (checkCodeExists(medicine.getCode(), null)) {
            throw new BusinessException("药材编码已存在");
        }
        
        // 校验商户审核状态
        if (medicine.getMerchantId() != null) {
            com.medicine.system.entity.Merchant merchant = merchantService.getById(medicine.getMerchantId());
            if (merchant == null) {
                 throw new BusinessException("商户不存在");
            }
            if (merchant.getStatus() != 1) {
                 throw new com.medicine.system.exception.MerchantNotApprovedException("商户未审核通过，无法新增药材");
            }
        }

        if (medicine.getStatus() == null) {
            medicine.setStatus(1); // 默认启用
        }
        this.save(medicine);
        return medicine.getId();
    }

    @Override
    public void updateMedicine(Long id, Medicine medicine, Long merchantId) {
        Medicine exist = this.getById(id);
        if (exist == null) {
            throw new BusinessException(404, "药材不存在");
        }
        
        // 权限校验
        if (merchantId != null && !merchantId.equals(exist.getMerchantId())) {
            throw new BusinessException(403, "无权操作该药材");
        }

        // 检查编码是否重复
        if (checkCodeExists(medicine.getCode(), id)) {
            throw new BusinessException("药材编码已存在");
        }

        medicine.setId(id);
        
        boolean hasInventory = checkInventoryExists(id);
        if (hasInventory) {
            if ((StringUtils.hasText(medicine.getName()) && !medicine.getName().equals(exist.getName())) ||
                (StringUtils.hasText(medicine.getOrigin()) && !medicine.getOrigin().equals(exist.getOrigin())) ||
                (StringUtils.hasText(medicine.getSpec()) && !medicine.getSpec().equals(exist.getSpec()))) {
                throw new BusinessException("该药材已关联库存，仅可修改状态");
            }
        }

        // 如果是商户修改，不能修改所属商户ID（防止篡改）
        if (merchantId != null) {
            medicine.setMerchantId(exist.getMerchantId());
        }
        this.updateById(medicine);
    }

    @Override
    public void deleteMedicine(Long id, Long merchantId) {
        Medicine exist = this.getById(id);
        if (exist == null) {
            throw new BusinessException(404, "药材不存在");
        }
        
        // 权限校验
        if (merchantId != null && !merchantId.equals(exist.getMerchantId())) {
            throw new BusinessException(403, "无权操作该药材");
        }

        // 校验：仅未上架(status=0)且无库存的药材可删除
        if (exist.getStatus() == 1) {
            throw new BusinessException("药材已上架，无法删除");
        }
        if (checkInventoryExists(id)) {
            throw new BusinessException("药材已关联库存，无法删除");
        }

        this.removeById(id);
    }

    private boolean checkInventoryExists(Long medicineId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getMedicineId, medicineId)
               .eq(Inventory::getDeleted, 0);
        return inventoryMapper.selectCount(wrapper) > 0;
    }

    private boolean checkCodeExists(String code, Long excludeId) {
        LambdaQueryWrapper<Medicine> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Medicine::getCode, code);
        if (excludeId != null) {
            wrapper.ne(Medicine::getId, excludeId);
        }
        return this.count(wrapper) > 0;
    }
}
