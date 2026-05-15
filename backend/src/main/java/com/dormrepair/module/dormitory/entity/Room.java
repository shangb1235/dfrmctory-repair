package com.dormrepair.module.dormitory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dormrepair.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dormitory_room")
public class Room extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long buildingId;
    private String roomNumber;
    private Integer floor;
    private Integer capacity;
    private Integer occupied;
    private Integer status;
}
