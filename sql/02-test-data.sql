-- ============================================
-- 智慧食堂 - 测试数据
-- ============================================

-- 补充菜品分类
INSERT INTO canteen_category (name, sort_order) VALUES
('小炒', 6), ('套餐', 7), ('面食', 8), ('小吃', 9), ('甜品', 10);

-- 补充原料
INSERT INTO canteen_material (name, unit) VALUES
('牛肉', '公斤'), ('鸡肉', '公斤'), ('豆腐', '公斤'), ('西红柿', '公斤'),
('黄瓜', '公斤'), ('胡萝卜', '公斤'), ('葱', '公斤'), ('姜', '公斤'),
('蒜', '公斤'), ('白糖', '公斤'), ('醋', '升'), ('料酒', '升'),
('生抽', '升'), ('老抽', '升'), ('蚝油', '升'), ('花椒', '公斤'),
('豆瓣酱', '公斤'), ('淀粉', '公斤'), ('牛奶', '升'), ('奶油', '公斤');

-- 补充库存
INSERT INTO canteen_inventory (material_id, stock, alert_threshold) VALUES
(11, 80, 8), (12, 100, 10), (13, 60, 6), (14, 70, 7), (15, 50, 5),
(16, 40, 4), (17, 15, 3), (18, 10, 2), (19, 12, 3), (20, 30, 5),
(21, 20, 3), (22, 18, 3), (23, 25, 5), (24, 15, 3), (25, 20, 4),
(26, 8, 2), (27, 10, 3), (28, 20, 5), (29, 40, 8), (30, 15, 3);

-- ===== 菜品数据 =====
INSERT INTO canteen_dish (name, category_id, price, image, flavor, ingredients, description, status, sales, avg_rating, review_count, create_by, create_time) VALUES
('宫保鸡丁', 1, 16.00, '', '辣,咸', '鸡胸肉、花生米、干辣椒、黄瓜、胡萝卜', '经典川菜，鸡肉嫩滑，花生香脆，麻辣鲜香', '1', 328, 4.3, 56, 'admin', NOW()),
('鱼香肉丝', 1, 15.00, '', '辣,甜,酸', '猪里脊、木耳、胡萝卜、青椒', '口感丰富，酸甜微辣，下饭神器', '1', 290, 4.1, 42, 'admin', NOW()),
('麻婆豆腐', 1, 10.00, '', '辣', '嫩豆腐、牛肉末、豆瓣酱、花椒', '麻辣嫩滑，入口即化', '1', 256, 4.5, 38, 'admin', NOW()),
('西红柿炒蛋', 1, 8.00, '', '清淡,甜', '西红柿、鸡蛋、葱', '家常经典，酸甜可口，营养均衡', '1', 412, 4.6, 67, 'admin', NOW()),
('糖醋里脊', 1, 18.00, '', '甜,酸', '猪里脊、糖、醋、番茄酱', '外酥里嫩，酸甜适口', '1', 198, 4.2, 30, 'admin', NOW()),
('回锅肉', 1, 17.00, '', '辣,咸', '五花肉、蒜苗、豆瓣酱', '肥而不腻，香气四溢', '1', 245, 4.4, 45, 'admin', NOW()),
('干煸四季豆', 1, 11.00, '', '辣,咸', '四季豆、猪肉末、干辣椒', '外焦里嫩，香辣可口', '1', 178, 4.0, 28, 'admin', NOW()),
('红烧排骨', 1, 22.00, '', '咸,甜', '猪排骨、酱油、冰糖、八角', '色泽红亮，肉质酥烂，酱香浓郁', '1', 310, 4.7, 52, 'admin', NOW());

INSERT INTO canteen_dish (name, category_id, price, image, flavor, ingredients, description, status, sales, avg_rating, review_count, create_by, create_time) VALUES
('凉拌黄瓜', 2, 6.00, '', '清淡,酸', '黄瓜、蒜泥、醋、香油', '清脆爽口，夏日开胃', '1', 156, 4.0, 22, 'admin', NOW()),
('皮蛋豆腐', 2, 8.00, '', '清淡,咸', '皮蛋、嫩豆腐、酱油、香油', '经典凉菜，嫩滑鲜美', '1', 134, 3.9, 18, 'admin', NOW()),
('口水鸡', 2, 15.00, '', '辣,麻', '鸡腿肉、红油、花椒、芝麻', '麻辣鲜香，回味无穷', '1', 187, 4.3, 35, 'admin', NOW());

INSERT INTO canteen_dish (name, category_id, price, image, flavor, ingredients, description, status, sales, avg_rating, review_count, create_by, create_time) VALUES
('番茄蛋花汤', 3, 5.00, '', '清淡', '番茄、鸡蛋、葱', '酸香开胃，暖胃暖心', '1', 350, 4.2, 48, 'admin', NOW()),
('酸辣汤', 3, 6.00, '', '辣,酸', '豆腐、木耳、鸡蛋、醋、胡椒', '酸辣适口，暖身开胃', '1', 280, 4.1, 40, 'admin', NOW()),
('排骨玉米汤', 3, 12.00, '', '清淡,甜', '排骨、玉米、胡萝卜', '清甜鲜美，营养滋补', '1', 220, 4.5, 55, 'admin', NOW());

INSERT INTO canteen_dish (name, category_id, price, image, flavor, ingredients, description, status, sales, avg_rating, review_count, create_by, create_time) VALUES
('蛋炒饭', 4, 8.00, '', '清淡,咸', '米饭、鸡蛋、火腿、葱', '粒粒分明，金黄诱人', '1', 520, 4.4, 85, 'admin', NOW()),
('红烧牛肉面', 8, 16.00, '', '辣,咸', '面条、牛肉、青菜、辣椒', '汤浓面劲道，牛肉鲜嫩', '1', 345, 4.6, 60, 'admin', NOW()),
('炸酱面', 8, 12.00, '', '咸', '面条、猪肉末、黄瓜、豆芽', '酱香浓郁，经典面食', '1', 290, 4.2, 38, 'admin', NOW()),
('酸辣粉', 8, 10.00, '', '辣,酸', '红薯粉、花生、榨菜、辣椒油', '爽滑劲道，酸辣开胃', '1', 310, 4.3, 48, 'admin', NOW());

INSERT INTO canteen_dish (name, category_id, price, image, flavor, ingredients, description, status, sales, avg_rating, review_count, create_by, create_time) VALUES
('红烧肉套餐', 7, 18.00, '', '咸,甜', '五花肉、米饭、青菜、卤蛋', '一荤一素一蛋，丰盛实惠', '1', 280, 4.5, 52, 'admin', NOW()),
('鸡腿饭套餐', 7, 15.00, '', '咸', '鸡腿、米饭、西兰花、土豆丝', '超大鸡腿，肉嫩多汁', '1', 365, 4.4, 70, 'admin', NOW());

INSERT INTO canteen_dish (name, category_id, price, image, flavor, ingredients, description, status, sales, avg_rating, review_count, create_by, create_time) VALUES
('炸鸡块', 9, 10.00, '', '咸', '鸡胸肉、面包糠、鸡蛋', '外酥里嫩，金黄香脆', '1', 450, 4.3, 85, 'admin', NOW()),
('春卷', 9, 8.00, '', '咸', '春卷皮、猪肉、白菜、粉丝', '皮薄馅多，酥脆可口', '1', 230, 4.1, 35, 'admin', NOW()),
('煎饺', 9, 12.00, '', '咸', '面粉、猪肉、韭菜', '底部金黄，馅料鲜美', '1', 195, 4.2, 30, 'admin', NOW());

INSERT INTO canteen_dish (name, category_id, price, image, flavor, ingredients, description, status, sales, avg_rating, review_count, create_by, create_time) VALUES
('绿豆汤', 5, 4.00, '', '甜', '绿豆、冰糖', '清凉解暑，甘甜可口', '1', 380, 4.4, 55, 'admin', NOW()),
('双皮奶', 10, 8.00, '', '甜', '牛奶、蛋清、白糖', '奶香浓郁，细腻嫩滑', '1', 165, 4.6, 42, 'admin', NOW()),
('红豆沙', 10, 6.00, '', '甜', '红豆、冰糖、陈皮', '绵密香甜，暖胃暖身', '1', 140, 4.3, 28, 'admin', NOW()),
('银耳莲子羹', 10, 7.00, '', '甜,清淡', '银耳、莲子、红枣、冰糖', '温润滋补，美容养颜', '1', 178, 4.7, 48, 'admin', NOW());

INSERT INTO canteen_dish (name, category_id, price, image, flavor, ingredients, description, status, sales, avg_rating, review_count, create_by, create_time) VALUES
('小炒肉', 6, 16.00, '', '辣,咸', '五花肉、青椒、蒜苗、豆豉', '锅气十足，香辣下饭', '1', 210, 4.2, 35, 'admin', NOW()),
('蒜蓉西兰花', 6, 8.00, '', '清淡,咸', '西兰花、蒜末', '翠绿爽脆，蒜香扑鼻', '1', 155, 4.0, 20, 'admin', NOW()),
('地三鲜', 6, 11.00, '', '咸', '土豆、茄子、青椒', '经典东北菜，鲜香软糯', '1', 188, 4.1, 32, 'admin', NOW());

-- ===== 菜品原料关联 =====
-- 宫保鸡丁(1)
INSERT INTO canteen_dish_material (dish_id, material_id, quantity) VALUES
(1, 12, 0.15), (1, 16, 0.02), (1, 15, 0.05), (1, 6, 0.003), (1, 10, 0.005);
-- 鱼香肉丝(2)
INSERT INTO canteen_dish_material (dish_id, material_id, quantity) VALUES
(2, 3, 0.12), (2, 16, 0.03), (2, 10, 0.005), (2, 6, 0.002), (2, 21, 0.005);
-- 麻婆豆腐(3)
INSERT INTO canteen_dish_material (dish_id, material_id, quantity) VALUES
(3, 13, 0.3), (3, 11, 0.05), (3, 27, 0.005), (3, 26, 0.002), (3, 23, 0.005);
-- 西红柿炒蛋(4)
INSERT INTO canteen_dish_material (dish_id, material_id, quantity) VALUES
(4, 14, 0.2), (4, 4, 0.1), (4, 17, 0.01), (4, 6, 0.002);
-- 糖醋里脊(5)
INSERT INTO canteen_dish_material (dish_id, material_id, quantity) VALUES
(5, 3, 0.15), (5, 20, 0.02), (5, 21, 0.01), (5, 28, 0.02);
-- 红烧牛肉面(16)
INSERT INTO canteen_dish_material (dish_id, material_id, quantity) VALUES
(16, 11, 0.12), (16, 1, 0.05), (16, 8, 0.05), (16, 10, 0.003), (16, 24, 0.005);

-- ===== 供应商数据 =====
INSERT INTO canteen_supplier (name, contact, phone, address) VALUES
('绿色田园农产品', '赵大伟', '13900001111', '农贸市场A区18号'),
('鲜美食品配送', '钱小明', '13900002222', '食品工业园B栋'),
('大地粮油批发', '孙建国', '13900003333', '粮油批发市场12号'),
('海天调味品', '李海燕', '13900004444', '调味品商贸城3楼');

-- ===== 订单数据（不同状态） =====
INSERT INTO canteen_order (order_no, user_id, user_phone, total_price, status, window_id, pickup_code, pay_time, prepare_time, create_by, create_time) VALUES
('C1718531200001', 100, '13800000001', 42.00, 'completed', 1, '582941', '2026-05-25 11:25:00', '2026-05-25 11:35:00', 'customer1', '2026-05-25 11:20:00'),
('C1718531200002', 100, '13800000001', 26.00, 'completed', 2, '173059', '2026-05-24 17:40:00', '2026-05-24 17:48:00', 'customer1', '2026-05-24 17:35:00'),
('C1718531200003', 100, '13800000001', 35.00, 'completed', 3, '409826', '2026-05-23 12:10:00', '2026-05-23 12:20:00', 'customer1', '2026-05-23 12:05:00'),
('C1718531200004', 100, '13800000001', 18.00, 'prepared', 1, '735610', '2026-05-26 08:30:00', '2026-05-26 08:35:00', 'customer1', '2026-05-26 08:25:00'),
('C1718531200005', 100, '13800000001', 52.00, 'accepted', NULL, '', '2026-05-26 09:00:00', NULL, 'customer1', '2026-05-26 08:55:00'),
('C1718531200006', 100, '13800000001', 15.00, 'pending_payment', NULL, '', NULL, NULL, 'customer1', '2026-05-26 10:30:00');

-- ===== 订单明细 =====
INSERT INTO canteen_order_item (order_id, dish_id, dish_name, dish_price, quantity, reviewed) VALUES
(1, 1, '宫保鸡丁', 16.00, 1, '1'),
(1, 4, '西红柿炒蛋', 8.00, 1, '1'),
(1, 19, '红烧肉套餐', 18.00, 1, '1'),
(2, 3, '麻婆豆腐', 10.00, 1, '1'),
(2, 16, '红烧牛肉面', 16.00, 1, '1'),
(3, 5, '糖醋里脊', 18.00, 1, '0'),
(3, 2, '鱼香肉丝', 15.00, 1, '0'),
(3, 12, '番茄蛋花汤', 5.00, 1, '0'),
(4, 6, '回锅肉', 17.00, 1, '0'),
(4, 15, '蛋炒饭', 8.00, 1, '0'),
(5, 8, '红烧排骨', 22.00, 1, '0'),
(5, 16, '红烧牛肉面', 16.00, 1, '0'),
(5, 24, '双皮奶', 8.00, 1, '0'),
(6, 1, '宫保鸡丁', 16.00, 1, '0');

-- ===== 评价数据 =====
INSERT INTO canteen_review (order_id, order_item_id, dish_id, user_id, rating, content, create_time) VALUES
(1, 1, 1, 100, 5, '宫保鸡丁非常好吃，鸡肉嫩滑，花生脆香！', '2026-05-25 12:00:00'),
(1, 2, 4, 100, 4, '西红柿炒蛋味道不错，分量也挺足', '2026-05-25 12:01:00'),
(1, 3, 19, 100, 5, '红烧肉入口即化，套餐搭配很合理', '2026-05-25 12:02:00'),
(2, 4, 3, 100, 4, '麻婆豆腐够麻辣，下饭！', '2026-05-24 18:10:00'),
(2, 5, 16, 100, 5, '牛肉面汤底浓郁，面条劲道', '2026-05-24 18:11:00');

-- 更新菜品评分
UPDATE canteen_dish SET avg_rating = 4.3, review_count = 1 WHERE id = 1;
UPDATE canteen_dish SET avg_rating = 4.0, review_count = 1 WHERE id = 4;
UPDATE canteen_dish SET avg_rating = 5.0, review_count = 1 WHERE id = 19;
UPDATE canteen_dish SET avg_rating = 4.0, review_count = 1 WHERE id = 3;
UPDATE canteen_dish SET avg_rating = 5.0, review_count = 1 WHERE id = 16;

-- ===== 采购单数据 =====
INSERT INTO canteen_purchase (purchase_no, supplier_id, purchase_date, status, audit_by, audit_time, create_by, create_time) VALUES
('P1718531200001', 1, '2026-05-24', 'stocked', 'manager1', '2026-05-24 09:00:00', 'manager1', '2026-05-24 08:00:00'),
('P1718531200002', 2, '2026-05-25', 'approved', 'manager1', '2026-05-25 10:00:00', 'manager1', '2026-05-25 08:30:00'),
('P1718531200003', 3, '2026-05-26', 'pending', NULL, NULL, 'manager1', '2026-05-26 07:45:00');

INSERT INTO canteen_purchase_detail (purchase_id, material_id, quantity) VALUES
(1, 1, 100), (1, 3, 50), (1, 8, 30),
(2, 4, 40), (2, 12, 60), (2, 14, 35),
(3, 11, 30), (3, 20, 15), (3, 23, 20);
