# 宿舍报修系统 - 数据库设计文档

## ER 关系图

```
sys_user ──< sys_user_role >── sys_role
sys_user ──< repair_request
sys_user ──< work_order (as reviewer/staff/acceptor)
sys_user ──< notification
dormitory_building ──< dormitory_room ──< dormitory_bed
dormitory_room ──< repair_request
repair_request ──< repair_request_image
repair_request ──< work_order
repair_request ──< notification
```

## 表清单 (12张)

| # | 表名 | 说明 |
|---|------|------|
| 1 | sys_role | 角色表 |
| 2 | sys_user | 用户表 |
| 3 | sys_user_role | 用户角色关联表 |
| 4 | dormitory_building | 宿舍楼表 |
| 5 | dormitory_room | 房间表 |
| 6 | dormitory_bed | 床位表 |
| 7 | repair_request | 报修申请表 |
| 8 | repair_request_image | 报修图片表 |
| 9 | work_order | 工单/派单表 |
| 10 | notification | 通知表 |
| 11 | operation_log | 操作日志表 |
| 12 | dev_activity_log | 结对编程活动日志表 |

## 核心状态机

### 报修状态流转
```
PENDING (待审核)
  ├→ APPROVED (已通过)
  │    └→ REPAIRING (维修中)
  │         └→ WAITING_ACCEPT (待验收)
  │              ├→ COMPLETED (已完成)
  │              └→ REPAIRING (退回维修)
  ├→ REJECTED (已驳回)
  └→ CANCELLED (已取消)
```

### 床位状态
```
1 - 空闲 → 2 - 已入住 → 1 - 空闲 (退宿)
                      → 3 - 维修中 → 1 - 空闲 (修复)
```

## 索引策略

| 表 | 索引 | 类型 | 用途 |
|----|------|------|------|
| sys_user | idx_username | 普通索引 | 登录查询 |
| sys_user | idx_phone | 普通索引 | 手机号查询 |
| repair_request | idx_student | 普通索引 | 按学生查询报修 |
| repair_request | idx_room | 普通索引 | 按房间查询报修 |
| repair_request | idx_status | 普通索引 | 按状态筛选 |
| repair_request | idx_create_time | 普通索引 | 按时间排序 |
| work_order | uk_request | 唯一索引 | 一个报修一个工单 |
| work_order | idx_staff | 普通索引 | 按维修工筛选 |
| work_order | idx_reviewer | 普通索引 | 按审核人筛选 |
| notification | idx_user_read | 联合索引 | 查未读消息 |
| operation_log | idx_module_time | 联合索引 | 模块+时间查询 |
