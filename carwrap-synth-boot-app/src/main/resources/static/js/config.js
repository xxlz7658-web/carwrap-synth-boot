// API 配置
const API_CONFIG = {
    // 基础 URL - 根据环境修改
    baseURL: 'http://localhost:8083/api',
    
    // 接口端点
    endpoints: {
        // 认证相关
        auth: {
            wechatLogin: '/auth/wechat/login',
            phoneLogin: '/auth/phone/login',
            sendCode: '/auth/phone/send-code'
        },
        // 用户相关
        user: {
            getInfo: '/user/info',
            updateInfo: '/user/info'
        },
        // 颜色相关
        color: {
            list: '/color/list',
            hot: '/color/hot',
            detail: '/color/{id}'
        },
        // 位置相关
        position: {
            list: '/position/list',
            hot: '/position/hot',
            detail: '/position/{id}'
        },
        // 换色相关
        car: {
            recolor: '/car/recolor',
            recolorById: '/car/recolor-by-id',
            recolorWithTexture: '/car/recolor-with-texture',
            recolorWithTextureById: '/car/recolor-with-texture-by-id'
        },
        // 视频相关
        video: {
            generate: '/video/generate',
            status: '/video/status/{id}',
            history: '/video/history',
            delete: '/video/{id}',
            prompts: '/video/prompts',
            hotPrompts: '/video/prompts/hot',
            promptDetail: '/video/prompts/{id}'
        }
    },

    // 请求超时时间（毫秒）
    timeout: 30000,

    // 获取完整的 API URL
    getUrl: function(endpoint) {
        return this.baseURL + endpoint;
    }
};

// 仓储管理（本地存储）
const Storage = {
    // Token 相关
    setToken: function(token) {
        localStorage.setItem('auth_token', token);
    },

    getToken: function() {
        return localStorage.getItem('auth_token');
    },

    removeToken: function() {
        localStorage.removeItem('auth_token');
    },

    // 用户信息相关
    setUserInfo: function(userInfo) {
        localStorage.setItem('user_info', JSON.stringify(userInfo));
    },

    getUserInfo: function() {
        const info = localStorage.getItem('user_info');
        return info ? JSON.parse(info) : null;
    },

    removeUserInfo: function() {
        localStorage.removeItem('user_info');
    },

    // 颜色列表缓存
    setColorList: function(colors) {
        localStorage.setItem('color_list', JSON.stringify(colors));
    },

    getColorList: function() {
        const colors = localStorage.getItem('color_list');
        return colors ? JSON.parse(colors) : null;
    },

    // 位置列表缓存
    setPositionList: function(positions) {
        localStorage.setItem('position_list', JSON.stringify(positions));
    },

    getPositionList: function() {
        const positions = localStorage.getItem('position_list');
        return positions ? JSON.parse(positions) : null;
    },

    // 视频模板缓存
    setVideoPrompts: function(prompts) {
        localStorage.setItem('video_prompts', JSON.stringify(prompts));
    },

    getVideoPrompts: function() {
        const prompts = localStorage.getItem('video_prompts');
        return prompts ? JSON.parse(prompts) : null;
    }
};

// 挂载到全局，便于普通 <script> 标签直接访问
window.API_CONFIG = API_CONFIG;
window.Storage = Storage;
