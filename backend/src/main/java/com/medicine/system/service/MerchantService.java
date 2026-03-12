package com.medicine.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medicine.system.dto.MerchantAddDTO;
import com.medicine.system.entity.Merchant;

public interface MerchantService extends IService<Merchant> {

    /**
     * 新增商户
     * @param merchantDTO 商户信息
     * @return 商户ID
     */
    Long addMerchant(MerchantAddDTO merchantDTO);

    /**
     * 审核商户
     * @param id 商户ID
     * @param status 审核状态
     * @param rejectReason 拒绝原因
     */
    void auditMerchant(Long id, Integer status, String rejectReason);

    /**
     * 修改商户
     * @param id 商户ID
     * @param merchantDTO 商户信息
     */
    void updateMerchant(Long id, com.medicine.system.dto.MerchantUpdateDTO merchantDTO);

    /**
     * 删除商户
     * @param id 商户ID
     */
    void deleteMerchant(Long id);
}
