package com.medicine.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medicine.system.entity.User;

public interface UserService extends IService<User> {
    User getByUsername(String username);
}
