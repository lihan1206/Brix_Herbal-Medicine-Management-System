package com.medicine.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Date;

@Data
@TableName("trace")
public class Trace {
    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "追溯编号不能为空")
    private String traceNo;

    @NotNull(message = "药材ID不能为空")
    private Long medicineId;

    private Long merchantId;

    @NotBlank(message = "追溯节点不能为空")
    private String node;

    @NotBlank(message = "操作人不能为空")
    private String operator;

    @NotNull(message = "操作时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date operateTime;

    private Integer deleted;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
