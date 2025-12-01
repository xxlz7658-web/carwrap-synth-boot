// 应用主逻辑

// 全局变量
let selectedColor = null;
let selectedPosition = null;
let selectedTemplate = null;
let carImageFile = null;
let textureCarImageFile = null;
let textureImageFile = null;
let videoImageFile = null;

/**
 * 初始化应用
 */
async function initApp() {
    // 检查登录状态
    checkLoginStatus();
    
    // 加载颜色列表
    await loadColorList();
    
    // 加载位置列表
    await loadPositionList();
    
    // 加载视频模板
    await loadVideoTemplates();
    
    // 加载用户信息
    await loadUserInfo();
    
    // 绑定事件监听
    bindEventListeners();
}

/**
 * 检查登录状态
 */
function checkLoginStatus() {
    const token = localStorage.getItem('auth_token');
    if (!token) {
        // 未登录，重定向到登录页面
        window.location.href = '/login.html';
        return false;
    }
    return true;
}

/**
 * 加载颜色列表
 */
async function loadColorList() {
    try {
        showLoading('加载颜色列表...');
        const colors = await ApiService.getColorList();
        Storage.setColorList(colors);
        renderColorGrid('colorList', colors);
        renderColorGrid('textureColorList', colors);
        hideLoading();
    } catch (error) {
        hideLoading();
        showError('加载颜色列表失败：' + error.message);
    }
}

/**
 * 加载位置列表
 */
async function loadPositionList() {
    try {
        showLoading('加载位置列表...');
        const positions = await ApiService.getPositionList();
        Storage.setPositionList(positions);
        renderPositionGrid('positionList', positions);
        hideLoading();
    } catch (error) {
        hideLoading();
        showError('加载位置列表失败：' + error.message);
    }
}

/**
 * 加载视频模板
 */
async function loadVideoTemplates() {
    try {
        showLoading('加载视频模板...');
        const prompts = await ApiService.getHotVideoPrompts();
        Storage.setVideoPrompts(prompts);
        renderTemplateGrid('hotTemplates', prompts);
        
        // 加载所有模板到下拉框
        const allPrompts = await ApiService.getVideoPrompts();
        renderPromptSelect('promptSelect', allPrompts);
        hideLoading();
    } catch (error) {
        hideLoading();
        showError('加载视频模板失败：' + error.message);
    }
}

/**
 * 加载用户信息
 */
async function loadUserInfo() {
    try {
        const userInfo = await ApiService.getUserInfo();
        Storage.setUserInfo(userInfo);
        
        // 填充用户信息
        if (userInfo.avatar) {
            document.getElementById('userAvatar').src = userInfo.avatar;
        }
        document.getElementById('nickname').value = userInfo.nickname || '';
        document.getElementById('gender').value = userInfo.gender || '';
    } catch (error) {
        console.error('加载用户信息失败：', error);
    }
}

/**
 * 渲染颜色网格
 */
function renderColorGrid(containerId, colors) {
    const container = document.getElementById(containerId);
    container.innerHTML = '';
    
    if (!colors || colors.length === 0) {
        container.innerHTML = '<p class="loading">暂无颜色</p>';
        return;
    }
    
    colors.forEach(color => {
        const colorItem = document.createElement('div');
        colorItem.className = 'color-item';
        colorItem.innerHTML = `
            <div class="color-preview" style="background-color: ${color.colorCode || '#ccc'};"></div>
            <div>${color.colorName}</div>
        `;
        
        colorItem.addEventListener('click', () => {
            selectColor(colorItem, color, containerId);
        });
        
        container.appendChild(colorItem);
    });
}

/**
 * 选择颜色
 */
function selectColor(element, color, containerId) {
    // 移除其他选中样式
    const container = document.getElementById(containerId);
    container.querySelectorAll('.color-item').forEach(item => {
        item.classList.remove('selected');
    });
    
    // 添加选中样式
    element.classList.add('selected');
    
    if (containerId === 'colorList') {
        selectedColor = color;
    }
}

/**
 * 渲染位置网格
 */
function renderPositionGrid(containerId, positions) {
    const container = document.getElementById(containerId);
    container.innerHTML = '';
    
    if (!positions || positions.length === 0) {
        container.innerHTML = '<p class="loading">暂无位置</p>';
        return;
    }
    
    positions.forEach(position => {
        const positionItem = document.createElement('div');
        positionItem.className = 'position-item';
        positionItem.innerHTML = `<div>${position.positionName}</div>`;
        
        positionItem.addEventListener('click', () => {
            selectPosition(positionItem, position);
        });
        
        container.appendChild(positionItem);
    });
}

/**
 * 选择位置
 */
function selectPosition(element, position) {
    // 移除其他选中样式
    const container = document.getElementById('positionList');
    container.querySelectorAll('.position-item').forEach(item => {
        item.classList.remove('selected');
    });
    
    // 添加选中样式
    element.classList.add('selected');
    selectedPosition = position;
}

/**
 * 渲染模板网格
 */
function renderTemplateGrid(containerId, templates) {
    const container = document.getElementById(containerId);
    container.innerHTML = '';
    
    if (!templates || templates.length === 0) {
        container.innerHTML = '<p class="loading">暂无模板</p>';
        return;
    }
    
    templates.forEach(template => {
        const templateItem = document.createElement('div');
        templateItem.className = 'template-item';
        templateItem.innerHTML = `
            <div>${template.promptName}</div>
            <p style="font-size: 12px; color: #999; margin-top: 5px;">${template.promptDescription}</p>
        `;
        
        templateItem.addEventListener('click', () => {
            selectTemplate(templateItem, template);
        });
        
        container.appendChild(templateItem);
    });
}

/**
 * 选择模板
 */
function selectTemplate(element, template) {
    // 移除其他选中样式
    const container = document.getElementById('hotTemplates');
    container.querySelectorAll('.template-item').forEach(item => {
        item.classList.remove('selected');
    });
    
    // 添加选中样式
    element.classList.add('selected');
    selectedTemplate = template;
    
    // 同时更新下拉框
    document.getElementById('promptSelect').value = template.id;
}

/**
 * 渲染模板下拉框
 */
function renderPromptSelect(selectId, templates) {
    const select = document.getElementById(selectId);
    select.innerHTML = '<option value="">-- 请选择模板 --</option>';
    
    if (templates && templates.length > 0) {
        templates.forEach(template => {
            const option = document.createElement('option');
            option.value = template.id;
            option.textContent = template.promptName;
            select.appendChild(option);
        });
    }
}

/**
 * 标签页切换
 */
function showTab(tabName) {
    // 隐藏所有标签页
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });
    
    // 移除所有导航链接的活跃状态
    document.querySelectorAll('.nav-link').forEach(link => {
        link.classList.remove('active');
    });
    
    // 显示指定标签页
    const activeTab = document.getElementById(tabName);
    if (activeTab) {
        activeTab.classList.add('active');
    }
    
    // 标记对应导航链接为活跃
    event.target.classList.add('active');
}

// ==================== 换色功能 ====================

/**
 * 处理图片选择（换色）
 */
function handleImageSelect(event) {
    const file = event.target.files[0];
    if (!file) return;
    
    carImageFile = file;
    displayImagePreview(file, 'previewImage', 'uploadBox', 'selectedImage');
}

/**
 * 显示图片预览
 */
function displayImagePreview(file, previewId, uploadBoxId, selectedImageContainerId) {
    const reader = new FileReader();
    reader.onload = (e) => {
        document.getElementById(previewId).src = e.target.result;
        document.getElementById(uploadBoxId).style.display = 'none';
        document.getElementById(selectedImageContainerId).style.display = 'block';
    };
    reader.readAsDataURL(file);
}

/**
 * 移除图片
 */
function removeImage() {
    carImageFile = null;
    document.getElementById('carImageInput').value = '';
    document.getElementById('uploadBox').style.display = 'block';
    document.getElementById('selectedImage').style.display = 'none';
}

/**
 * 开始换色
 */
async function recolorImage() {
    if (!carImageFile) {
        showError('请选择车辆图片');
        return;
    }
    
    if (!selectedColor) {
        showError('请选择颜色');
        return;
    }
    
    try {
        showLoading('正在换色，请稍候...');
        const result = await ApiService.recolorById(carImageFile, selectedColor.id);
        hideLoading();
        
        // 显示结果
        document.getElementById('recolorResult').style.display = 'block';
        document.getElementById('resultImage').src = result.imageUrl;
        document.getElementById('resultInfo').innerHTML = `
            <p><strong>颜色名称：</strong> ${result.colorName}</p>
            <p><strong>颜色代码：</strong> ${result.colorCode || '-'}</p>
        `;
        
        showSuccess('换色成功！');
    } catch (error) {
        hideLoading();
        showError('换色失败：' + error.message);
    }
}

/**
 * 重新换色
 */
function resetRecolor() {
    document.getElementById('recolorResult').style.display = 'none';
    removeImage();
    selectedColor = null;
    document.querySelectorAll('#colorList .color-item').forEach(item => {
        item.classList.remove('selected');
    });
}

// ==================== 贴图功能 ====================

/**
 * 处理贴图车辆图片选择
 */
function handleTextureCarImageSelect(event) {
    const file = event.target.files[0];
    if (!file) return;
    
    textureCarImageFile = file;
    displayImagePreview(file, 'textureCarPreviewImage', 'textureCarUploadBox', 'textureCarSelectedImage');
}

/**
 * 处理纹理选择
 */
function handleTextureSelect(event) {
    const file = event.target.files[0];
    if (!file) return;
    
    textureImageFile = file;
    displayImagePreview(file, 'texturePreviewImage', 'textureUploadBox', 'textureSelectedImage');
}

/**
 * 应用贴图
 */
async function applyTexture() {
    if (!textureCarImageFile) {
        showError('请选择车辆图片');
        return;
    }
    
    if (!textureImageFile) {
        showError('请选择纹理贴图');
        return;
    }
    
    if (!selectedPosition) {
        showError('请选择贴图位置');
        return;
    }
    
    // 验证贴图是否超出位置边界
    const validation = await validateTextureBounds();
    if (!validation.valid) {
        showError('贴图超出位置边界：' + validation.message);
        return;
    }
    
    try {
        showLoading('正在应用贴图，请稍候...');
        
        const colorId = selectedColor ? selectedColor.id : null;
        const result = await ApiService.recolorWithTextureById(
            textureCarImageFile,
            textureImageFile,
            colorId,
            selectedPosition.id
        );
        
        hideLoading();
        
        // 显示结果
        document.getElementById('textureResult').style.display = 'block';
        document.getElementById('textureResultImage').src = result.imageUrl;
        
        let infoHtml = `<p><strong>位置：</strong> ${result.positionName}</p>`;
        if (result.colorName) {
            infoHtml += `<p><strong>颜色：</strong> ${result.colorName}</p>`;
        }
        document.getElementById('textureResultInfo').innerHTML = infoHtml;
        
        showSuccess('贴图应用成功！');
    } catch (error) {
        hideLoading();
        showError('贴图应用失败：' + error.message);
    }
}

/**
 * 验证贴图是否超出位置边界
 */
async function validateTextureBounds() {
    return new Promise((resolve) => {
        // 获取贴图尺寸
        const textureImage = document.getElementById('texturePreviewImage');
        if (!textureImage.complete) {
            resolve({ valid: true }); // 图片未加载完，先通过
            return;
        }
        
        const textureWidth = textureImage.naturalWidth;
        const textureHeight = textureImage.naturalHeight;
        
        // 获取原始车辆图片尺寸
        const carImage = document.getElementById('textureCarPreviewImage');
        const carWidth = carImage.naturalWidth || 1920;
        const carHeight = carImage.naturalHeight || 1080;
        
        // 获取位置边界
        const boundsX = selectedPosition.boundsX || 0;
        const boundsY = selectedPosition.boundsY || 0;
        const boundsWidth = selectedPosition.boundsWidth || carWidth;
        const boundsHeight = selectedPosition.boundsHeight || carHeight;
        
        // 检查贴图是否超出边界
        // 贴图通常会被缩放到适应位置大小，需要检查贴图尺寸与位置尺寸的比例
        const textureAspectRatio = textureWidth / textureHeight;
        const boundsAspectRatio = boundsWidth / boundsHeight;
        
        // 计算实际的贴图尺寸（考虑缩放）
        let scaledWidth, scaledHeight;
        if (textureAspectRatio > boundsAspectRatio) {
            // 贴图更宽
            scaledWidth = boundsWidth;
            scaledHeight = boundsWidth / textureAspectRatio;
        } else {
            // 贴图更高
            scaledHeight = boundsHeight;
            scaledWidth = boundsHeight * textureAspectRatio;
        }
        
        const isValid = scaledWidth <= boundsWidth && scaledHeight <= boundsHeight;
        
        if (!isValid) {
            const message = `贴图尺寸(${textureWidth}×${textureHeight})与位置尺寸(${boundsWidth}×${boundsHeight})不匹配`;
            resolve({ valid: false, message });
        } else {
            resolve({ valid: true });
        }
    });
}

/**
 * 重新贴图
 */
function resetTexture() {
    document.getElementById('textureResult').style.display = 'none';
    
    // 清空文件
    textureCarImageFile = null;
    textureImageFile = null;
    document.getElementById('textureCarImageInput').value = '';
    document.getElementById('textureInput').value = '';
    document.getElementById('textureCarUploadBox').style.display = 'block';
    document.getElementById('textureCarSelectedImage').style.display = 'none';
    document.getElementById('textureUploadBox').style.display = 'block';
    document.getElementById('textureSelectedImage').style.display = 'none';
    
    // 清空选择
    selectedPosition = null;
    document.querySelectorAll('#positionList .position-item').forEach(item => {
        item.classList.remove('selected');
    });
}

// ==================== 视频生成功能 ====================

/**
 * 处理视频图片选择
 */
function handleVideoImageSelect(event) {
    const file = event.target.files[0];
    if (!file) return;
    
    videoImageFile = file;
    displayImagePreview(file, 'videoPreviewImage', 'videoUploadBox', 'videoSelectedImage');
}

/**
 * 生成视频
 */
async function generateVideo() {
    if (!videoImageFile) {
        showError('请选择图片');
        return;
    }
    
    const promptId = document.getElementById('promptSelect').value;
    if (!promptId) {
        showError('请选择视频模板');
        return;
    }
    
    try {
        showLoading('正在生成视频，请稍候...');
        
        const customPrompt = document.getElementById('customPrompt').value;
        const resolution = document.getElementById('resolution').value;
        const duration = document.getElementById('duration').value;
        
        const result = await ApiService.generateVideo(
            videoImageFile,
            promptId,
            customPrompt,
            resolution,
            duration
        );
        
        hideLoading();
        showSuccess('视频生成请求已提交，您可以在历史记录中查看生成进度');
        
        // 加载生成历史
        await loadVideoHistory();
    } catch (error) {
        hideLoading();
        showError('视频生成失败：' + error.message);
    }
}

/**
 * 加载视频生成历史
 */
async function loadVideoHistory() {
    try {
        const history = await ApiService.getVideoHistory(1, 100);
        
        const historyList = document.getElementById('historyList');
        historyList.innerHTML = '';
        
        if (!history.records || history.records.length === 0) {
            historyList.innerHTML = '<p class="loading">暂无生成历史</p>';
            return;
        }
        
        history.records.forEach(item => {
            const historyItem = document.createElement('div');
            historyItem.className = 'history-item';
            
            let statusClass = '';
            let statusText = '';
            
            if (item.status === 0) {
                statusClass = 'processing';
                statusText = '处理中';
            } else if (item.status === 1) {
                statusClass = 'success';
                statusText = '成功';
            } else if (item.status === 2) {
                statusClass = 'failed';
                statusText = '失败';
            }
            
            historyItem.innerHTML = `
                <img src="${item.imageUrl}" alt="缩略图" class="history-thumbnail">
                <div class="history-info">
                    <div class="history-status ${statusClass}">${statusText}</div>
                    <p>${item.templateName}</p>
                    <p style="font-size: 12px; color: #999;">${formatDate(item.createTime)}</p>
                    ${item.status === 1 ? `<a href="${item.videoUrl}" target="_blank">查看视频</a>` : ''}
                    <a href="#" onclick="deleteVideo(${item.id})">删除</a>
                </div>
            `;
            
            historyList.appendChild(historyItem);
        });
        
        document.getElementById('videoHistory').style.display = 'block';
    } catch (error) {
        console.error('加载历史记录失败：', error);
    }
}

/**
 * 删除视频
 */
async function deleteVideo(id) {
    if (!confirm('确定要删除这个视频吗？')) {
        return;
    }
    
    try {
        await ApiService.deleteVideo(id);
        showSuccess('删除成功');
        await loadVideoHistory();
    } catch (error) {
        showError('删除失败：' + error.message);
    }
}

// ==================== 个人中心功能 ====================

/**
 * 处理头像选择
 */
function handleAvatarSelect(event) {
    const file = event.target.files[0];
    if (!file) return;
    
    const reader = new FileReader();
    reader.onload = (e) => {
        document.getElementById('userAvatar').src = e.target.result;
    };
    reader.readAsDataURL(file);
}

/**
 * 更新用户信息
 */
async function updateProfile() {
    try {
        const nickname = document.getElementById('nickname').value;
        const gender = document.getElementById('gender').value;
        const avatarInput = document.getElementById('avatarInput');
        
        let avatar = document.getElementById('userAvatar').src;
        
        // 如果有新的头像文件，这里应该上传到服务器
        // 目前使用 DataURL，实际应用中应该上传文件
        
        showLoading('保存中...');
        await ApiService.updateUserInfo(nickname, avatar, gender);
        hideLoading();
        
        showSuccess('保存成功');
    } catch (error) {
        hideLoading();
        showError('保存失败：' + error.message);
    }
}

/**
 * 登出
 */
function logout() {
    if (confirm('确定要登出吗？')) {
        localStorage.removeItem('auth_token');
        localStorage.removeItem('user_info');
        window.location.href = '/login.html';
    }
}

// ==================== 事件绑定 ====================

/**
 * 绑定事件监听
 */
function bindEventListeners() {
    // 拖放上传
    const uploadBoxes = document.querySelectorAll('.upload-box');
    uploadBoxes.forEach(box => {
        box.addEventListener('dragover', (e) => {
            e.preventDefault();
            box.style.borderColor = '#2563eb';
        });
        
        box.addEventListener('dragleave', () => {
            box.style.borderColor = '';
        });
        
        box.addEventListener('drop', (e) => {
            e.preventDefault();
            box.style.borderColor = '';
            
            const files = e.dataTransfer.files;
            if (files.length > 0) {
                const inputId = box.parentElement.querySelector('input[type="file"]').id;
                const input = document.getElementById(inputId);
                input.files = files;
                
                const event = new Event('change', { bubbles: true });
                input.dispatchEvent(event);
            }
        });
    });
}

// ==================== 历史记录 ====================

/**
 * 加载用户历史记录
 */
async function loadUserHistory() {
    try {
        showLoading('加载历史记录...');
        
        // 加载统计信息
        const stats = await fetch('/api/history/stats').then(r => r.json()).then(r => r.data);
        document.getElementById('totalCount').textContent = stats.totalCount;
        document.getElementById('recolorCount').textContent = stats.recolorCount;
        document.getElementById('textureCount').textContent = stats.textureCount;
        
        // 加载历史记录列表
        const response = await fetch('/api/history/page?pageNum=1&pageSize=20').then(r => r.json());
        renderHistoryList(response.data);
        
        hideLoading();
    } catch (error) {
        hideLoading();
        showError('加载历史记录失败: ' + error.message);
    }
}

/**
 * 渲染历史记录列表
 */
function renderHistoryList(records) {
    const container = document.getElementById('historyList');
    
    if (!records || records.length === 0) {
        container.innerHTML = '<div class="empty-state">暂无历史记录</div>';
        return;
    }
    
    let html = '';
    records.forEach(record => {
        const type = record.operationType === 0 ? '换色' : '贴图';
        const typeClass = record.operationType === 0 ? 'recolor' : 'texture';
        const details = record.operationType === 0 
            ? `颜色: ${record.colorName}`
            : `位置: ${record.positionName}`;
        const createTime = new Date(record.createTime).toLocaleString('zh-CN');
        
        html += `
            <div class="history-item">
                <img src="${record.resultImage}" alt="缩略图" class="history-thumbnail" onclick="showImageModal('${record.resultImage}')">
                <div class="history-content">
                    <div class="history-type ${typeClass}">${type}</div>
                    <div style="font-weight: bold; margin-bottom: 5px;">${details}</div>
                    <div class="history-info">
                        <div class="history-info-item">
                            <span>时间: ${createTime}</span>
                        </div>
                    </div>
                </div>
                <div class="history-actions">
                    <button onclick="downloadImage('${record.resultImage}', '${type}')">下载</button>
                    <button onclick="deleteHistory(${record.id})">删除</button>
                </div>
            </div>
        `;
    });
    
    container.innerHTML = html;
}

/**
 * 下载历史记录
 */
async function downloadAllHistory() {
    try {
        showLoading('正在下载...');
        
        const response = await fetch('/api/history/page?pageNum=1&pageSize=1000').then(r => r.json());
        const records = response.data;
        
        // 构建 CSV
        let csv = '\u7c7b型,\u8be6情,\u53d6得时间,\u7ed3果\n';
        records.forEach(record => {
            const type = record.operationType === 0 ? '换色' : '贴图';
            const details = record.operationType === 0 
                ? record.colorName
                : record.positionName;
            const time = new Date(record.createTime).toLocaleString('zh-CN');
            csv += `${type},${details},${time},${record.resultImage}\n`;
        });
        
        // 下载 CSV
        const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `历史记录_${new Date().getTime()}.csv`;
        link.click();
        
        hideLoading();
        showSuccess('下载成功');
    } catch (error) {
        hideLoading();
        showError('下载失败: ' + error.message);
    }
}

/**
 * 下载单个图片
 */
function downloadImage(imageUrl, name) {
    const link = document.createElement('a');
    link.href = imageUrl;
    link.download = `${name}_${new Date().getTime()}.jpg`;
    link.click();
}

/**
 * 是否清空历史
 */
function confirmClearHistory() {
    if (confirm('确定要清空所有历史记录吗?此操作无法撤销。')) {
        clearAllHistory();
    }
}

/**
 * 清空历史记录
 */
async function clearAllHistory() {
    try {
        showLoading('正在清空...');
        
        const response = await fetch('/api/history/clear-all', {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('auth_token')
            }
        });
        
        if (response.ok) {
            hideLoading();
            showSuccess('清空成功');
            await loadUserHistory();
        } else {
            hideLoading();
            showError('清空失败');
        }
    } catch (error) {
        hideLoading();
        showError('清空失败: ' + error.message);
    }
}

/**
 * 削除历史记录
 */
async function deleteHistory(id) {
    if (!confirm('确定要削除此记录吗?')) {
        return;
    }
    
    try {
        showLoading('正在削除...');
        
        const response = await fetch(`/api/history/${id}`, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('auth_token')
            }
        });
        
        if (response.ok) {
            hideLoading();
            showSuccess('削除成功');
            await loadUserHistory();
        } else {
            hideLoading();
            showError('削除失败');
        }
    } catch (error) {
        hideLoading();
        showError('削除失败: ' + error.message);
    }
}

/**
 * 显示图片模态框
 */
function showImageModal(imageUrl) {
    const modal = document.createElement('div');
    modal.className = 'image-modal show';
    modal.innerHTML = `
        <div class="modal-content">
            <button class="modal-close" onclick="this.parentElement.parentElement.remove()">×</button>
            <img src="${imageUrl}" alt="图片" class="modal-image">
        </div>
    `;
    document.body.appendChild(modal);
}

// 页面加载完成后初始化应用
document.addEventListener('DOMContentLoaded', () => {
    initApp();
});
