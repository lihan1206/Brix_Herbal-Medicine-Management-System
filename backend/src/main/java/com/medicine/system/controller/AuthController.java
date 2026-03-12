package com.medicine.system.controller;

import com.medicine.system.common.Result;
import com.medicine.system.dto.LoginDTO;
import com.medicine.system.entity.User;
import com.medicine.system.service.UserService;
import com.medicine.system.utils.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private com.medicine.system.service.MerchantService merchantService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO) {
        User user = userService.getByUsername(loginDTO.getUsername());
        if (user == null) {
            return Result.error(401, "用户名不存在");
        }
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            return Result.error(401, "密码错误");
        }

        String token = jwtUtil.generateToken(user.getUsername());
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("username", user.getUsername());
        map.put("role", user.getRole());
        map.put("merchantId", user.getMerchantId());
        
        if (user.getMerchantId() != null) {
            com.medicine.system.entity.Merchant merchant = merchantService.getById(user.getMerchantId());
            if (merchant != null) {
                map.put("merchantStatus", merchant.getStatus());
            }
        }
        
        return Result.success(map);
    }
}
