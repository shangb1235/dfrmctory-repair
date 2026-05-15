package com.dormrepair.module.dormitory.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormrepair.common.exception.BusinessException;
import com.dormrepair.module.dormitory.dao.BuildingDao;
import com.dormrepair.module.dormitory.entity.Building;
import com.dormrepair.module.dormitory.service.BuildingService;
import org.springframework.stereotype.Service;

@Service
public class BuildingServiceImpl implements BuildingService {

    private final BuildingDao buildingDao;

    public BuildingServiceImpl(BuildingDao buildingDao) {
        this.buildingDao = buildingDao;
    }

    @Override
    public Page<Building> page(int page, int size, String name) {
        LambdaQueryWrapper<Building> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(name)) {
            wrapper.like(Building::getName, name);
        }
        wrapper.orderByDesc(Building::getCreateTime);
        return buildingDao.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public Building getById(Long id) {
        Building building = buildingDao.selectById(id);
        if (building == null) {
            throw new BusinessException("宿舍楼不存在");
        }
        return building;
    }

    @Override
    public Building create(Building building) {
        buildingDao.insert(building);
        return building;
    }

    @Override
    public Building update(Building building) {
        Building existing = getById(building.getId());
        buildingDao.updateById(building);
        return building;
    }

    @Override
    public void delete(Long id) {
        getById(id);
        buildingDao.deleteById(id);
    }
}
