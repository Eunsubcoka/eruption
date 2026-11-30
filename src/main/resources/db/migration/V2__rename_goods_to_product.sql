RENAME TABLE goods TO product, goods_option TO product_option;
ALTER TABLE product_option RENAME COLUMN goods_id TO product_id;
ALTER TABLE product_option RENAME COLUMN option_name TO name;
ALTER TABLE order_item RENAME COLUMN goods_option_id TO product_option_id;