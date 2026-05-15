package com.dormrepair.module.repair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dormrepair.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("repair_request")
public class RepairRequest extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String requestNo;
    private Long studentId;
    private Long roomId;
    private String category;
    private String description;
    private Integer emergency;
    private String status;
    private String rejectReason;
    private Integer rating;
    private String feedback;
}
