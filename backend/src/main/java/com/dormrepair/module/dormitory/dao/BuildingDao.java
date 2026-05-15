package com.dormrepair.module.dormitory.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dormrepair.module.dormitory.entity.Building;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BuildingDao extends BaseMapper<Building> {
}
