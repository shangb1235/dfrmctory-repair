package com.dormrepair.module.workorder.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dormrepair.module.workorder.entity.WorkOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WorkOrderDao extends BaseMapper<WorkOrder> {
}
