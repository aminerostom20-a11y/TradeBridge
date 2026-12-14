MERGE INTO knowledge KEY(id) VALUES
('payment','PUBLIC',1,'Payment is simulated. Open an unpaid order and choose Pay now. No money is transferred.','支付为模拟操作。打开待付款订单并选择模拟支付，不会产生真实扣款。'),
('delivery','PUBLIC',1,'Delivery is simulated. An administrator dispatches paid orders and the customer confirms receipt under Orders.','配送为模拟操作。管理员为已付款订单发货，顾客在订单页确认收货。'),
('cancel','PUBLIC',1,'Only unpaid orders can be cancelled. Open Orders, select the order and choose Cancel order. Reserved stock returns automatically.','仅待付款订单可以取消。打开订单详情，选择取消订单，预留库存将自动恢复。'),
('inventory','ADMIN',1,'Open Inventory, change available stock and confirm the quantity. Five units or fewer count as low stock.','打开商品库存页面，修改可用库存并确认。库存不超过五件即为低库存。'),
('language','PUBLIC',1,'Use the language selector at the top of the page. Prices stay in CNY and your cart stays intact.','使用页首语言选择器切换语言。人民币价格和购物车内容保持不变。');
MERGE INTO terms KEY(term,entry) VALUES ('pay','payment'),('payment','payment'),('支付','payment'),('付款','payment'),('deliver','delivery'),('shipping','delivery'),('delivery','delivery'),('ship','delivery'),('发货','delivery'),('配送','delivery'),('物流','delivery'),('cancel','cancel'),('cancellation','cancel'),('return','cancel'),('refund','cancel'),('取消','cancel'),('退款','cancel'),('restock','inventory'),('补货','inventory'),('language','language'),('currency','language'),('语言','language'),('币种','language');
