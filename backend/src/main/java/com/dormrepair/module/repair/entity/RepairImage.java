package com.dormrepair.module.repair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("repair_request_image")
public class RepairImage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long requestId;
    private String imageUrl;
    private Integer sortOrder;
    private LocalDateTime createTime;
}
