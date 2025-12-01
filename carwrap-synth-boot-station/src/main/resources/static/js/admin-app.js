// 管理后台应用主逻辑

let currentPage = 1;
let colorCurrentPage = 1;
let positionCurrentPage = 1;
let templateCurrentPage = 1;
let videoCurrentPage = 1;
let historyCurrentPage = 1;

/**
 * 初始化应用
 */
async function initAdmin() {
    checkAdminAuth();
    await loadDashboard();
    await loadColorList();
}

/**
 * 检查管理员授权
 */
function checkAdminAuth() {
    const token = localStorage.getItem('admin_token');
    if (!token) {
        window.location.href = '/admin-login.html';
    }
}

/**
 * 显示页面
 */
function showPage(pageName) {
    // 隐藏所有页面
    document.querySelectorAll('.page-content').forEach(page => {
        page.classList.remove('active');
    });
    
    // 更新导航
    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.remove('active');
    });
    event.target.closest('.nav-item').classList.add('active');
    
    // 显示指定页面
    const page = document.getElementById(pageName);
    if (page) {
        page.classList.add('active');
    }
    
    // 更新页面标题
    const titles = {
        dashboard: '仪表板',
        colors: '颜色管理',
        positions: '位置管理',
        templates: '视频模板',
        videos: '生成记录'
    };
    document.getElementById('pageTitle').textContent = titles[pageName] || '页面';
    
    // 加载对应的数据
    if (pageName === 'colors') {
        loadColorList();
    } else if (pageName === 'positions') {
        loadPositionList();
    } else if (pageName === 'templates') {
        loadTemplateList();
    } else if (pageName === 'videos') {
        loadVideoList();
    }
}

// ==================== 仪表板 ====================

/**
 * 加载仪表板数据
 */
async function loadDashboard() {
    try {
        showLoading();
        
        // 加载颜色数
        const colors = await AdminApiService.getAllColors();
        document.getElementById('totalColors').textContent = colors.length;
        
        // 加载位置数
        const positions = await AdminApiService.getAllPositions();
        document.getElementById('totalPositions').textContent = positions.length;
        
        // 加载模板数
        const templates = await AdminApiService.getAllPrompts();
        document.getElementById('totalTemplates').textContent = templates.length;
        
        // 加载视频统计
        const stats = await AdminApiService.getVideoStatistics();
        document.getElementById('totalVideos').textContent = stats.totalCount || 0;
        document.getElementById('successVideos').textContent = stats.successCount || 0;
        
        const successRate = stats.totalCount > 0 
            ? ((stats.successCount / stats.totalCount) * 100).toFixed(1) 
            : 0;
        document.getElementById('successRate').textContent = successRate + '%';
        
        hideLoading();
    } catch (error) {
        hideLoading();
        showError('加载仪表板失败：' + error.message);
    }
}

// ==================== 颜色管理 ====================

/**
 * 加载颜色列表
 */
async function loadColorList(page = 1) {
    try {
        showLoading();
        colorCurrentPage = page;
        
        const keyword = document.getElementById('colorKeyword').value;
        const status = document.getElementById('colorStatus').value;
        
        const result = await AdminApiService.getColorList(
            page, 
            10, 
            keyword, 
            status ? parseInt(status) : null
        );
        
        const tbody = document.getElementById('colorsTableBody');
        tbody.innerHTML = '';
        
        if (!result.records || result.records.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="loading">暂无数据</td></tr>';
            hideLoading();
            return;
        }
        
        result.records.forEach(color => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${color.id}</td>
                <td>${color.colorName}</td>
                <td><span style="display:inline-block;width:30px;height:30px;background-color:${color.colorCode};border:1px solid #ccc;border-radius:3px;"></span></td>
                <td>${color.colorDescription}</td>
                <td>${color.isHot === 1 ? '是' : '否'}</td>
                <td><span class="status-badge ${getStatusBadgeClass(color.status)}">${getStatusText(color.status)}</span></td>
                <td>
                    <div class="action-buttons">
                        <button onclick="editColor(${color.id})">编辑</button>
                        <button onclick="deleteColorAction(${color.id})" class="btn-delete">删除</button>
                    </div>
                </td>
            `;
            tbody.appendChild(tr);
        });
        
        // 渲染分页
        const totalPages = Math.ceil(result.total / 10);
        renderPagination('colorPagination', page, totalPages, loadColorList);
        
        hideLoading();
    } catch (error) {
        hideLoading();
        showError('加载颜色列表失败：' + error.message);
    }
}

/**
 * 搜索颜色
 */
function searchColors() {
    loadColorList(1);
}

/**
 * 过滤颜色
 */
function filterColors() {
    loadColorList(1);
}

/**
 * 显示新增颜色表单
 */
function showAddColorForm() {
    document.getElementById('modalTitle').textContent = '新增颜色';
    document.getElementById('modalBody').innerHTML = `
        <form onsubmit="saveColor(event)">
            <div class="form-group">
                <label>颜色名称</label>
                <input type="text" id="colorName" required>
            </div>
            <div class="form-group">
                <label>颜色代码</label>
                <input type="color" id="colorCode">
            </div>
            <div class="form-group">
                <label>颜色描述</label>
                <textarea id="colorDescription" required></textarea>
            </div>
            <div class="form-group">
                <label><input type="checkbox" id="colorIsHot"> 是否热门</label>
            </div>
            <div class="form-group">
                <label><input type="checkbox" id="colorStatus" checked> 启用</label>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-submit">保存</button>
                <button type="button" class="btn-cancel" onclick="closeModal()">取消</button>
            </div>
        </form>
    `;
    openModal();
}

/**
 * 编辑颜色
 */
async function editColor(id) {
    try {
        const color = await AdminApiService.getColorDetail(id);
        document.getElementById('modalTitle').textContent = '编辑颜色';
        document.getElementById('modalBody').innerHTML = `
            <form onsubmit="saveColor(event, ${id})">
                <div class="form-group">
                    <label>颜色名称</label>
                    <input type="text" id="colorName" value="${color.colorName}" required>
                </div>
                <div class="form-group">
                    <label>颜色代码</label>
                    <input type="color" id="colorCode" value="${color.colorCode || '#000000'}">
                </div>
                <div class="form-group">
                    <label>颜色描述</label>
                    <textarea id="colorDescription" required>${color.colorDescription}</textarea>
                </div>
                <div class="form-group">
                    <label><input type="checkbox" id="colorIsHot" ${color.isHot === 1 ? 'checked' : ''}> 是否热门</label>
                </div>
                <div class="form-group">
                    <label><input type="checkbox" id="colorStatus" ${color.status === 1 ? 'checked' : ''}> 启用</label>
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn-submit">保存</button>
                    <button type="button" class="btn-cancel" onclick="closeModal()">取消</button>
                </div>
            </form>
        `;
        openModal();
    } catch (error) {
        showError('加载颜色信息失败：' + error.message);
    }
}

/**
 * 保存颜色
 */
async function saveColor(event, id = null) {
    event.preventDefault();
    
    try {
        showLoading();
        
        const data = {
            id: id,
            colorName: document.getElementById('colorName').value,
            colorCode: document.getElementById('colorCode').value,
            colorDescription: document.getElementById('colorDescription').value,
            isHot: document.getElementById('colorIsHot').checked ? 1 : 0,
            status: document.getElementById('colorStatus').checked ? 1 : 0
        };
        
        await AdminApiService.saveColor(data);
        hideLoading();
        closeModal();
        showSuccess(id ? '编辑成功' : '新增成功');
        loadColorList(colorCurrentPage);
    } catch (error) {
        hideLoading();
        showError('保存失败：' + error.message);
    }
}

/**
 * 删除颜色
 */
async function deleteColorAction(id) {
    if (!confirm('确定要删除这个颜色吗？')) {
        return;
    }
    
    try {
        showLoading();
        await AdminApiService.deleteColor(id);
        hideLoading();
        showSuccess('删除成功');
        loadColorList(colorCurrentPage);
    } catch (error) {
        hideLoading();
        showError('删除失败：' + error.message);
    }
}

// ==================== 位置管理 ====================

/**
 * 加载位置列表
 */
async function loadPositionList(page = 1) {
    try {
        showLoading();
        positionCurrentPage = page;
        
        const keyword = document.getElementById('positionKeyword').value;
        const status = document.getElementById('positionStatus').value;
        
        const result = await AdminApiService.getPositionList(
            page, 
            10, 
            keyword, 
            status ? parseInt(status) : null
        );
        
        const tbody = document.getElementById('positionsTableBody');
        tbody.innerHTML = '';
        
        if (!result.records || result.records.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="loading">暂无数据</td></tr>';
            hideLoading();
            return;
        }
        
        result.records.forEach(position => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${position.id}</td>
                <td>${position.positionName}</td>
                <td>${position.positionDescription}</td>
                <td>${position.isHot === 1 ? '是' : '否'}</td>
                <td><span class="status-badge ${getStatusBadgeClass(position.status)}">${getStatusText(position.status)}</span></td>
                <td>
                    <div class="action-buttons">
                        <button onclick="editPosition(${position.id})">编辑</button>
                        <button onclick="deletePositionAction(${position.id})" class="btn-delete">删除</button>
                    </div>
                </td>
            `;
            tbody.appendChild(tr);
        });
        
        const totalPages = Math.ceil(result.total / 10);
        renderPagination('positionPagination', page, totalPages, loadPositionList);
        
        hideLoading();
    } catch (error) {
        hideLoading();
        showError('加载位置列表失败：' + error.message);
    }
}

/**
 * 搜索位置
 */
function searchPositions() {
    loadPositionList(1);
}

/**
 * 过滤位置
 */
function filterPositions() {
    loadPositionList(1);
}

/**
 * 显示新增位置表单
 */
function showAddPositionForm() {
    document.getElementById('modalTitle').textContent = '新增位置';
    document.getElementById('modalBody').innerHTML = `
        <form onsubmit="savePosition(event)">
            <div class="form-group">
                <label>位置名称</label>
                <input type="text" id="positionName" required>
            </div>
            <div class="form-group">
                <label>位置描述</label>
                <textarea id="positionDescription" required></textarea>
            </div>
            <div class="form-group">
                <label>位置边界预设</label>
                <p style="font-size:12px;color:#999;margin-bottom:10px;">标准车辆图片尺寸：1920×1080像素</p>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>X坐标 (X)</label>
                    <input type="number" id="boundsX" value="0" min="0" max="1920" required>
                </div>
                <div class="form-group">
                    <label>Y坐标 (Y)</label>
                    <input type="number" id="boundsY" value="0" min="0" max="1080" required>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>宽度 (Width)</label>
                    <input type="number" id="boundsWidth" value="1920" min="1" max="1920" required>
                </div>
                <div class="form-group">
                    <label>高度 (Height)</label>
                    <input type="number" id="boundsHeight" value="1080" min="1" max="1080" required>
                </div>
            </div>
            <div class="form-group">
                <label>排序序号</label>
                <input type="number" id="positionSortOrder" value="0">
            </div>
            <div class="form-group">
                <label><input type="checkbox" id="positionIsHot"> 是否热门</label>
            </div>
            <div class="form-group">
                <label><input type="checkbox" id="positionStatus" checked> 启用</label>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-submit">保存</button>
                <button type="button" class="btn-cancel" onclick="closeModal()">取消</button>
            </div>
        </form>
    `;
    openModal();
}

/**
 * 编辑位置
 */
async function editPosition(id) {
    try {
        const position = await AdminApiService.getPositionDetail(id);
        document.getElementById('modalTitle').textContent = '编辑位置';
        document.getElementById('modalBody').innerHTML = `
        <form onsubmit="savePosition(event, ${id})">
            <div class="form-group">
                <label>位置名称</label>
                <input type="text" id="positionName" value="${position.positionName}" required>
            </div>
            <div class="form-group">
                <label>位置描述</label>
                <textarea id="positionDescription" required>${position.positionDescription}</textarea>
            </div>
            <div class="form-group">
                <label>位置边界预设</label>
                <p style="font-size:12px;color:#999;margin-bottom:10px;">标准车辆图片尺寸：1920×1080像素</p>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>X坐标 (X)</label>
                    <input type="number" id="boundsX" value="${position.boundsX || 0}" min="0" max="1920" required>
                </div>
                <div class="form-group">
                    <label>Y坐标 (Y)</label>
                    <input type="number" id="boundsY" value="${position.boundsY || 0}" min="0" max="1080" required>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>宽度 (Width)</label>
                    <input type="number" id="boundsWidth" value="${position.boundsWidth || 1920}" min="1" max="1920" required>
                </div>
                <div class="form-group">
                    <label>高度 (Height)</label>
                    <input type="number" id="boundsHeight" value="${position.boundsHeight || 1080}" min="1" max="1080" required>
                </div>
            </div>
            <div class="form-group">
                <label>排序序号</label>
                <input type="number" id="positionSortOrder" value="${position.sortOrder}">
            </div>
            <div class="form-group">
                <label><input type="checkbox" id="positionIsHot" ${position.isHot === 1 ? 'checked' : ''}> 是否热门</label>
            </div>
            <div class="form-group">
                <label><input type="checkbox" id="positionStatus" ${position.status === 1 ? 'checked' : ''}> 启用</label>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-submit">保存</button>
                <button type="button" class="btn-cancel" onclick="closeModal()">取消</button>
            </div>
        </form>
        `;
        openModal();
    } catch (error) {
        showError('加载位置信息失败：' + error.message);
    }
}

/**
 * 保存位置
 */
async function savePosition(event, id = null) {
    event.preventDefault();
    
    try {
        showLoading();
        
        const data = {
            id: id,
            positionName: document.getElementById('positionName').value,
            positionDescription: document.getElementById('positionDescription').value,
            boundsX: parseInt(document.getElementById('boundsX').value),
            boundsY: parseInt(document.getElementById('boundsY').value),
            boundsWidth: parseInt(document.getElementById('boundsWidth').value),
            boundsHeight: parseInt(document.getElementById('boundsHeight').value),
            sortOrder: parseInt(document.getElementById('positionSortOrder').value),
            isHot: document.getElementById('positionIsHot').checked ? 1 : 0,
            status: document.getElementById('positionStatus').checked ? 1 : 0
        };
        
        await AdminApiService.savePosition(data);
        hideLoading();
        closeModal();
        showSuccess(id ? '编辑成功' : '新增成功');
        loadPositionList(positionCurrentPage);
    } catch (error) {
        hideLoading();
        showError('保存失败：' + error.message);
    }
}

/**
 * 删除位置
 */
async function deletePositionAction(id) {
    if (!confirm('确定要删除这个位置吗？')) {
        return;
    }
    
    try {
        showLoading();
        await AdminApiService.deletePosition(id);
        hideLoading();
        showSuccess('删除成功');
        loadPositionList(positionCurrentPage);
    } catch (error) {
        hideLoading();
        showError('删除失败：' + error.message);
    }
}

// ==================== 视频模板管理 ====================

/**
 * 加载模板列表
 */
async function loadTemplateList(page = 1) {
    try {
        showLoading();
        templateCurrentPage = page;
        
        const keyword = document.getElementById('templateKeyword').value;
        const status = document.getElementById('templateStatus').value;
        
        const result = await AdminApiService.getPromptList(
            page, 
            10, 
            keyword, 
            status ? parseInt(status) : null
        );
        
        const tbody = document.getElementById('templatesTableBody');
        tbody.innerHTML = '';
        
        if (!result.records || result.records.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="loading">暂无数据</td></tr>';
            hideLoading();
            return;
        }
        
        result.records.forEach(template => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${template.id}</td>
                <td>${template.promptName}</td>
                <td>${template.prompt}</td>
                <td>${template.isHot === 1 ? '是' : '否'}</td>
                <td>${template.sortOrder}</td>
                <td><span class="status-badge ${getStatusBadgeClass(template.status)}">${getStatusText(template.status)}</span></td>
                <td>
                    <div class="action-buttons">
                        <button onclick="editTemplate(${template.id})">编辑</button>
                        <button onclick="deleteTemplateAction(${template.id})" class="btn-delete">删除</button>
                    </div>
                </td>
            `;
            tbody.appendChild(tr);
        });
        
        const totalPages = Math.ceil(result.total / 10);
        renderPagination('templatePagination', page, totalPages, loadTemplateList);
        
        hideLoading();
    } catch (error) {
        hideLoading();
        showError('加载模板列表失败：' + error.message);
    }
}

/**
 * 搜索模板
 */
function searchTemplates() {
    loadTemplateList(1);
}

/**
 * 过滤模板
 */
function filterTemplates() {
    loadTemplateList(1);
}

/**
 * 显示新增模板表单
 */
function showAddTemplateForm() {
    document.getElementById('modalTitle').textContent = '新增模板';
    document.getElementById('modalBody').innerHTML = `
        <form onsubmit="saveTemplate(event)">
            <div class="form-group">
                <label>模板名称</label>
                <input type="text" id="promptName" required>
            </div>
            <div class="form-group">
                <label>提示词</label>
                <textarea id="prompt" required></textarea>
            </div>
            <div class="form-group">
                <label>模板描述</label>
                <textarea id="promptDescription"></textarea>
            </div>
            <div class="form-group">
                <label>排序序号</label>
                <input type="number" id="sortOrder" value="0">
            </div>
            <div class="form-group">
                <label><input type="checkbox" id="promptIsHot"> 是否热门</label>
            </div>
            <div class="form-group">
                <label><input type="checkbox" id="promptStatus" checked> 启用</label>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-submit">保存</button>
                <button type="button" class="btn-cancel" onclick="closeModal()">取消</button>
            </div>
        </form>
    `;
    openModal();
}

/**
 * 编辑模板
 */
async function editTemplate(id) {
    try {
        const template = await AdminApiService.getPromptDetail(id);
        document.getElementById('modalTitle').textContent = '编辑模板';
        document.getElementById('modalBody').innerHTML = `
            <form onsubmit="saveTemplate(event, ${id})">
                <div class="form-group">
                    <label>模板名称</label>
                    <input type="text" id="promptName" value="${template.promptName}" required>
                </div>
                <div class="form-group">
                    <label>提示词</label>
                    <textarea id="prompt" required>${template.prompt}</textarea>
                </div>
                <div class="form-group">
                    <label>模板描述</label>
                    <textarea id="promptDescription">${template.promptDescription || ''}</textarea>
                </div>
                <div class="form-group">
                    <label>排序序号</label>
                    <input type="number" id="sortOrder" value="${template.sortOrder}">
                </div>
                <div class="form-group">
                    <label><input type="checkbox" id="promptIsHot" ${template.isHot === 1 ? 'checked' : ''}> 是否热门</label>
                </div>
                <div class="form-group">
                    <label><input type="checkbox" id="promptStatus" ${template.status === 1 ? 'checked' : ''}> 启用</label>
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn-submit">保存</button>
                    <button type="button" class="btn-cancel" onclick="closeModal()">取消</button>
                </div>
            </form>
        `;
        openModal();
    } catch (error) {
        showError('加载模板信息失败：' + error.message);
    }
}

/**
 * 保存模板
 */
async function saveTemplate(event, id = null) {
    event.preventDefault();
    
    try {
        showLoading();
        
        const data = {
            id: id,
            promptName: document.getElementById('promptName').value,
            prompt: document.getElementById('prompt').value,
            promptDescription: document.getElementById('promptDescription').value,
            sortOrder: parseInt(document.getElementById('sortOrder').value),
            isHot: document.getElementById('promptIsHot').checked ? 1 : 0,
            status: document.getElementById('promptStatus').checked ? 1 : 0
        };
        
        await AdminApiService.savePrompt(data);
        hideLoading();
        closeModal();
        showSuccess(id ? '编辑成功' : '新增成功');
        loadTemplateList(templateCurrentPage);
    } catch (error) {
        hideLoading();
        showError('保存失败：' + error.message);
    }
}

/**
 * 删除模板
 */
async function deleteTemplateAction(id) {
    if (!confirm('确定要删除这个模板吗？')) {
        return;
    }
    
    try {
        showLoading();
        await AdminApiService.deletePrompt(id);
        hideLoading();
        showSuccess('删除成功');
        loadTemplateList(templateCurrentPage);
    } catch (error) {
        hideLoading();
        showError('删除失败：' + error.message);
    }
}

// ==================== 视频生成记录 ====================

/**
 * 加载视频列表
 */
async function loadVideoList(page = 1) {
    try {
        showLoading();
        videoCurrentPage = page;
        
        const userId = document.getElementById('videoUserId').value;
        const status = document.getElementById('videoStatus').value;
        
        const result = await AdminApiService.getVideoList(
            page,
            10,
            userId ? parseInt(userId) : null,
            null,
            status ? parseInt(status) : null
        );
        
        const tbody = document.getElementById('videosTableBody');
        tbody.innerHTML = '';
        
        if (!result.records || result.records.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="loading">暂无数据</td></tr>';
            hideLoading();
            return;
        }
        
        result.records.forEach(video => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${video.id}</td>
                <td>${video.userId}</td>
                <td>${video.templateName}</td>
                <td><span class="status-badge ${getVideoStatusBadgeClass(video.status)}">${getVideoStatusText(video.status)}</span></td>
                <td>${formatDate(video.createTime)}</td>
                <td>
                    <div class="action-buttons">
                        <button onclick="deleteVideoAction(${video.id})" class="btn-delete">删除</button>
                    </div>
                </td>
            `;
            tbody.appendChild(tr);
        });
        
        const totalPages = Math.ceil(result.total / 10);
        renderPagination('videoPagination', page, totalPages, loadVideoList);
        
        hideLoading();
    } catch (error) {
        hideLoading();
        showError('加载视频列表失败：' + error.message);
    }
}

/**
 * 过滤视频
 */
function filterVideos() {
    loadVideoList(1);
}

/**
 * 删除视频
 */
async function deleteVideoAction(id) {
    if (!confirm('确定要删除这条记录吗？')) {
        return;
    }
    
    try {
        showLoading();
        await AdminApiService.deleteVideo(id);
        hideLoading();
        showSuccess('删除成功');
        loadVideoList(videoCurrentPage);
    } catch (error) {
        hideLoading();
        showError('删除失败：' + error.message);
    }
}

// ==================== 其他功能 ====================

/**
 * 登出
 */
function logout() {
    if (confirm('确定要登出吗？')) {
        localStorage.removeItem('admin_token');
        localStorage.removeItem('admin_info');
        window.location.href = '/admin-login.html';
    }
}

// ==================== 历史记录管理 ====================

/**
 * 加载历史记录
 */
async function loadHistoryRecords(page = 1) {
    try {
        showLoading();
        historyCurrentPage = page;
        
        const operationType = document.getElementById('historyType').value;
        const result = await fetch(`/api/admin/history/all?pageNum=${page}&pageSize=10&operationType=${operationType || ''}`)
            .then(r => r.json())
            .then(r => r.data);
        
        // 渲染表格
        const tbody = document.getElementById('historyTableBody');
        tbody.innerHTML = '';
        
        if (!result.data || result.data.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="loading">暂无数据</td></tr>';
            hideLoading();
            return;
        }
        
        result.data.forEach(record => {
            const typeText = record.operationType === 0 ? '换色' : '贴图';
            const details = record.operationType === 0 ? record.colorName : record.positionName;
            const createTime = new Date(record.createTime).toLocaleString('zh-CN');
            
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${record.id}</td>
                <td>${record.userId}</td>
                <td>${typeText}</td>
                <td>${details}</td>
                <td><img src="${record.resultImage}" style="width:50px;height:50px;object-fit:cover;cursor:pointer;" onclick="window.open('${record.resultImage}')"></td>
                <td>${createTime}</td>
                <td>
                    <div class="action-buttons">
                        <button onclick="deleteHistoryRecord(${record.id})" class="btn-delete">删除</button>
                    </div>
                </td>
            `;
            tbody.appendChild(tr);
        });
        
        // 渲染分页
        const totalPages = Math.ceil(result.total / 10);
        renderPagination('historyPagination', page, totalPages, loadHistoryRecords);
        
        // 更新统计信息
        document.getElementById('historyTotal').textContent = result.total;
        document.getElementById('historyRecolor').textContent = await fetch('/api/admin/history/stats').then(r => r.json()).then(r => r.data.recolorCount || 0);
        document.getElementById('historyTexture').textContent = await fetch('/api/admin/history/stats').then(r => r.json()).then(r => r.data.textureCount || 0);
        
        hideLoading();
    } catch (error) {
        hideLoading();
        showError('加载历史记录失败：' + error.message);
    }
}

/**
 * 销毁历史记录
 */
async function deleteHistoryRecord(id) {
    if (!confirm('确定要删除此记录吗?')) {
        return;
    }
    
    try {
        showLoading();
        await fetch(`/api/admin/history/${id}`, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('admin_token')
            }
        });
        hideLoading();
        showSuccess('删除成功');
        loadHistoryRecords(historyCurrentPage);
    } catch (error) {
        hideLoading();
        showError('删除失败：' + error.message);
    }
}

/**
 * 搜索历史
 */
function searchHistory() {
    loadHistoryRecords(1);
}

/**
 * 导出历史记录
 */
async function exportHistory() {
    try {
        showLoading();
        const result = await fetch('/api/admin/history/all?pageNum=1&pageSize=10000').then(r => r.json()).then(r => r.data);
        
        let csv = '记录ID,用户ID,类型,详情,时间\n';
        result.data.forEach(record => {
            const typeText = record.operationType === 0 ? '换色' : '贴图';
            const details = record.operationType === 0 ? record.colorName : record.positionName;
            const createTime = new Date(record.createTime).toLocaleString('zh-CN');
            csv += `${record.id},${record.userId},${typeText},${details},${createTime}\n`;
        });
        
        const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `历史记录_${new Date().getTime()}.csv`;
        link.click();
        
        hideLoading();
        showSuccess('导出成功');
    } catch (error) {
        hideLoading();
        showError('导出失败：' + error.message);
    }
}

/**
 * 确认清空整个历史
 */
function confirmClearAllHistory() {
    if (confirm('确定要清空所有历史记录吗?此操作无法撤销。')) {
        clearAllHistory();
    }
}

/**
 * 清空整个历史
 */
async function clearAllHistory() {
    try {
        showLoading();
        await fetch('/api/admin/history/clear-all', {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('admin_token')
            }
        });
        hideLoading();
        showSuccess('清空成功');
        loadHistoryRecords(1);
    } catch (error) {
        hideLoading();
        showError('清空失败：' + error.message);
    }
}

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', () => {
    initAdmin();
});
