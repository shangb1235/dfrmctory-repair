# Git Feature Branch 工作流规范

## 分支命名

```
main                    # 生产分支
├── develop             # 开发主分支
│   ├── feature/user-auth          # 模块1: 用户认证
│   ├── feature/dormitory-mgmt     # 模块2: 宿舍管理
│   ├── feature/repair-request     # 模块3: 报修工单
│   ├── feature/work-order         # 模块4: 维修派单
│   └── feature/notification       # 模块5: 通知消息
└── release/v1.0.0     # 发布分支
```

## Commit Message 规范

```
<type>(<scope>): <subject>

type: feat / fix / docs / refactor / test / chore
scope: user-auth / dormitory-mgmt / repair-request / work-order / notification

示例:
feat(user-auth): 实现JWT登录认证
fix(repair-request): 修复报修单状态流转异常
docs: 更新数据库设计文档
```

## PR 流程

1. 从 `develop` 创建 `feature/xxx` 分支
2. 在 feature 分支上开发、提交
3. Push 到远程，发起 PR 到 `develop`
4. 至少 1 位队友 Code Review 并 Approve
5. 合入 `develop`，删除 feature 分支

## 禁止事项

- 禁止直接 push 到 `main` 或 `develop`
- 禁止未经 PR 直接合入
- 禁止跳过 Review 自行 Approve
