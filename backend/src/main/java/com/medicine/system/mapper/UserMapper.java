package com.medicine.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicine.system.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
