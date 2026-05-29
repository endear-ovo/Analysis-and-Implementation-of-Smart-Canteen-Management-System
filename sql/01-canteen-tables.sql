-- ============================================
-- 智慧食堂管理系统 - 业务表建表脚本
-- 数据库：MySQL 8.0+
-- 兼容 RuoYi 脚手架（sys_ 前缀系统表）
-- ============================================

-- 1. 经营配置表
DROP TABLE IF EXISTS canteen_config;
CREATE TABLE canteen_config (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    config_key  VARCHAR(64)  NOT NULL COMMENT '配置键',
    config_value VARCHAR(255) NOT NULL COMMENT '配置值',
    remark      VARCHAR(255) DEFAULT '' COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='经营配置表';

-- 2. 菜品分类表
DROP TABLE IF EXISTS canteen_category;
CREATE TABLE canteen_category (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(64)  NOT NULL COMMENT '分类名称',
    sort_order  INT(11)      DEFAULT 0 COMMENT '排序',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- 3. 菜品信息表
DROP TABLE IF EXISTS canteen_dish;
CREATE TABLE canteen_dish (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(128) NOT NULL COMMENT '菜品名称',
    category_id BIGINT(20)   NOT NULL COMMENT '分类ID',
    price       DECIMAL(10,2) NOT NULL COMMENT '价格',
    image       VARCHAR(255) DEFAULT '' COMMENT '图片路径',
    flavor      VARCHAR(32)  DEFAULT '' COMMENT '口味标签(辣/清淡/甜/酸/咸等,逗号分隔)',
    ingredients VARCHAR(512) DEFAULT '' COMMENT '主要材料描述',
    description TEXT         COMMENT '详细描述',
    status      CHAR(1)      DEFAULT '1' COMMENT '状态(0下架 1上架)',
    sales       INT(11)      DEFAULT 0 COMMENT '累计销量',
    avg_rating  DECIMAL(2,1) DEFAULT 0.0 COMMENT '平均评分',
    review_count INT(11)     DEFAULT 0 COMMENT '评价数量',
    create_by   VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(64)  DEFAULT '' COMMENT '更新者',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_category_id (category_id),
    KEY idx_status (status),
    KEY idx_sales (sales)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品信息表';

-- 4. 原料表
DROP TABLE IF EXISTS canteen_material;
CREATE TABLE canteen_material (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(128) NOT NULL COMMENT '原料名称',
    unit        VARCHAR(16)  NOT NULL COMMENT '单位(公斤/克/份/升/个等)',
    create_by   VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(64)  DEFAULT '' COMMENT '更新者',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='原料表';

-- 5. 菜品原料关联表
DROP TABLE IF EXISTS canteen_dish_material;
CREATE TABLE canteen_dish_material (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    dish_id     BIGINT(20)   NOT NULL COMMENT '菜品ID',
    material_id BIGINT(20)   NOT NULL COMMENT '原料ID',
    quantity    DECIMAL(10,4) NOT NULL COMMENT '用量',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dish_material (dish_id, material_id),
    KEY idx_material_id (material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品原料关联表';

-- 6. 供应商表
DROP TABLE IF EXISTS canteen_supplier;
CREATE TABLE canteen_supplier (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(128) NOT NULL COMMENT '供应商名称',
    contact     VARCHAR(64)  DEFAULT '' COMMENT '联系人',
    phone       VARCHAR(20)  DEFAULT '' COMMENT '联系方式',
    address     VARCHAR(255) DEFAULT '' COMMENT '地址',
    create_by   VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(64)  DEFAULT '' COMMENT '更新者',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 7. 采购单表
DROP TABLE IF EXISTS canteen_purchase;
CREATE TABLE canteen_purchase (
    id              BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    purchase_no     VARCHAR(32)  NOT NULL COMMENT '采购单号',
    supplier_id     BIGINT(20)   NOT NULL COMMENT '供应商ID',
    purchase_date   DATE         NOT NULL COMMENT '采购日期',
    status          VARCHAR(16)  NOT NULL DEFAULT 'pending' COMMENT '审核状态(pending待审核/approved通过/rejected拒绝/stocked已入库)',
    audit_by        VARCHAR(64)  DEFAULT '' COMMENT '审核人',
    audit_time      DATETIME     DEFAULT NULL COMMENT '审核时间',
    audit_remark    VARCHAR(255) DEFAULT '' COMMENT '审核备注',
    create_by       VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       VARCHAR(64)  DEFAULT '' COMMENT '更新者',
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_purchase_no (purchase_no),
    KEY idx_supplier_id (supplier_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单表';

-- 8. 采购明细表
DROP TABLE IF EXISTS canteen_purchase_detail;
CREATE TABLE canteen_purchase_detail (
    id           BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    purchase_id  BIGINT(20)   NOT NULL COMMENT '采购单ID',
    material_id  BIGINT(20)   NOT NULL COMMENT '原料ID',
    quantity     DECIMAL(10,4) NOT NULL COMMENT '采购数量',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_purchase_id (purchase_id),
    KEY idx_material_id (material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购明细表';

-- 9. 库存表
DROP TABLE IF EXISTS canteen_inventory;
CREATE TABLE canteen_inventory (
    id           BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    material_id  BIGINT(20)   NOT NULL COMMENT '原料ID',
    stock        DECIMAL(10,4) NOT NULL DEFAULT 0 COMMENT '当前库存',
    alert_threshold DECIMAL(10,4) DEFAULT 100 COMMENT '预警阈值',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_material_id (material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 10. 取餐窗口表
DROP TABLE IF EXISTS canteen_window;
CREATE TABLE canteen_window (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    window_no   VARCHAR(16)  NOT NULL COMMENT '窗口编号',
    max_load    INT(11)      NOT NULL DEFAULT 10 COMMENT '最大负载容量',
    current_load INT(11)     NOT NULL DEFAULT 0 COMMENT '当前负载',
    status      CHAR(1)      DEFAULT '1' COMMENT '启用状态(0停用 1启用)',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_window_no (window_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='取餐窗口表';

-- 11. 订单表
DROP TABLE IF EXISTS canteen_order;
CREATE TABLE canteen_order (
    id              BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no        VARCHAR(32)  NOT NULL COMMENT '订单号',
    user_id         BIGINT(20)   NOT NULL COMMENT '顾客用户ID',
    user_phone      VARCHAR(20)  DEFAULT '' COMMENT '顾客手机号(下单时快照)',
    total_price     DECIMAL(10,2) NOT NULL COMMENT '订单总价',
    status          VARCHAR(16)  NOT NULL DEFAULT 'pending_payment' COMMENT '订单状态(pending_payment待支付/accepted已接单/prepared已出餐/completed已完成/cancelled已取消)',
    window_id       BIGINT(20)   DEFAULT NULL COMMENT '取餐窗口ID(出餐后分配)',
    pickup_code     VARCHAR(8)   DEFAULT '' COMMENT '取餐码',
    cancel_time     DATETIME     DEFAULT NULL COMMENT '取消时间',
    pay_time        DATETIME     DEFAULT NULL COMMENT '支付时间',
    prepare_time    DATETIME     DEFAULT NULL COMMENT '出餐时间',
    complete_time   DATETIME     DEFAULT NULL COMMENT '完成时间',
    create_by       VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    update_by       VARCHAR(64)  DEFAULT '' COMMENT '更新者',
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_window_id (window_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 12. 订单明细表
DROP TABLE IF EXISTS canteen_order_item;
CREATE TABLE canteen_order_item (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id    BIGINT(20)   NOT NULL COMMENT '订单ID',
    dish_id     BIGINT(20)   NOT NULL COMMENT '菜品ID',
    dish_name   VARCHAR(128) NOT NULL COMMENT '菜品名称(快照)',
    dish_price  DECIMAL(10,2) NOT NULL COMMENT '菜品单价(快照)',
    quantity    INT(11)      NOT NULL DEFAULT 1 COMMENT '数量',
    reviewed    CHAR(1)      DEFAULT '0' COMMENT '是否已评价(0未评 1已评)',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_order_id (order_id),
    KEY idx_dish_id (dish_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 13. 菜品评价表
DROP TABLE IF EXISTS canteen_review;
CREATE TABLE canteen_review (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id    BIGINT(20)   NOT NULL COMMENT '订单ID',
    order_item_id BIGINT(20) NOT NULL COMMENT '订单明细ID',
    dish_id     BIGINT(20)   NOT NULL COMMENT '菜品ID',
    user_id     BIGINT(20)   NOT NULL COMMENT '评价用户ID',
    rating      TINYINT(1)   NOT NULL COMMENT '评分(1-5)',
    content     VARCHAR(512) DEFAULT '' COMMENT '评价内容',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    PRIMARY KEY (id),
    KEY idx_dish_id (dish_id),
    KEY idx_user_id (user_id),
    KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品评价表';

-- 14. 收藏表
DROP TABLE IF EXISTS canteen_favorite;
CREATE TABLE canteen_favorite (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT(20)   NOT NULL COMMENT '用户ID',
    dish_id     BIGINT(20)   NOT NULL COMMENT '菜品ID',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_dish (user_id, dish_id),
    KEY idx_dish_id (dish_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 15. 用户口味标签表
DROP TABLE IF EXISTS canteen_user_taste;
CREATE TABLE canteen_user_taste (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT(20)   NOT NULL COMMENT '用户ID',
    taste_tag   VARCHAR(32)  NOT NULL COMMENT '口味标签(辣/清淡/甜/酸/咸)',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_taste (user_id, taste_tag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户口味标签表';

-- 16. 经营操作日志表
DROP TABLE IF EXISTS canteen_operation_log;
CREATE TABLE canteen_operation_log (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT(20)   NOT NULL COMMENT '操作用户ID',
    user_name   VARCHAR(64)  DEFAULT '' COMMENT '操作用户名',
    module      VARCHAR(32)  NOT NULL COMMENT '操作模块',
    operation   VARCHAR(32)  NOT NULL COMMENT '操作类型(新增/修改/删除/出餐/入库/审核等)',
    content     VARCHAR(512) DEFAULT '' COMMENT '操作内容',
    ip          VARCHAR(64)  DEFAULT '' COMMENT '操作IP',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_module (module),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='经营操作日志表';

-- ============================================
-- 初始化数据
-- ============================================

-- 经营状态默认值
INSERT INTO canteen_config (config_key, config_value, remark) VALUES
('business_status', 'open', '经营状态(open开业/closed闭店)');

-- 默认菜品分类
INSERT INTO canteen_category (name, sort_order) VALUES
('热菜', 1),
('凉菜', 2),
('汤类', 3),
('主食', 4),
('饮品', 5);

-- 默认取餐窗口
INSERT INTO canteen_window (window_no, max_load, current_load, status) VALUES
('A01', 10, 0, '1'),
('A02', 10, 0, '1'),
('A03', 10, 0, '1'),
('B01', 10, 0, '1'),
('B02', 10, 0, '1');

-- 默认原料（示例）
INSERT INTO canteen_material (name, unit) VALUES
('大米', '公斤'),
('面粉', '公斤'),
('猪肉', '公斤'),
('鸡蛋', '公斤'),
('食用油', '升'),
('盐', '公斤'),
('酱油', '升'),
('青菜', '公斤'),
('土豆', '公斤'),
('辣椒', '公斤');

-- 默认原料库存
INSERT INTO canteen_inventory (material_id, stock, alert_threshold) VALUES
(1, 500, 50),
(2, 300, 30),
(3, 200, 20),
(4, 150, 15),
(5, 100, 10),
(6, 80, 8),
(7, 60, 6),
(8, 120, 12),
(9, 200, 20),
(10, 100, 10);
