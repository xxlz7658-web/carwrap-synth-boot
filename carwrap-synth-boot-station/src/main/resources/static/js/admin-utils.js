// 管理后台 工具函数

function showLoading(message = '加载中...') {
    const spinner = document.getElementById('loadingSpinner');
    spinner.style.display = 'flex';
}

function hideLoading() {
    const spinner = document.getElementById('loadingSpinner');
    spinner.style.display = 'none';
}

function showToast(message, type = 'success', duration = 3000) {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast show ${type}`;
    
    setTimeout(() => {
        toast.classList.remove('show');
    }, duration);
}

function showSuccess(message) {
    showToast(message, 'success');
}

function showError(message) {
    showToast(message, 'error');
}

function showWarning(message) {
    showToast(message, 'warning');
}

function showInfo(message) {
    showToast(message, 'info');
}

function formatDate(date) {
    if (typeof date === 'string') {
        date = new Date(date);
    }
    
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    
    return `${year}-${month}-${day} ${hours}:${minutes}`;
}

function getStatusBadgeClass(status) {
    switch (status) {
        case 0:
        case '0':
            return 'disabled';
        case 1:
        case '1':
            return 'enabled';
        case 2:
        case '2':
            return 'failed';
        default:
            return 'processing';
    }
}

function getStatusText(status) {
    switch (status) {
        case 0:
        case '0':
            return '禁用';
        case 1:
        case '1':
            return '启用';
        case 2:
        case '2':
            return '失败';
        default:
            return '处理中';
    }
}

function getVideoStatusBadgeClass(status) {
    switch (status) {
        case 0:
        case '0':
            return 'processing';
        case 1:
        case '1':
            return 'success';
        case 2:
        case '2':
            return 'failed';
        default:
            return '';
    }
}

function getVideoStatusText(status) {
    switch (status) {
        case 0:
        case '0':
            return '处理中';
        case 1:
        case '1':
            return '成功';
        case 2:
        case '2':
            return '失败';
        default:
            return '未知';
    }
}

function openModal() {
    const modal = document.getElementById('modal');
    modal.classList.add('show');
}

function closeModal() {
    const modal = document.getElementById('modal');
    modal.classList.remove('show');
    document.getElementById('modalBody').innerHTML = '';
}

function renderPagination(containerId, page, totalPages, callback) {
    const container = document.getElementById(containerId);
    container.innerHTML = '';
    
    // 上一页
    const prevBtn = document.createElement('button');
    prevBtn.textContent = '上一页';
    prevBtn.disabled = page <= 1;
    prevBtn.onclick = () => callback(page - 1);
    container.appendChild(prevBtn);
    
    // 页码
    for (let i = Math.max(1, page - 2); i <= Math.min(totalPages, page + 2); i++) {
        const btn = document.createElement('button');
        btn.textContent = i;
        if (i === page) {
            btn.classList.add('active');
        }
        btn.onclick = () => callback(i);
        container.appendChild(btn);
    }
    
    // 下一页
    const nextBtn = document.createElement('button');
    nextBtn.textContent = '下一页';
    nextBtn.disabled = page >= totalPages;
    nextBtn.onclick = () => callback(page + 1);
    container.appendChild(nextBtn);
}

function validateForm(data, rules) {
    const errors = {};
    
    for (const field in rules) {
        const value = data[field];
        const rule = rules[field];
        
        if (rule.required && !value) {
            errors[field] = rule.message || `${field} 不能为空`;
        } else if (rule.pattern && !rule.pattern.test(value)) {
            errors[field] = rule.message || `${field} 格式不正确`;
        }
    }
    
    return errors;
}

// 导出
export {
    showLoading,
    hideLoading,
    showToast,
    showSuccess,
    showError,
    showWarning,
    showInfo,
    formatDate,
    getStatusBadgeClass,
    getStatusText,
    getVideoStatusBadgeClass,
    getVideoStatusText,
    openModal,
    closeModal,
    renderPagination,
    validateForm
};
