-- ============================================================
-- 商品初始数据（仅商品，不插入测试用户/会话/消息/订单）
-- ============================================================

INSERT INTO cs_product (id, name, category, price, description, stock) VALUES
(1, '纯棉圆领基础T恤', 'T恤', 89.00, '100%纯棉，透气吸汗，黑白灰三色可选，四季百搭基础款', 200)
ON DUPLICATE KEY UPDATE name=VALUES(name), stock=VALUES(stock);

INSERT INTO cs_product (id, name, category, price, description, stock) VALUES
(2, '冰丝凉感POLO衫', 'T恤', 159.00, '冰丝面料凉感速干，商务休闲两不误，夏季必备单品', 150)
ON DUPLICATE KEY UPDATE name=VALUES(name), stock=VALUES(stock);

INSERT INTO cs_product (id, name, category, price, description, stock) VALUES
(3, '潮流印花oversize T恤', 'T恤', 129.00, '潮流街头风，宽松oversize版型，多款印花图案可选', 180)
ON DUPLICATE KEY UPDATE name=VALUES(name), stock=VALUES(stock);

INSERT INTO cs_product (id, name, category, price, description, stock) VALUES
(4, '夏季薄款防晒衣', '外套', 199.00, 'UPF50+专业防晒，轻薄透气，可收纳便携，户外必备', 120)
ON DUPLICATE KEY UPDATE name=VALUES(name), stock=VALUES(stock);

INSERT INTO cs_product (id, name, category, price, description, stock) VALUES
(5, '高腰阔腿牛仔裤', '裤装', 239.00, '高腰收腹显瘦，阔腿版型，复古水洗蓝，春秋百搭', 100)
ON DUPLICATE KEY UPDATE name=VALUES(name), stock=VALUES(stock);

INSERT INTO cs_product (id, name, category, price, description, stock) VALUES
(6, '碎花雪纺连衣裙', '裙装', 299.00, '法式碎花雪纺面料，收腰显瘦设计，适合约会度假', 80)
ON DUPLICATE KEY UPDATE name=VALUES(name), stock=VALUES(stock);

INSERT INTO cs_product (id, name, category, price, description, stock) VALUES
(7, '男士休闲运动短裤', '裤装', 109.00, '速干面料松紧腰头，运动休闲两穿，夏季清凉', 160)
ON DUPLICATE KEY UPDATE name=VALUES(name), stock=VALUES(stock);

INSERT INTO cs_product (id, name, category, price, description, stock) VALUES
(8, '纯棉卫衣连帽外套', '外套', 259.00, '加厚纯棉面料，连帽抽绳设计，秋冬保暖百搭', 90)
ON DUPLICATE KEY UPDATE name=VALUES(name), stock=VALUES(stock);
