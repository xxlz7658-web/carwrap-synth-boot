# 车辆换色系统升级说明

## 一、核心升级：从通用分割到通用高清分割

### 1. API 升级
- **旧版**: `SegmentCommonImage` (通用分割)
- **新版**: `SegmentHDCommonImage` (通用高清分割)

### 2. 高清分割优势
- **更高精度**: 超高清分辨率处理，边缘更精细
- **更好的细节**: 能识别玻璃、轮胎等细微部件
- **原生Alpha通道**: 提供透明度信息，便于部件识别

---

## 二、车辆部件分层提取

### 实现位置
`AliyunHDSegmentService.java` - 新增的高清分割服务

### 部件识别规则

#### 1. 车身 (Body)
```
条件: 饱和度 S ∈ [0.1, 1.0] 且 明度 V ∈ [0.2, 0.9]
优化: 形态学闭运算消除孔洞
用途: 主要换色区域
```

#### 2. 玻璃 (Glass)
```
条件: 饱和度 S < 0.1 且 半透明 (100 < Alpha < 255)
优化: 保留透明度特性
用途: 保持原样或轻微调色
```

#### 3. 轮胎 (Tire)
```
条件: 色相 H ∈ [0°, 30°] 且 明度 V < 0.4
优化: 形态学闭运算 + 轮廓检测
用途: 固定为哑光黑
```

#### 4. 轮毂 (Wheel)
```
条件: 明度 V > 0.7 且 饱和度 S < 0.2
优化: 膨胀运算补齐细节
用途: 保留金属质感
```

---

## 三、形态学处理优化

### 实现的算法

#### 1. 膨胀运算 (Dilate)
```java
作用: 扩大前景区域，填补小孔
应用: 轮毂掩码补全
卷积核: 3x3
```

#### 2. 腐蚀运算 (Erode)
```java
作用: 缩小前景区域，消除噪点
应用: 配合膨胀运算使用
卷积核: 3x3
```

#### 3. 闭运算 (Close)
```java
作用: 先膨胀后腐蚀，消除内部孔洞
应用: 车身、玻璃、轮胎掩码
流程: Dilate → Erode
```

---

## 四、数据结构

### VehiclePartsMasks 类
```java
public static class VehiclePartsMasks {
    public String bodyMask;   // 车身掩码 (Base64)
    public String glassMask;  // 玻璃掩码 (Base64)
    public String tireMask;   // 轮胎掩码 (Base64)
    public String wheelMask;  // 轮毂掩码 (Base64)
    public String fullMask;   // 完整车辆掩码 (Base64)
}
```

---

## 五、接口兼容性

### 向后兼容
```java
// 旧接口仍可用，内部调用高清分割
public String segmentVehicle(String imageUrl) {
    VehiclePartsMasks parts = segmentVehicleWithParts(imageUrl);
    return parts.fullMask;  // 返回完整掩码
}
```

### 新接口
```java
// 完整部件分层
public VehiclePartsMasks segmentVehicleWithParts(String imageUrl)
```

---

## 六、前端功能增强

### 蒙版编辑器
- **位置**: `src/main/resources/static/index.html`
- **功能**: 
  - ✅ 画笔工具 - 手动添加贴膜区域
  - ✅ 橡皮擦工具 - 清除蒙版区域
  - ✅ 实时Canvas预览
  - ✅ 自定义蒙版传递到后端

### 贴图功能优化
- **可选颜色**: 贴图时颜色参数改为可选
- **直接贴图**: 不选颜色时仅应用纹理，不做颜色调整
- **透明度处理**: Alpha通道正确设置为255，避免显示空白

---

## 七、代码文件清单

### 新增文件
```
src/main/java/com/cwsynth/carwrapsynthboot/service/
├── AliyunHDSegmentService.java  (新增 - 高清分割服务)
```

### 修改文件
```
src/main/java/com/cwsynth/carwrapsynthboot/service/
├── CarRecolorService.java              (更新依赖)
├── ColorReplacementService.java        (优化颜色处理)

src/main/java/com/cwsynth/carwrapsynthboot/controller/
├── CarWrapController.java              (修复语法错误)

src/main/resources/static/
├── index.html                          (合并蒙版编辑功能)
```

### 删除文件
```
/index.html  (根目录 - 已删除，避免冲突)
```

---

## 八、关键改进点

### 1. 语法错误修复
✅ `CarWrapController.java` 第99行缺少的右花括号已修复

### 2. HTML文件合并
✅ 根目录 `index.html` 的蒙版编辑功能已合并到 `src/main/resources/static/index.html`
✅ 删除重复的根目录文件

### 3. 贴图功能优化
✅ 颜色参数改为可选 (`required = false`)
✅ 前端不选颜色时不弹出提示
✅ 后端检测颜色为空时跳过颜色调整

### 4. 透明度问题修复
✅ `applyOverlayBlend` 方法返回值添加 Alpha 通道 (0xFF)
✅ 确保输出图像不透明，避免前端显示空白

---

## 九、下一步计划（可选扩展）

### 1. MobileSAM 集成
- 使用 MobileSAM 对部件边缘进行精细化分割
- 生成提示框 (bounding box) 作为 SAM 输入
- 融合 SAM 掩码与阿里云掩码 (权重 0.3:0.7)

### 2. AI 质感换色
- 集成车漆质感迁移模型 (MobileNetV2)
- 保留光影和高光分布
- 黑色车漆特殊处理（伽马校正 + 蓝色高光）

### 3. 部件差异化处理
- 玻璃：保留透明度，轻微色温调整
- 轮胎：固定哑光黑
- 轮毂：保留金属质感，微调高光
- 车灯/车标：完全保留原图

---

## 十、测试建议

### 1. 编译测试
```bash
./mvnw clean package -DskipTests
```

### 2. 功能测试
- [ ] 上传车辆图片
- [ ] 生成蒙版
- [ ] 使用画笔/橡皮擦编辑蒙版
- [ ] 上传纹理图片
- [ ] 选择颜色（可选）
- [ ] 应用贴图
- [ ] 验证结果不为空白

### 3. API 测试
```bash
# 测试蒙版生成
curl -X POST http://localhost:8080/api/car/generate-mask \
  -F "file=@car.jpg"

# 测试贴图（带颜色）
curl -X POST http://localhost:8080/api/car/recolor-with-texture \
  -F "image=@car.jpg" \
  -F "texture=@texture.png" \
  -F "color=红色"

# 测试贴图（不带颜色）
curl -X POST http://localhost:8080/api/car/recolor-with-texture \
  -F "image=@car.jpg" \
  -F "texture=@texture.png"
```

---

## 十一、API 密钥配置

确保 `application.yml` 或 `application.properties` 包含：

```yaml
aliyun:
  vision:
    access-key-id: ${ALIYUN_ACCESS_KEY_ID}
    access-key-secret: ${ALIYUN_ACCESS_KEY_SECRET}

minio:
  endpoint: ${MINIO_ENDPOINT}
  access-key: ${MINIO_ACCESS_KEY}
  secret-key: ${MINIO_SECRET_KEY}
  bucket-name: ${MINIO_BUCKET_NAME}
  public-url: ${MINIO_PUBLIC_URL}
```

---

## 完成状态

✅ 通用高清分割 API 升级
✅ 车辆部件分层提取
✅ 形态学处理优化
✅ 前端蒙版编辑器集成
✅ 贴图可选颜色功能
✅ 透明度问题修复
✅ 代码语法错误修复
✅ HTML 文件合并

**系统已就绪，可以开始测试！**

