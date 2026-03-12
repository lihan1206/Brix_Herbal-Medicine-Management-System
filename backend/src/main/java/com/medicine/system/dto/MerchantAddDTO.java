package com.medicine.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class MerchantAddDTO {
    @NotBlank(message = "商户名称不能为空")
    private String name;

    private String address;

    private String contact;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "登录用户名不能为空")
    private String username;
    
    // Optional: password, can default to 123456
    private String password;
}
