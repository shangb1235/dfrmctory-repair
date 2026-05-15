package com.dormrepair.module.repair.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dormrepair.module.repair.entity.RepairRequest;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RepairDao extends BaseMapper<RepairRequest> {
}
