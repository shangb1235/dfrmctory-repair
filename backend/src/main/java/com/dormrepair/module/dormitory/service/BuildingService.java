package com.dormrepair.module.dormitory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormrepair.module.dormitory.entity.Building;

public interface BuildingService {
    Page<Building> page(int page, int size, String name);
    Building getById(Long id);
    Building create(Building building);
    Building update(Building building);
    void delete(Long id);
}
