-- 车衣配色管理表（PostgreSQL）
CREATE TABLE IF NOT EXISTS car_wrap_color (
    id BIGSERIAL PRIMARY KEY,
    color_name VARCHAR(50) NOT NULL,
    color_code VARCHAR(20),
    hue_shift REAL NOT NULL,
    saturation_mul REAL NOT NULL,
    value_mul REAL NOT NULL,
    preview_image_url VARCHAR(500),
    sort_order INTEGER DEFAULT 0,
    is_enabled SMALLINT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_color_name UNIQUE (color_name)
);

-- 创建更新时间触发器
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_car_wrap_color_updated_at
BEFORE UPDATE ON car_wrap_color
FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

-- 插入默认配色数据
INSERT INTO car_wrap_color (color_name, color_code, hue_shift, saturation_mul, value_mul, sort_order) VALUES
('红色', '#E74C3C', 0.0, 1.0, 1.0, 1),
('蓝色', '#3498DB', 0.67, 1.0, 1.0, 2),
('白色', '#FFFFFF', 0.0, 0.0, 1.5, 3),
('黑色', '#2C3E50', 0.0, 0.0, 0.15, 4),
('银色', '#BDC3C7', 0.0, 0.0, 0.8, 5),
('金色', '#F39C12', 0.12, 0.7, 1.0, 6)
ON CONFLICT (color_name) DO NOTHING;

