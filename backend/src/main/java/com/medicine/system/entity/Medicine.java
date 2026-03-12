package com.medicine.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("medicine")
public class Medicine {
    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "药材编码不能为空")
    private String code;

    @NotBlank(message = "药材名称不能为空")
    private String name;

    @NotBlank(message = "规格不能为空")
    private String spec;

    private String category;

    private String origin;

    @DecimalMin(value = "0.00", message = "价格不能为负数")
    private BigDecimal price;

    @NotBlank(message = "单位不能为空")
    private String unit;

    private Long merchantId;

    private Integer status; // 0-停用, 1-启用

    private Integer deleted;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
