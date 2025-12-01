// 工具函数库

/**
 * 显示加载动画
 */
function showLoading(message = '处理中...') {
    const loadingSpinner = document.getElementById('loadingSpinner');
    const loadingText = document.getElementById('loadingText');
    loadingText.textContent = message;
    loadingSpinner.style.display = 'flex';
}

/**
 * 隐藏加载动画
 */
function hideLoading() {
    const loadingSpinner = document.getElementById('loadingSpinner');
    loadingSpinner.style.display = 'none';
}

/**
 * 显示提示信息
 */
function showToast(message, type = 'success', duration = 3000) {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast show ${type}`;
    
    setTimeout(() => {
        toast.classList.remove('show');
    }, duration);
}

/**
 * 显示成功信息
 */
function showSuccess(message) {
    showToast(message, 'success');
}

/**
 * 显示错误信息
 */
function showError(message) {
    showToast(message, 'error');
}

/**
 * 显示警告信息
 */
function showWarning(message) {
    showToast(message, 'warning');
}

/**
 * 显示提示信息
 */
function showInfo(message) {
    showToast(message, 'info');
}

/**
 * 格式化日期
 */
function formatDate(date) {
    if (typeof date === 'string') {
        date = new Date(date);
    }
    
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');
    
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

/**
 * 格式化日期（简化版）
 */
function formatDateSimple(date) {
    if (typeof date === 'string') {
        date = new Date(date);
    }
    
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    
    return `${year}-${month}-${day}`;
}

/**
 * 相对时间（如 "2小时前"）
 */
function formatRelativeTime(date) {
    if (typeof date === 'string') {
        date = new Date(date);
    }
    
    const now = new Date();
    const diffMs = now - date;
    const diffSeconds = Math.floor(diffMs / 1000);
    const diffMinutes = Math.floor(diffSeconds / 60);
    const diffHours = Math.floor(diffMinutes / 60);
    const diffDays = Math.floor(diffHours / 24);
    
    if (diffSeconds < 60) {
        return '刚刚';
    } else if (diffMinutes < 60) {
        return `${diffMinutes}分钟前`;
    } else if (diffHours < 24) {
        return `${diffHours}小时前`;
    } else if (diffDays < 7) {
        return `${diffDays}天前`;
    } else {
        return formatDateSimple(date);
    }
}

/**
 * 验证邮箱
 */
function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

/**
 * 验证手机号
 */
function isValidPhone(phone) {
    const phoneRegex = /^1[3-9]\d{9}$/;
    return phoneRegex.test(phone);
}

/**
 * 验证URL
 */
function isValidUrl(url) {
    try {
        new URL(url);
        return true;
    } catch {
        return false;
    }
}

/**
 * 深拷贝对象
 */
function deepClone(obj) {
    if (obj === null || typeof obj !== 'object') {
        return obj;
    }
    
    if (obj instanceof Date) {
        return new Date(obj.getTime());
    }
    
    if (obj instanceof Array) {
        return obj.map(item => deepClone(item));
    }
    
    if (obj instanceof Object) {
        const clonedObj = {};
        for (const key in obj) {
            if (obj.hasOwnProperty(key)) {
                clonedObj[key] = deepClone(obj[key]);
            }
        }
        return clonedObj;
    }
}

/**
 * 防抖函数
 */
function debounce(func, delay) {
    let timeoutId;
    return function (...args) {
        clearTimeout(timeoutId);
        timeoutId = setTimeout(() => func.apply(this, args), delay);
    };
}

/**
 * 节流函数
 */
function throttle(func, delay) {
    let lastCallTime = 0;
    return function (...args) {
        const now = Date.now();
        if (now - lastCallTime >= delay) {
            func.apply(this, args);
            lastCallTime = now;
        }
    };
}

/**
 * 文件大小格式化
 */
function formatFileSize(bytes) {
    if (bytes === 0) return '0 B';
    const k = 1024;
    const sizes = ['B', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return Math.round((bytes / Math.pow(k, i)) * 100) / 100 + ' ' + sizes[i];
}

/**
 * 生成随机 ID
 */
function generateId() {
    return 'id_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
}

/**
 * 查询参数解析
 */
function getQueryParams() {
    const params = {};
    const queryString = window.location.search.substring(1);
    const pairs = queryString.split('&');
    
    pairs.forEach(pair => {
        const [key, value] = pair.split('=');
        if (key) {
            params[decodeURIComponent(key)] = decodeURIComponent(value || '');
        }
    });
    
    return params;
}

/**
 * 获取特定查询参数
 */
function getQueryParam(key) {
    return getQueryParams()[key];
}

/**
 * 导出 CSV
 */
function exportToCSV(data, filename = 'export.csv') {
    const csvContent = data;
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    link.setAttribute('href', url);
    link.setAttribute('download', filename);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}

/**
 * 判断是否是移动设备
 */
function isMobile() {
    return /iPhone|iPad|iPod|Android/i.test(navigator.userAgent);
}

/**
 * 判断是否是微信
 */
function isWeChat() {
    return /MicroMessenger/i.test(navigator.userAgent);
}

/**
 * 延迟执行（Promise）
 */
function delay(ms) {
    return new Promise(resolve => setTimeout(resolve, ms));
}

/**
 * 重试函数
 */
async function retry(func, maxRetries = 3, delayMs = 1000) {
    for (let i = 0; i < maxRetries; i++) {
        try {
            return await func();
        } catch (error) {
            if (i === maxRetries - 1) {
                throw error;
            }
            await delay(delayMs);
        }
    }
}

/**
 * 处理 API 错误
 */
function handleApiError(error) {
    console.error('API 错误:', error);
    
    if (error.response) {
        // 服务器响应了错误状态码
        const status = error.response.status;
        if (status === 401) {
            showError('登录已过期，请重新登录');
            redirectToLogin();
        } else if (status === 403) {
            showError('您没有权限访问此资源');
        } else if (status === 404) {
            showError('请求的资源不存在');
        } else if (status === 500) {
            showError('服务器内部错误，请稍后重试');
        } else {
            showError(error.response.data?.message || '请求失败');
        }
    } else if (error.request) {
        // 请求已发出，但没有收到响应
        showError('网络连接失败，请检查网络');
    } else {
        // 其他错误
        showError(error.message || '发生未知错误');
    }
}

/**
 * 重定向到登录页面
 */
function redirectToLogin() {
    setTimeout(() => {
        window.location.href = '/login.html';
    }, 2000);
}

/**
 * 验证表单
 */
function validateForm(formData, rules) {
    const errors = {};
    
    for (const field in rules) {
        const value = formData[field];
        const rule = rules[field];
        
        if (rule.required && !value) {
            errors[field] = rule.message || `${field} 不能为空`;
        } else if (rule.pattern && !rule.pattern.test(value)) {
            errors[field] = rule.message || `${field} 格式不正确`;
        } else if (rule.minLength && value.length < rule.minLength) {
            errors[field] = rule.message || `${field} 长度不能少于 ${rule.minLength}`;
        } else if (rule.maxLength && value.length > rule.maxLength) {
            errors[field] = rule.message || `${field} 长度不能超过 ${rule.maxLength}`;
        }
    }
    
    return errors;
}

/**
 * 显示表单验证错误
 */
function showFormErrors(errors) {
    for (const field in errors) {
        const input = document.querySelector(`[name="${field}"]`);
        if (input) {
            input.style.borderColor = '#ef4444';
            input.title = errors[field];
        }
    }
}

/**
 * 清除表单验证错误
 */
function clearFormErrors() {
    const inputs = document.querySelectorAll('input, textarea, select');
    inputs.forEach(input => {
        input.style.borderColor = '';
        input.title = '';
    });
}

// 导出所有工具函数
window.AppUtils = {
    showLoading,
    hideLoading,
    showToast,
    showSuccess,
    showError,
    showWarning,
    showInfo,
    formatDate,
    formatDateSimple,
    formatRelativeTime,
    isValidEmail,
    isValidPhone,
    isValidUrl,
    deepClone,
    debounce,
    throttle,
    formatFileSize,
    generateId,
    getQueryParams,
    getQueryParam,
    exportToCSV,
    isMobile,
    isWeChat,
    delay,
    retry,
    handleApiError,
    redirectToLogin,
    validateForm,
    showFormErrors,
    clearFormErrors
};
