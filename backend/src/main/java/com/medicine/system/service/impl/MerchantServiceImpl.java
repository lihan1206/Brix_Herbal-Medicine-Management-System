package com.medicine.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicine.system.dto.MerchantAddDTO;
import com.medicine.system.dto.MerchantUpdateDTO;
import com.medicine.system.entity.Merchant;
import com.medicine.system.entity.User;
import com.medicine.system.exception.BusinessException;
import com.medicine.system.mapper.MerchantMapper;
import com.medicine.system.service.MerchantService;
import com.medicine.system.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements MerchantService {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addMerchant(MerchantAddDTO merchantDTO) {
        // 1. Check if username exists
        if (userService.getByUsername(merchantDTO.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }

        // 2. Save Merchant
        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(merchantDTO, merchant);
        // 默认状态为待审核 (0)
        merchant.setStatus(0);
        this.save(merchant);
        
        // 3. Create User linked to Merchant
        User user = new User();
        user.setUsername(merchantDTO.getUsername());
        String rawPassword = StringUtils.hasText(merchantDTO.getPassword()) ? merchantDTO.getPassword() : "123456";
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(merchant.getName() + "管理员");
        user.setRole("MERCHANT");
        user.setMerchantId(merchant.getId());
        userService.save(user);

        return merchant.getId();
    }

    @Override
    public void auditMerchant(Long id, Integer status, String rejectReason) {
        Merchant merchant = this.getById(id);
        if (merchant == null) {
            throw new BusinessException(404, "商户不存在");
        }
        
        // 业务规则：审核后不可回退
        if (merchant.getStatus() != 0) {
            throw new BusinessException("该商户已审核，无法重复操作");
        }
        
        merchant.setStatus(status);
        // 如果有拒绝原因字段可以设置，目前实体类中没有，暂不保存
        // if (status == 2 && rejectReason != null) { ... }
        
        this.updateById(merchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMerchant(Long id, MerchantUpdateDTO merchantDTO) {
        Merchant merchant = this.getById(id);
        if (merchant == null) {
            throw new BusinessException(404, "商户不存在");
        }
        BeanUtils.copyProperties(merchantDTO, merchant);
        this.updateById(merchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMerchant(Long id) {
        if (!this.removeById(id)) {
            throw new BusinessException(404, "商户不存在");
        }
        
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<>();
        query.eq(User::getMerchantId, id);
        userService.remove(query);
    }
}
