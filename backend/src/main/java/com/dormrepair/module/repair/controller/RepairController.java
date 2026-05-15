package com.dormrepair.module.repair.controller;

import com.dormrepair.common.Result;
import com.dormrepair.module.repair.entity.RepairRequest;
import com.dormrepair.module.repair.service.RepairService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Api(tags = "报修工单")
@RestController
@RequestMapping("/api/repair")
public class RepairController {

    private final RepairService repairService;

    public RepairController(RepairService repairService) {
        this.repairService = repairService;
    }

    @ApiOperation("分页查询报修单")
    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) Long studentId,
                          @RequestParam(required = false) String status) {
        return Result.ok(repairService.page(page, size, studentId, status));
    }

    @ApiOperation("报修详情")
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        RepairRequest request = repairService.getById(id);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("request", request);
        result.put("images", repairService.getImages(id));
        return Result.ok(result);
    }

    @ApiOperation("提交报修")
    @PostMapping
    public Result<?> submit(@RequestBody Map<String, Object> params, HttpServletRequest httpRequest) {
        RepairRequest request = new RepairRequest();
        request.setStudentId((Long) httpRequest.getAttribute("userId"));
        request.setRoomId(Long.valueOf(params.get("roomId").toString()));
        request.setCategory((String) params.get("category"));
        request.setDescription((String) params.get("description"));
        request.setEmergency((Integer) params.getOrDefault("emergency", 0));

        @SuppressWarnings("unchecked")
        List<String> images = (List<String>) params.get("images");
        return Result.ok(repairService.submit(request, images));
    }

    @ApiOperation("取消报修")
    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        return Result.ok(repairService.cancel(id, userId));
    }

    @ApiOperation("评价报修")
    @PutMapping("/{id}/rate")
    public Result<?> rate(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer rating = (Integer) params.get("rating");
        String feedback = (String) params.get("feedback");
        return Result.ok(repairService.rate(id, rating, feedback));
    }
}
