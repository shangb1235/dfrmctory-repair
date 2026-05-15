# 宿舍报修管理系统

前后端分离的宿舍报修管理系统，支持学生在线报修、宿管审核派单、维修工接单完工、管理员统筹管理。

## 技术栈

- **后端**: Spring Boot 2.7.x + MyBatis-Plus + MySQL 8.0 + JWT + Knife4j
- **前端**: Vue 3 + Vite + Element Plus + Pinia + Vue Router 4 + Axios

## 快速启动

### 后端
```bash
cd backend
mvn spring-boot:run
# API 文档: http://localhost:8080/doc.html
```

### 前端
```bash
cd frontend
npm install
npm run dev
# 访问: http://localhost:5173
```

### 数据库
```bash
mysql -u root -p < docs/init.sql
```

## 项目结构

```
├── backend/      # Spring Boot 后端
├── frontend/     # Vue 3 前端
└── docs/         # 文档与脚本
```

## 模块

1. 用户认证 - 注册/登录/JWT/RBAC
2. 宿舍管理 - 楼栋/房间/床位
3. 报修工单 - 提交/跟踪/评价
4. 维修派单 - 审核/派单/维修/验收
5. 通知消息 - 自动通知/消息中心
