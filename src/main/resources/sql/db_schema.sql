CREATE DATABASE IF NOT EXISTS db_schema
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_schema;

-- 1. 用户表（支持 Day 3 鉴权、Day 4 学业画像、Day 24 管理员角色）
CREATE TABLE IF NOT EXISTS sys_user (
                                        id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
                                        username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录用户名',
                                        password    VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
                                        nickname    VARCHAR(50)  DEFAULT '' COMMENT '昵称',
                                        role        VARCHAR(20)  NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT/ADMIN',
                                        major       VARCHAR(100) DEFAULT '' COMMENT '专业',
                                        grade       VARCHAR(30)  DEFAULT '' COMMENT '年级（如大三/研一）',
                                        goal_tags   JSON         DEFAULT NULL COMMENT '目标标签JSON数组，如["考研","六级"]',
                                        free_slots  JSON         DEFAULT NULL COMMENT '每日空闲时段JSON，如[{"start":"09:00","end":"11:30"}]',
                                        created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户与学业画像表';

-- 2. 长期学习目标表
CREATE TABLE IF NOT EXISTS study_goal (
                                          id           BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '目标ID',
                                          user_id      BIGINT       NOT NULL COMMENT '所属用户ID',
                                          title        VARCHAR(100) NOT NULL COMMENT '目标名称（如考研数学一轮）',
                                          description  VARCHAR(500) DEFAULT '' COMMENT '目标说明',
                                          category     VARCHAR(50)  NOT NULL DEFAULT '未分类' COMMENT '科目/分类标签',
                                          target_hours INT          DEFAULT 0 COMMENT '目标总投入小时数',
                                          start_date   DATE         DEFAULT NULL COMMENT '开始日期',
                                          end_date     DATE         DEFAULT NULL COMMENT '截止日期',
                                          status       VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/COMPLETED/ARCHIVED',
                                          created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                          updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                          INDEX idx_goal_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='长期学习目标表';

-- 3. 学习任务表（支持 Day 5 CRUD、Day 6 智能排期与逾期顺延）
CREATE TABLE IF NOT EXISTS study_task (
                                          id                BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
                                          user_id           BIGINT       NOT NULL COMMENT '所属用户ID',
                                          goal_id           BIGINT       DEFAULT NULL COMMENT '关联长期目标ID（可为空）',
                                          title             VARCHAR(150) NOT NULL COMMENT '任务标题',
                                          description       VARCHAR(500) DEFAULT '' COMMENT '任务描述',
                                          category          VARCHAR(50)  NOT NULL DEFAULT '未分类' COMMENT '科目/标签',
                                          quadrant          TINYINT      NOT NULL DEFAULT 2 COMMENT '四象限：1重要紧急 2重要不紧急 3紧急不重要 4不重要不紧急',
                                          difficulty        TINYINT      NOT NULL DEFAULT 3 COMMENT '难度系数 1-5',
                                          estimated_minutes INT          NOT NULL DEFAULT 30 COMMENT '预估耗时（分钟）',
                                          actual_minutes    INT          NOT NULL DEFAULT 0 COMMENT '实际累计耗时（分钟）',
                                          plan_date         DATE         DEFAULT NULL COMMENT '计划执行日期',
                                          deadline          DATETIME     DEFAULT NULL COMMENT '截止时间DDL',
                                          status            VARCHAR(20)  NOT NULL DEFAULT 'TODO' COMMENT '状态：TODO/IN_PROGRESS/DONE/OVERDUE',
                                          overdue_count     INT          NOT NULL DEFAULT 0 COMMENT '逾期顺延次数',
                                          created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                          updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                          INDEX idx_task_user_date (user_id, plan_date),
                                          INDEX idx_task_user_status (user_id, status),
                                          INDEX idx_task_goal (goal_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习任务表';

-- 4. 专注流水表（支持 Day 8-10 计时状态机、防作弊与乐观锁结算）
CREATE TABLE IF NOT EXISTS focus_session (
                                             id               BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '专注会话ID',
                                             user_id          BIGINT       NOT NULL COMMENT '用户ID',
                                             task_id          BIGINT       DEFAULT NULL COMMENT '绑定任务ID（自由专注可为空）',
                                             category         VARCHAR(50)  NOT NULL DEFAULT '未分类' COMMENT '科目/标签（冗余存一份方便统计）',
                                             mode             VARCHAR(20)  NOT NULL DEFAULT 'POMODORO' COMMENT '模式：POMODORO/COUNTUP/COUNTDOWN',
                                             target_minutes   INT          NOT NULL DEFAULT 25 COMMENT '目标专注分钟数',
                                             strict_mode      TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否严格模式：0否 1是',
                                             status           VARCHAR(20)  NOT NULL DEFAULT 'RUNNING' COMMENT '状态：RUNNING/PAUSED/COMPLETED/INTERRUPTED',
                                             start_time       DATETIME     NOT NULL COMMENT '服务端基准开始时间',
                                             end_time         DATETIME     DEFAULT NULL COMMENT '服务端结束时间',
                                             last_pause_time  DATETIME     DEFAULT NULL COMMENT '最近一次暂停时间（用于恢复时计算暂停时长）',
                                             pause_seconds    INT          NOT NULL DEFAULT 0 COMMENT '累计暂停秒数',
                                             valid_seconds    INT          NOT NULL DEFAULT 0 COMMENT '真实有效专注秒数',
                                             interrupt_reason VARCHAR(200) DEFAULT '' COMMENT '中断原因',
                                             switch_count     INT          NOT NULL DEFAULT 0 COMMENT '切屏次数',
                                             away_seconds     INT          NOT NULL DEFAULT 0 COMMENT '离开页面总秒数',
                                             created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                             updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                             INDEX idx_focus_user_status (user_id, status),
                                             INDEX idx_focus_user_time (user_id, start_time),
                                             INDEX idx_focus_task (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专注会话流水表';

-- 5. 日统计预聚合表（支持 Day 12 实时增量更新、Day 15 毫秒级图表查询）
CREATE TABLE IF NOT EXISTS daily_study_stats (
                                                 id                  BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
                                                 user_id             BIGINT      NOT NULL COMMENT '用户ID',
                                                 stat_date           DATE        NOT NULL COMMENT '统计自然日',
                                                 category            VARCHAR(50) NOT NULL DEFAULT '未分类' COMMENT '科目/标签',
                                                 total_focus_seconds INT         NOT NULL DEFAULT 0 COMMENT '当日有效专注总秒数',
                                                 session_count       INT         NOT NULL DEFAULT 0 COMMENT '专注总次数',
                                                 completed_count     INT         NOT NULL DEFAULT 0 COMMENT '正常完成次数',
                                                 interrupted_count   INT         NOT NULL DEFAULT 0 COMMENT '异常中断次数',
                                                 switch_count        INT         NOT NULL DEFAULT 0 COMMENT '切屏总次数',
                                                 away_seconds        INT         NOT NULL DEFAULT 0 COMMENT '离开总秒数',
                                                 created_at          DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                 updated_at          DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                                 UNIQUE KEY uk_user_date_category (user_id, stat_date, category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日学习统计预聚合表';