-- =============================================
-- 宿舍报修管理系统 - 数据库初始化脚本
-- Database: dormitory_repair
-- =============================================

CREATE DATABASE IF NOT EXISTS dormitory_repair DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dormitory_repair;

-- =============================================
-- 1. 角色表
-- =============================================
CREATE TABLE IF NOT EXISTS sys_role (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    role_code   VARCHAR(32)  NOT NULL UNIQUE COMMENT '角色编码: student/dorm_manager/maintenance_staff/admin',
    role_name   VARCHAR(32)  NOT NULL COMMENT '角色名称',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='角色表';

-- =============================================
-- 2. 用户表
-- =============================================
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(64)  NOT NULL UNIQUE COMMENT '用户名/学工号',
    password    VARCHAR(128) NOT NULL COMMENT 'BCrypt 加密',
    real_name   VARCHAR(32)  NOT NULL COMMENT '真实姓名',
    phone       VARCHAR(16)  COMMENT '手机号',
    email       VARCHAR(64)  COMMENT '邮箱',
    avatar      VARCHAR(255) COMMENT '头像URL',
    status      TINYINT      DEFAULT 1 COMMENT '1-正常 0-禁用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_phone (phone)
) ENGINE=InnoDB COMMENT='用户表';

-- =============================================
-- 3. 用户角色关联表
-- =============================================
CREATE TABLE IF NOT EXISTS sys_user_role (
    id      BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    UNIQUE KEY uk_user_role (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (role_id) REFERENCES sys_role(id)
) ENGINE=InnoDB COMMENT='用户角色关联表';

-- =============================================
-- 4. 宿舍楼表
-- =============================================
CREATE TABLE IF NOT EXISTS dormitory_building (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(64)  NOT NULL COMMENT '楼栋名称',
    code        VARCHAR(16)  NOT NULL UNIQUE COMMENT '楼栋编号',
    location    VARCHAR(128) COMMENT '位置描述',
    floors      INT          NOT NULL DEFAULT 1 COMMENT '总楼层数',
    manager_id  BIGINT       COMMENT '宿管ID',
    status      TINYINT      DEFAULT 1 COMMENT '1-正常 0-停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (manager_id) REFERENCES sys_user(id)
) ENGINE=InnoDB COMMENT='宿舍楼表';

-- =============================================
-- 5. 房间表
-- =============================================
CREATE TABLE IF NOT EXISTS dormitory_room (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    building_id BIGINT       NOT NULL,
    room_number VARCHAR(16)  NOT NULL COMMENT '房间号',
    floor       INT          NOT NULL COMMENT '所在楼层',
    capacity    INT          DEFAULT 4 COMMENT '床位数',
    occupied    INT          DEFAULT 0 COMMENT '已入住人数',
    status      TINYINT      DEFAULT 1 COMMENT '1-可用 0-维修中不可用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_building_room (building_id, room_number),
    FOREIGN KEY (building_id) REFERENCES dormitory_building(id)
) ENGINE=InnoDB COMMENT='房间表';

-- =============================================
-- 6. 床位表
-- =============================================
CREATE TABLE IF NOT EXISTS dormitory_bed (
    id           BIGINT       PRIMARY KEY AUTO_INCREMENT,
    room_id      BIGINT       NOT NULL,
    bed_number   VARCHAR(8)   NOT NULL COMMENT '床位号(1-4)',
    student_id   BIGINT       COMMENT '入住学生ID',
    checkin_time DATETIME     COMMENT '入住时间',
    status       TINYINT      DEFAULT 1 COMMENT '1-空闲 2-已入住 3-维修中',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_room_bed (room_id, bed_number),
    FOREIGN KEY (room_id) REFERENCES dormitory_room(id),
    FOREIGN KEY (student_id) REFERENCES sys_user(id)
) ENGINE=InnoDB COMMENT='床位表';

-- =============================================
-- 7. 报修申请表
-- =============================================
CREATE TABLE IF NOT EXISTS repair_request (
    id            BIGINT       PRIMARY KEY AUTO_INCREMENT,
    request_no    VARCHAR(32)  NOT NULL UNIQUE COMMENT '报修单号',
    student_id    BIGINT       NOT NULL COMMENT '报修学生ID',
    room_id       BIGINT       NOT NULL COMMENT '房间ID',
    category      VARCHAR(32)  NOT NULL COMMENT '报修分类: 水电/木工/暖通/门窗/网络/其他',
    description   TEXT         NOT NULL COMMENT '故障描述',
    emergency     TINYINT      DEFAULT 0 COMMENT '0-普通 1-紧急',
    status        VARCHAR(16)  DEFAULT 'PENDING' COMMENT 'PENDING-待审核/APPROVED-已通过/REJECTED-已驳回/REPAIRING-维修中/WAITING_ACCEPT-待验收/COMPLETED-已完成/CANCELLED-已取消',
    reject_reason VARCHAR(255) COMMENT '驳回原因',
    rating        TINYINT      COMMENT '评分 1-5',
    feedback      VARCHAR(255) COMMENT '评价内容',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student (student_id),
    INDEX idx_room (room_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time),
    FOREIGN KEY (student_id) REFERENCES sys_user(id),
    FOREIGN KEY (room_id) REFERENCES dormitory_room(id)
) ENGINE=InnoDB COMMENT='报修申请表';

-- =============================================
-- 8. 报修图片表
-- =============================================
CREATE TABLE IF NOT EXISTS repair_request_image (
    id         BIGINT       PRIMARY KEY AUTO_INCREMENT,
    request_id BIGINT       NOT NULL,
    image_url  VARCHAR(255) NOT NULL COMMENT '图片URL',
    sort_order INT          DEFAULT 0 COMMENT '排序',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (request_id) REFERENCES repair_request(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='报修图片表';

-- =============================================
-- 9. 工单/派单表
-- =============================================
CREATE TABLE IF NOT EXISTS work_order (
    id              BIGINT       PRIMARY KEY AUTO_INCREMENT,
    request_id      BIGINT       NOT NULL COMMENT '关联报修ID',
    reviewer_id     BIGINT       COMMENT '审核人(宿管)ID',
    review_time     DATETIME     COMMENT '审核时间',
    review_comment  VARCHAR(255) COMMENT '审核意见',
    staff_id        BIGINT       COMMENT '指派的维修工ID',
    assign_time     DATETIME     COMMENT '派单时间',
    start_time      DATETIME     COMMENT '维修开始时间',
    finish_time     DATETIME     COMMENT '维修完成时间',
    repair_notes    TEXT         COMMENT '维修备注/处理说明',
    materials_used  VARCHAR(255) COMMENT '耗材记录',
    acceptor_id     BIGINT       COMMENT '验收人ID',
    accept_time     DATETIME     COMMENT '验收时间',
    accept_result   VARCHAR(16)  COMMENT '验收结果: PASS/FAIL',
    accept_comment  VARCHAR(255) COMMENT '验收意见',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_request (request_id),
    INDEX idx_staff (staff_id),
    INDEX idx_reviewer (reviewer_id),
    FOREIGN KEY (request_id) REFERENCES repair_request(id),
    FOREIGN KEY (reviewer_id) REFERENCES sys_user(id),
    FOREIGN KEY (staff_id) REFERENCES sys_user(id),
    FOREIGN KEY (acceptor_id) REFERENCES sys_user(id)
) ENGINE=InnoDB COMMENT='工单/派单表';

-- =============================================
-- 10. 通知表
-- =============================================
CREATE TABLE IF NOT EXISTS notification (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL COMMENT '接收用户ID',
    title       VARCHAR(128) NOT NULL COMMENT '通知标题',
    content     TEXT         COMMENT '通知内容',
    type        VARCHAR(32)  DEFAULT 'SYSTEM' COMMENT '通知类型: SYSTEM/REPAIR/WORK_ORDER',
    related_id  BIGINT       COMMENT '关联业务ID',
    is_read     TINYINT      DEFAULT 0 COMMENT '0-未读 1-已读',
    read_time   DATETIME     COMMENT '阅读时间',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_read (user_id, is_read),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB COMMENT='通知表';

-- =============================================
-- 11. 操作日志表
-- =============================================
CREATE TABLE IF NOT EXISTS operation_log (
    id           BIGINT       PRIMARY KEY AUTO_INCREMENT,
    user_id      BIGINT       COMMENT '操作人ID',
    module       VARCHAR(32)  NOT NULL COMMENT '操作模块',
    action       VARCHAR(32)  NOT NULL COMMENT '操作类型: CREATE/UPDATE/DELETE/LOGIN/REVIEW/ASSIGN/COMPLETE',
    target_type  VARCHAR(32)  COMMENT '目标类型',
    target_id    BIGINT       COMMENT '目标ID',
    detail       TEXT         COMMENT '操作详情 JSON',
    ip_address   VARCHAR(45)  COMMENT 'IP地址',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_module_time (module, create_time),
    INDEX idx_user (user_id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB COMMENT='操作日志表';

-- =============================================
-- 12. 结对编程活动日志表
-- =============================================
CREATE TABLE IF NOT EXISTS dev_activity_log (
    id           BIGINT       PRIMARY KEY AUTO_INCREMENT,
    driver       VARCHAR(32)  NOT NULL COMMENT '驾驶员姓名',
    navigator    VARCHAR(32)  NOT NULL COMMENT '领航员姓名',
    module       VARCHAR(32)  NOT NULL COMMENT '开发模块',
    task         VARCHAR(255) NOT NULL COMMENT '任务描述',
    start_time   DATETIME     NOT NULL COMMENT '开始时间',
    end_time     DATETIME     COMMENT '结束时间',
    duration_min INT          COMMENT '持续时间(分钟)',
    notes        TEXT         COMMENT '备注/问题/收获',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='结对编程活动日志表';

-- =============================================
-- 初始数据
-- =============================================

-- 角色数据
INSERT INTO sys_role (role_code, role_name) VALUES
('student', '学生'),
('dorm_manager', '宿管'),
('maintenance_staff', '维修工'),
('admin', '系统管理员');

-- 测试用户 (密码均为 123456 的 BCrypt 加密)
INSERT INTO sys_user (username, password, real_name, phone, email, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800000001', 'admin@school.edu.cn', 1),
('manager01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张宿管', '13800000002', 'manager01@school.edu.cn', 1),
('staff01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李维修', '13800000003', 'staff01@school.edu.cn', 1),
('staff02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王维修', '13800000004', 'staff02@school.edu.cn', 1),
('student01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵同学', '13800000005', 'student01@school.edu.cn', 1),
('student02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '钱同学', '13800000006', 'student02@school.edu.cn', 1);

-- 用户角色关联 (admin=4, manager=2, staff=3, student=1)
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 4), -- admin -> 管理员
(2, 2), -- manager01 -> 宿管
(3, 3), -- staff01 -> 维修工
(4, 3), -- staff02 -> 维修工
(5, 1), -- student01 -> 学生
(6, 1); -- student02 -> 学生

-- 宿舍楼数据
INSERT INTO dormitory_building (name, code, location, floors) VALUES
('学生公寓1号楼', 'A1', '校园东区', 6),
('学生公寓2号楼', 'A2', '校园东区', 6),
('学生公寓3号楼', 'B1', '校园西区', 7);

-- 房间数据（每栋楼部分房间示例）
INSERT INTO dormitory_room (building_id, room_number, floor, capacity) VALUES
(1, '101', 1, 4), (1, '102', 1, 4), (1, '201', 2, 4), (1, '202', 2, 4),
(2, '101', 1, 4), (2, '102', 1, 4), (2, '201', 2, 4), (2, '202', 2, 4),
(3, '101', 1, 4), (3, '102', 1, 4), (3, '201', 2, 4), (3, '202', 2, 4);

-- 床位数据（每间房4个床位）
INSERT INTO dormitory_bed (room_id, bed_number) VALUES
(1, '1'), (1, '2'), (1, '3'), (1, '4'),
(2, '1'), (2, '2'), (2, '3'), (2, '4'),
(3, '1'), (3, '2'), (3, '3'), (3, '4'),
(4, '1'), (4, '2'), (4, '3'), (4, '4');

-- 分配 student01 到 1-101-1
UPDATE dormitory_bed SET student_id = 5, checkin_time = NOW(), status = 2 WHERE id = 1;
UPDATE dormitory_room SET occupied = 1 WHERE id = 1;

-- 分配 student02 到 1-101-2
UPDATE dormitory_bed SET student_id = 6, checkin_time = NOW(), status = 2 WHERE id = 2;
UPDATE dormitory_room SET occupied = 2 WHERE id = 1;
