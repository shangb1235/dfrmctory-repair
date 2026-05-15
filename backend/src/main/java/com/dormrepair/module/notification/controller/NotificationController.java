package com.dormrepair.module.notification.controller;

import com.dormrepair.common.Result;
import com.dormrepair.module.notification.service.NotificationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Api(tags = "通知消息")
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @ApiOperation("分页查询通知")
    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        return Result.ok(notificationService.page(page, size, userId));
    }

    @ApiOperation("未读通知数量")
    @GetMapping("/unread-count")
    public Result<?> unreadCount(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        return Result.ok(notificationService.unreadCount(userId));
    }

    @ApiOperation("标记已读")
    @PutMapping("/{id}/read")
    public Result<?> markAsRead(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        notificationService.markAsRead(id, userId);
        return Result.ok();
    }

    @ApiOperation("全部已读")
    @PutMapping("/read-all")
    public Result<?> markAllAsRead(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        notificationService.markAllAsRead(userId);
        return Result.ok();
    }
}
