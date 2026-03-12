package com.medicine.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medicine.system.entity.Inventory;

import java.util.List;

public interface InventoryService extends IService<Inventory> {
    
    /**
     * 查询库存列表
     * @param medicineId 药材ID
     * @param merchantId 商户ID
     * @return 库存列表
     */
    List<Inventory> getInventories(Long medicineId, Long merchantId);
    
    /**
     * 新增库存
     * @param inventory 库存信息
     * @return 库存ID
     */
    Long addInventory(Inventory inventory);
    
    /**
     * 修改库存
     * @param id 库存ID
     * @param quantity 数量
     */
    void updateInventory(Long id, Integer quantity);
}
