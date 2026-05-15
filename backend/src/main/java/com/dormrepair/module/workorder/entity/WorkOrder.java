package com.dormrepair.module.workorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dormrepair.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_order")
public class WorkOrder extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long requestId;
    private Long reviewerId;
    private LocalDateTime reviewTime;
    private String reviewComment;
    private Long staffId;
    private LocalDateTime assignTime;
    private LocalDateTime startTime;
    private LocalDateTime finishTime;
    private String repairNotes;
    private String materialsUsed;
    private Long acceptorId;
    private LocalDateTime acceptTime;
    private String acceptResult;
    private String acceptComment;
}
