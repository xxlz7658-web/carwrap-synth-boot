# 高清分割API调试指南

## 问题分析

高清分割API返回的 `getData()` 为 null，可能的原因：

### 1. 账号权限问题
- **检查项**: 阿里云账号是否开通了"通用高清分割"服务
- **解决方法**: 
  ```
  登录阿里云控制台 → 视觉智能开放平台 → 图像分割 → 通用高清分割
  确认服务已开通并有配额
  ```

### 2. API版本差异
- **通用分割**: `SegmentCommonImage` - 免费/低成本
- **通用高清分割**: `SegmentHDCommonImage` - 需要额外开通

### 3. 图片要求不符
- **支持格式**: JPG, PNG, BMP
- **图片大小**: 
  - 最小: 64x64 像素
  - 最大: 4096x4096 像素
  - 文件大小: < 10MB
- **URL要求**: 
  - 必须可公开访问
  - HTTPS协议优先
  - 响应时间 < 3秒

---

## 当前增强的错误日志

已添加详细的错误检查和日志输出：

```java
// 1. 检查响应Body
if (response.getBody() == null) {
    log.error("API响应Body为空，HTTP状态码: {}", response.getStatusCode());
    throw new RuntimeException("响应Body为空");
}

// 2. 输出基本信息
log.info("API响应 - RequestId: {}, Message: {}", 
        response.getBody().getRequestId(), 
        response.getBody().getMessage());

// 3. 检查Data字段
if (response.getBody().getData() == null) {
    log.error("可能原因：");
    log.error("1. 图片格式不支持（仅支持JPG/PNG）");
    log.error("2. 图片URL无法访问");
    log.error("3. API权限或配额不足");
    log.error("4. 图片尺寸超出限制");
    throw new RuntimeException("Data字段为空");
}
```

---

## 调试步骤

### 步骤1: 查看完整日志
重启服务并上传图片，查看日志输出：
```bash
tail -f logs/spring.log | grep -A 10 "通用高清分割"
```

关键信息：
- `RequestId`: 用于阿里云工单查询
- `Message`: 错误描述信息
- `HTTP状态码`: 200表示请求成功，但Data可能为空

### 步骤2: 检查图片URL
确认上传到阿里云OSS的图片URL：
```bash
# 查看日志中的图片URL
grep "上传图片到阿里云官方OSS" logs/spring.log
```

测试URL是否可访问：
```bash
curl -I "图片URL"
# 应返回 200 OK
```

### 步骤3: 验证API权限
```bash
# 使用阿里云CLI测试
aliyun imageseg SegmentHDCommonImage \
  --ImageUrl "your-image-url" \
  --region cn-shanghai
```

### 步骤4: 检查配额
登录阿里云控制台：
```
视觉智能开放平台 → 图像分割 → 用量统计
查看"通用高清分割"的配额和使用情况
```

---

## 常见错误码和解决方案

### Error: Data为空
**原因**: 
1. 服务未开通或配额不足
2. 图片格式/大小不符合要求
3. 图片URL无法访问

**解决方案**:
```
1. 确认开通"通用高清分割"服务
2. 检查图片格式为JPG/PNG，大小在64x64到4096x4096之间
3. 测试图片URL是否可公开访问（使用curl测试）
```

### Error: InvalidParameter.ImageUrl
**原因**: 图片URL格式错误或无法访问

**解决方案**:
```
1. 确保URL以 http:// 或 https:// 开头
2. 确保URL可公开访问（不需要鉴权）
3. 建议使用阿里云OSS的公开读URL
```

### Error: Throttling
**原因**: 请求频率超过限制

**解决方案**:
```
1. 免费版: 2次/秒
2. 付费版: 10次/秒
3. 添加请求限流或升级套餐
```

---

## 降级方案

如果高清分割暂时无法使用，可以临时降级到普通分割：

```java
// 在 CarRecolorService.java 中
private final AliyunVisionService aliyunVisionService;  // 普通分割
// private final AliyunHDSegmentService aliyunHDSegmentService;  // 高清分割

// 使用普通分割
String maskBase64 = aliyunVisionService.segmentVehicle(ossImageUrl);
```

### 普通分割 vs 高清分割对比

| 特性 | 普通分割 | 高清分割 |
|------|---------|---------|
| 分辨率 | 标准 | 超高清 |
| 边缘精度 | 一般 | 精细 |
| 处理速度 | 快 | 较慢 |
| 成本 | 免费/低 | 较高 |
| 部件识别 | 前景/背景 | 可区分细节 |
| 适用场景 | 一般换色 | 专业级换色 |

---

## 测试建议

### 1. 先测试普通分割
```bash
# 确认基础功能正常
curl -X POST http://localhost:8080/api/car/recolor \
  -F "file=@test-car.jpg" \
  -F "color=红色"
```

### 2. 再测试高清分割
```bash
# 切换到高清分割后测试
curl -X POST http://localhost:8080/api/car/recolor \
  -F "file=@test-car.jpg" \
  -F "color=红色"
```

### 3. 对比结果
比较两种分割方式的：
- 处理时间
- 边缘精度
- 换色效果

---

## 下次启动时的检查清单

1. [ ] 查看启动日志中的 "阿里云视觉智能高清分割客户端初始化完成"
2. [ ] 上传测试图片
3. [ ] 观察日志中的 `RequestId` 和 `Message`
4. [ ] 检查是否有 "Data字段为空" 错误
5. [ ] 如有错误，根据 `Message` 内容定位问题
6. [ ] 记录 `RequestId` 以便联系阿里云技术支持

---

## 联系阿里云技术支持

如果以上步骤无法解决问题，提供以下信息给阿里云技术支持：

1. **RequestId**: 从日志中获取
2. **时间戳**: 出错的具体时间
3. **图片URL**: 上传的图片URL
4. **错误信息**: 完整的错误日志
5. **账号信息**: 阿里云账号ID

工单地址: https://workorder.console.aliyun.com/

---

## 预期的正常日志输出

```
2025-XX-XX XX:XX:XX.XXX  INFO - 开始调用阿里云通用高清分割API
2025-XX-XX XX:XX:XX.XXX  INFO - 阿里云通用高清分割API调用完成
2025-XX-XX XX:XX:XX.XXX  INFO - API响应 - RequestId: xxx-xxx-xxx, Message: null
2025-XX-XX XX:XX:XX.XXX  INFO - 成功获取mask图像URL，长度: 12345
2025-XX-XX XX:XX:XX.XXX  INFO - 开始车辆部件分层提取...
2025-XX-XX XX:XX:XX.XXX  INFO - 部件分层统计 - 车身:XXXpx, 玻璃:XXXpx, 轮胎:XXXpx, 轮毂:XXXpx
2025-XX-XX XX:XX:XX.XXX  INFO - 车辆部件分层提取完成
```

**如果看到以上日志，说明高清分割工作正常！**

