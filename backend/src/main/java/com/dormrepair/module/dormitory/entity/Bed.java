package com.dormrepair.module.dormitory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dormrepair.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dormitory_bed")
public class Bed extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long roomId;
    private String bedNumber;
    private Long studentId;
    private LocalDateTime checkinTime;
    private Integer status;
}
