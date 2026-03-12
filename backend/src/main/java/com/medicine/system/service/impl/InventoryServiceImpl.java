package com.medicine.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicine.system.entity.Inventory;
import com.medicine.system.exception.BusinessException;
import com.medicine.system.mapper.InventoryMapper;
import com.medicine.system.service.InventoryService;
import com.medicine.system.entity.Medicine;
import com.medicine.system.service.MedicineService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    @Autowired
    private MedicineService medicineService;

    @Override
    public List<Inventory> getInventories(Long medicineId, Long merchantId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        if (medicineId != null) {
            wrapper.eq(Inventory::getMedicineId, medicineId);
        }
        if (merchantId != null) {
            wrapper.eq(Inventory::getMerchantId, merchantId);
        }
        wrapper.eq(Inventory::getDeleted, 0);
        return list(wrapper);
    }

    @Override
    public Long addInventory(Inventory inventory) {
        // 校验药材是否审核通过 (Status=1)
        Medicine medicine = medicineService.getById(inventory.getMedicineId());
        if (medicine == null || medicine.getStatus() != 1) {
            throw new BusinessException("药材未审核或未上架，无法添加库存");
        }

        // 校验是否存在相同批次的库存
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getMedicineId, inventory.getMedicineId())
                .eq(Inventory::getBatchNo, inventory.getBatchNo())
                .eq(Inventory::getDeleted, 0);
        
        if (inventory.getMerchantId() != null) {
            wrapper.eq(Inventory::getMerchantId, inventory.getMerchantId());
        }

        long count = count(wrapper);
        if (count > 0) {
            throw new BusinessException("该药材批次库存已存在");
        }

        save(inventory);
        return inventory.getId();
    }

    @Override
    public void updateInventory(Long id, Integer quantity) {
        Inventory inventory = getById(id);
        if (inventory == null || inventory.getDeleted() == 1) {
            throw new BusinessException("库存不存在");
        }

        inventory.setQuantity(quantity);
        updateById(inventory);
    }
}
