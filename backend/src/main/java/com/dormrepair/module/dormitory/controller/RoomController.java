package com.dormrepair.module.dormitory.controller;

import com.dormrepair.common.Result;
import com.dormrepair.module.dormitory.entity.Room;
import com.dormrepair.module.dormitory.service.RoomService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "房间管理")
@RestController
@RequestMapping("/api/room")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @ApiOperation("分页查询房间")
    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) Long buildingId) {
        return Result.ok(roomService.page(page, size, buildingId));
    }

    @ApiOperation("房间详情")
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return Result.ok(roomService.getById(id));
    }

    @ApiOperation("新增房间")
    @PostMapping
    public Result<?> create(@RequestBody Room room) {
        return Result.ok(roomService.create(room));
    }

    @ApiOperation("更新房间")
    @PutMapping
    public Result<?> update(@RequestBody Room room) {
        return Result.ok(roomService.update(room));
    }

    @ApiOperation("删除房间")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roomService.delete(id);
        return Result.ok();
    }

    @ApiOperation("查询房间床位")
    @GetMapping("/{roomId}/beds")
    public Result<?> getBeds(@PathVariable Long roomId) {
        return Result.ok(roomService.getBeds(roomId));
    }

    @ApiOperation("分配床位")
    @PostMapping("/bed/assign")
    public Result<?> assignBed(@RequestBody Map<String, Long> params) {
        roomService.assignBed(params.get("bedId"), params.get("studentId"));
        return Result.ok();
    }

    @ApiOperation("退宿")
    @PostMapping("/bed/checkout/{bedId}")
    public Result<?> checkoutBed(@PathVariable Long bedId) {
        roomService.checkoutBed(bedId);
        return Result.ok();
    }
}
