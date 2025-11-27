#!/bin/bash

# 贴图位置管理功能测试脚本

echo "========================================="
echo[object Object]贴图位置管理功能测试"
echo "========================================="

# 配置
APP_URL="http://localhost:8080"
STATION_URL="http://localhost:8081"

echo ""
echo "1️⃣ 测试App端 - 获取位置列表"
echo "GET ${APP_URL}/api/position/list"
curl -s "${APP_URL}/api/position/list" | jq '.'

echo ""
echo "2️⃣ 测试App端 - 获取热门位置"
echo "GET ${APP_URL}/api/position/hot"
curl -s "${APP_URL}/api/position/hot" | jq '.'

echo ""
echo "3️⃣ 测试App端 - 获取位置详情"
echo "GET ${APP_URL}/api/position/1"
curl -s "${APP_URL}/api/position/1" | jq '.'

echo ""
echo "4️⃣ 测试Station端 - 分页查询"
echo "GET ${STATION_URL}/api/admin/position/list?page=1&size=5"
curl -s "${STATION_URL}/api/admin/position/list?page=1&size=5" | jq '.'

echo ""
echo "5️⃣ 测试Station端 - 获取所有位置"
echo "GET ${STATION_URL}/api/admin/position/all"
curl -s "${STATION_URL}/api/admin/position/all" | jq '.'

echo ""
echo "6️⃣ 测试Station端 - 新增位置"
echo "POST ${STATION_URL}/api/admin/position/save"
curl -s -X POST "${STATION_URL}/api/admin/position/save" \
  -H "Content-Type: application/json" \
  -d '{
    "positionName": "轮毂装饰",
    "positionDescription": "在车辆四个轮毂的外圈位置贴图，形成装饰边框效果，突出轮毂的运动感",
    "sortOrder": 8,
    "isHot": 0,
    "status": 1
  }' | jq '.'

echo ""
echo "7️⃣ 测试Station端 - 搜索位置"
echo "GET ${STATION_URL}/api/admin/position/list?keyword=车门"
curl -s "${STATION_URL}/api/admin/position/list?keyword=车门" | jq '.'

echo ""
echo "8️⃣ 测试Station端 - 更新状态"
echo "PUT ${STATION_URL}/api/admin/position/status/5?status=0"
curl -s -X PUT "${STATION_URL}/api/admin/position/status/5?status=0" | jq '.'

echo ""
echo "9️⃣ 测试Station端 - 设置热门"
echo "PUT ${STATION_URL}/api/admin/position/hot/5?isHot=1"
curl -s -X PUT "${STATION_URL}/api/admin/position/hot/5?isHot=1" | jq '.'

echo ""
echo "========================================="
echo "✅ 测试完成！"
echo "========================================="
echo ""
echo[object Object]贴图换色测试（需要图片文件）："
echo "curl -X POST ${APP_URL}/api/car/recolor-with-texture-by-id \\"
echo "  -F 'image=@car.jpg' \\"
echo "  -F 'texture=@pattern.png' \\"
echo "  -F 'colorId=1' \\"
echo "  -F 'positionId=1'"
echo ""

