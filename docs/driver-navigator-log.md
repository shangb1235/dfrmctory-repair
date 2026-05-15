# Driver / Navigator 结对编程日志

## 角色定义

| 角色 | 职责 |
|------|------|
| Driver (驾驶员) | 编写代码、执行命令、操作 IDE |
| Navigator (领航员) | 审查代码思路、检查逻辑、查资料、记录日志 |

## 轮换规则

- 每 **30-45 分钟** 互换一次角色
- 每次轮换时，Navigator 记录本次活动的日志
- 格式：SQL INSERT 语句

## 日志记录模板

```sql
-- 示例
INSERT INTO dev_activity_log (driver, navigator, module, task, start_time, end_time, duration_min, notes)
VALUES ('张三', '李四', 'user-auth', '实现JWT认证过滤器', '2026-05-15 09:00', '2026-05-15 09:35', 35, '遇到jjwt版本兼容问题，升级到0.9.1解决');

INSERT INTO dev_activity_log (driver, navigator, module, task, start_time, end_time, duration_min, notes)
VALUES ('李四', '张三', 'user-auth', '编写AuthController注册登录接口', '2026-05-15 09:40', '2026-05-15 10:20', 40, 'BCrypt加密、返回JWT Token');
```

## 日志字段说明

| 字段 | 说明 |
|------|------|
| driver | 驾驶员姓名 |
| navigator | 领航员姓名 |
| module | 开发模块: user-auth / dormitory-mgmt / repair-request / work-order / notification |
| task | 本次任务描述 |
| start_time | 开始时间 |
| end_time | 结束时间 |
| duration_min | 持续时间(分钟) |
| notes | 遇到的问题、解决方案、收获 |

## 模块开发记录

### 模块1: user-auth (用户认证)

```sql
-- [在此记录]
```

### 模块2: dormitory-mgmt (宿舍管理)

```sql
-- [在此记录]
```

### 模块3: repair-request (报修工单)

```sql
-- [在此记录]
```

### 模块4: work-order (维修派单)

```sql
-- [在此记录]
```

### 模块5: notification (通知消息)

```sql
-- [在此记录]
```
