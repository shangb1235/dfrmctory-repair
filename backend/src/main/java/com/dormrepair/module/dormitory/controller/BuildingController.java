package com.dormrepair.module.dormitory.controller;

import com.dormrepair.common.Result;
import com.dormrepair.module.dormitory.entity.Building;
import com.dormrepair.module.dormitory.service.BuildingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

@Api(tags = "宿舍楼管理")
@RestController
@RequestMapping("/api/building")
public class BuildingController {

    private final BuildingService buildingService;

    public BuildingController(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    @ApiOperation("分页查询宿舍楼")
    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String name) {
        return Result.ok(buildingService.page(page, size, name));
    }

    @ApiOperation("根据ID查询宿舍楼")
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return Result.ok(buildingService.getById(id));
    }

    @ApiOperation("新增宿舍楼")
    @PostMapping
    public Result<?> create(@RequestBody Building building) {
        return Result.ok(buildingService.create(building));
    }

    @ApiOperation("更新宿舍楼")
    @PutMapping
    public Result<?> update(@RequestBody Building building) {
        return Result.ok(buildingService.update(building));
    }

    @ApiOperation("删除宿舍楼")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        buildingService.delete(id);
        return Result.ok();
    }
}
