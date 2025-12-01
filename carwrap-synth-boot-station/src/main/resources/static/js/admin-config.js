// 管理后台 API 配置
const ADMIN_API_CONFIG = {
    // 基础 URL
    baseURL: 'http://localhost:8081/api',
    
    // 接口端点
    endpoints: {
        // 颜色管理
        color: {
            list: '/admin/color/list',
            all: '/admin/color/all',
            detail: '/admin/color/{id}',
            save: '/admin/color/save',
            delete: '/admin/color/{id}',
            batch: '/admin/color/batch',
            status: '/admin/color/status/{id}',
            hot: '/admin/color/hot/{id}'
        },
        // 位置管理
        position: {
            list: '/admin/position/list',
            all: '/admin/position/all',
            detail: '/admin/position/{id}',
            save: '/admin/position/save',
            delete: '/admin/position/{id}',
            batch: '/admin/position/batch',
            status: '/admin/position/status/{id}',
            hot: '/admin/position/hot/{id}'
        },
        // 视频模板管理
        prompt: {
            list: '/admin/video-prompt/list',
            all: '/admin/video-prompt/all',
            detail: '/admin/video-prompt/{id}',
            save: '/admin/video-prompt/save',
            delete: '/admin/video-prompt/{id}',
            batch: '/admin/video-prompt/batch',
            status: '/admin/video-prompt/status/{id}',
            hot: '/admin/video-prompt/hot/{id}',
            sort: '/admin/video-prompt/sort/{id}'
        },
        // 视频生成记录
        video: {
            list: '/admin/video-generation/list',
            detail: '/admin/video-generation/{id}',
            delete: '/admin/video-generation/{id}',
            batch: '/admin/video-generation/batch',
            statistics: '/admin/video-generation/statistics'
        }
    },

    // 请求超时时间
    timeout: 30000,

    // 获取完整 URL
    getUrl: function(endpoint) {
        return this.baseURL + endpoint;
    }
};

// 管理员存储
const AdminStorage = {
    // Token
    setToken: function(token) {
        localStorage.setItem('admin_token', token);
    },

    getToken: function() {
        return localStorage.getItem('admin_token');
    },

    removeToken: function() {
        localStorage.removeItem('admin_token');
    },

    // 管理员信息
    setAdminInfo: function(info) {
        localStorage.setItem('admin_info', JSON.stringify(info));
    },

    getAdminInfo: function() {
        const info = localStorage.getItem('admin_info');
        return info ? JSON.parse(info) : null;
    },

    removeAdminInfo: function() {
        localStorage.removeItem('admin_info');
    }
};

// 导出
export { ADMIN_API_CONFIG, AdminStorage };
