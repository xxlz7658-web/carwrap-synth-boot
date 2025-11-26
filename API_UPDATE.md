# 豆包图像生成API适配说明

## 更新内容

已将代码从聊天API（`/chat/completions`）改为图像生成API（`/images/generations`）。

## 主要变更

### 1. 配置文件 (`application.yml`)

```yaml
doubao:
  api-key: ${DOUBAO_API_KEY:6d3f4977-b1b4-401e-9dfe-681d467c911d}
  api-url: ${DOUBAO_API_URL:https://ark.cn-beijing.volces.com/api/v3/images/generations}
  model: ${DOUBAO_MODEL:doubao-seedream-4-0-250828}
```

### 2. 请求格式

#### 单图换色
```json
{
  "model": "doubao-seedream-4-0-250828",
  "prompt": "请将这张车辆图片中的车身颜色改为红色...",
  "image": ["data:image/jpeg;base64,/9j/4AAQ..."],
  "response_format": "b64_json",
  "size": "1024x1024"
}
```

#### 双图贴图
```json
{
  "model": "doubao-seedream-4-0-250828",
  "prompt": "请将第二张纹理图片的图案应用到第一张车辆图片的车身上...",
  "image": ["data:image/jpeg;base64,/9j/4AAQ...", "data:image/jpeg;base64,iVBOR..."],
  "response_format": "b64_json",
  "size": "1024x1024"
}
```

### 3. 响应格式

```json
{
  "data": [
    {
      "b64_json": "iVBORw0KGgoAAAANSUhEUgAA..."
    }
  ]
}
```

## API对比

### 旧API（聊天API）
- URL: `/api/v3/chat/completions`
- 请求: `messages` 数组，包含 `role` 和 `content`
- 响应: `choices[0].message.content`

### 新API（图像生成API）
- URL: `/api/v3/images/generations`
- 请求: `prompt` + `image` 数组
- 响应: `data[0].b64_json`

## 测试

```bash
# 换色
curl -X POST http://localhost:8080/api/car/recolor \
  -F "file=@car.jpg" \
  -F "color=红色"

# 贴图
curl -X POST http://localhost:8080/api/car/recolor-with-texture \
  -F "image=@car.jpg" \
  -F "texture=@texture.png" \
  -F "color=蓝色"
```

## 注意事项

1. **API密钥**: 已设置默认值 `6d3f4977-b1b4-401e-9dfe-681d467c911d`
2. **模型**: 使用 `doubao-seedream-4-0-250828`
3. **图片格式**: 返回 `b64_json` 格式
4. **图片尺寸**: 默认 `1024x1024`

## 完成！

现在可以正常使用豆包图像生成API了！✅

