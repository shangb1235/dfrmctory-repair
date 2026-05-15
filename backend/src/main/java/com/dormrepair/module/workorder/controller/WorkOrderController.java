package com.dormrepair.module.workorder.controller;

import com.dormrepair.common.Result;
import com.dormrepair.module.workorder.service.WorkOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Api(tags = "维修派单")
@RestController
@RequestMapping("/api/work-order")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @ApiOperation("分页查询工单")
    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) Long staffId) {
        return Result.ok(workOrderService.page(page, size, staffId, null));
    }

    @ApiOperation("查询工单详情(按报修ID)")
    @GetMapping("/request/{requestId}")
    public Result<?> getByRequestId(@PathVariable Long requestId) {
        return Result.ok(workOrderService.getByRequestId(requestId));
    }

    @ApiOperation("审核报修")
    @PostMapping("/review")
    public Result<?> review(@RequestBody Map<String, Object> params, HttpServletRequest httpRequest) {
        Long requestId = Long.valueOf(params.get("requestId").toString());
        Long reviewerId = (Long) httpRequest.getAttribute("userId");
        boolean approved = (Boolean) params.get("approved");
        String comment = (String) params.getOrDefault("comment", "");
        return Result.ok(workOrderService.review(requestId, reviewerId, approved, comment));
    }

    @ApiOperation("派单给维修工")
    @PostMapping("/assign")
    public Result<?> assign(@RequestBody Map<String, Object> params) {
        Long requestId = Long.valueOf(params.get("requestId").toString());
        Long staffId = Long.valueOf(params.get("staffId").toString());
        return Result.ok(workOrderService.assign(requestId, staffId));
    }

    @ApiOperation("开始维修")
    @PostMapping("/start")
    public Result<?> startWork(@RequestBody Map<String, Object> params, HttpServletRequest httpRequest) {
        Long requestId = Long.valueOf(params.get("requestId").toString());
        Long staffId = (Long) httpRequest.getAttribute("userId");
        return Result.ok(workOrderService.startWork(requestId, staffId));
    }

    @ApiOperation("完成维修")
    @PostMapping("/finish")
    public Result<?> finishWork(@RequestBody Map<String, Object> params, HttpServletRequest httpRequest) {
        Long requestId = Long.valueOf(params.get("requestId").toString());
        Long staffId = (Long) httpRequest.getAttribute("userId");
        String repairNotes = (String) params.getOrDefault("repairNotes", "");
        String materialsUsed = (String) params.getOrDefault("materialsUsed", "");
        return Result.ok(workOrderService.finishWork(requestId, staffId, repairNotes, materialsUsed));
    }

    @ApiOperation("验收")
    @PostMapping("/accept")
    public Result<?> accept(@RequestBody Map<String, Object> params, HttpServletRequest httpRequest) {
        Long requestId = Long.valueOf(params.get("requestId").toString());
        Long acceptorId = (Long) httpRequest.getAttribute("userId");
        boolean passed = (Boolean) params.get("passed");
        String comment = (String) params.getOrDefault("comment", "");
        return Result.ok(workOrderService.accept(requestId, acceptorId, passed, comment));
    }
}
