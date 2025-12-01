// API 请求工具类
class HttpClient {
    constructor(config) {
        this.config = config;
    }

    /**
     * 设置请求头
     */
    getHeaders(contentType = 'application/json') {
        const headers = {
            'Content-Type': contentType,
            'Accept': 'application/json'
        };

        const token = localStorage.getItem('auth_token');
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        return headers;
    }

    /**
     * 处理响应
     */
    async handleResponse(response) {
        const data = await response.json();
        
        if (!response.ok) {
            throw new Error(data.message || `HTTP Error: ${response.status}`);
        }

        // 检查业务层响应
        if (data.code !== 0 && data.code !== 200) {
            throw new Error(data.message || '请求失败');
        }

        return data.data || data;
    }

    /**
     * GET 请求
     */
    async get(url, options = {}) {
        const response = await fetch(url, {
            method: 'GET',
            headers: this.getHeaders(),
            ...options,
            timeout: this.config.timeout
        });

        return this.handleResponse(response);
    }

    /**
     * POST 请求
     */
    async post(url, data, options = {}) {
        const response = await fetch(url, {
            method: 'POST',
            headers: this.getHeaders('application/json'),
            body: JSON.stringify(data),
            ...options,
            timeout: this.config.timeout
        });

        return this.handleResponse(response);
    }

    /**
     * POST 请求 - FormData（用于文件上传）
     */
    async postFormData(url, formData, options = {}) {
        const headers = this.getHeaders();
        delete headers['Content-Type'];
        const response = await fetch(url, {
            method: 'POST',
            headers,
            body: formData,
            ...options,
            timeout: this.config.timeout
        });

        return this.handleResponse(response);
    }

    /**
     * PUT 请求
     */
    async put(url, data, options = {}) {
        const response = await fetch(url, {
            method: 'PUT',
            headers: this.getHeaders('application/json'),
            body: JSON.stringify(data),
            ...options,
            timeout: this.config.timeout
        });

        return this.handleResponse(response);
    }

    /**
     * DELETE 请求
     */
    async delete(url, options = {}) {
        const response = await fetch(url, {
            method: 'DELETE',
            headers: this.getHeaders(),
            ...options,
            timeout: this.config.timeout
        });

        return this.handleResponse(response);
    }
}

// 创建 HTTP 客户端实例
const http = new HttpClient(API_CONFIG);

// API 服务类
class ApiService {
    // ==================== 认证相关 ====================
    
    /**
     * 微信登录
     */
    static async wechatLogin(code, nickname, avatar, gender) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.auth.wechatLogin);
        return http.post(url, { code, nickname, avatar, gender });
    }

    /**
     * 手机号登录
     */
    static async phoneLogin(phone, verifyCode) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.auth.phoneLogin);
        return http.post(url, { phone, verifyCode });
    }

    /**
     * 发送验证码
     */
    static async sendCode(phone) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.auth.sendCode);
        return http.post(url, { phone });
    }

    // ==================== 用户相关 ====================

    /**
     * 获取用户信息
     */
    static async getUserInfo() {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.user.getInfo);
        return http.get(url);
    }

    /**
     * 更新用户信息
     */
    static async updateUserInfo(nickname, avatar, gender) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.user.updateInfo);
        return http.put(url, { nickname, avatar, gender });
    }

    // ==================== 颜色相关 ====================

    /**
     * 获取颜色列表
     */
    static async getColorList(isHot = null) {
        const url = isHot !== null 
            ? API_CONFIG.getUrl(API_CONFIG.endpoints.color.list) + `?isHot=${isHot}`
            : API_CONFIG.getUrl(API_CONFIG.endpoints.color.list);
        return http.get(url);
    }

    /**
     * 获取热门颜色
     */
    static async getHotColors() {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.color.hot);
        return http.get(url);
    }

    /**
     * 获取颜色详情
     */
    static async getColorDetail(id) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.color.detail.replace('{id}', id));
        return http.get(url);
    }

    // ==================== 位置相关 ====================

    /**
     * 获取位置列表
     */
    static async getPositionList(isHot = null) {
        const url = isHot !== null
            ? API_CONFIG.getUrl(API_CONFIG.endpoints.position.list) + `?isHot=${isHot}`
            : API_CONFIG.getUrl(API_CONFIG.endpoints.position.list);
        return http.get(url);
    }

    /**
     * 获取热门位置
     */
    static async getHotPositions() {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.position.hot);
        return http.get(url);
    }

    /**
     * 获取位置详情
     */
    static async getPositionDetail(id) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.position.detail.replace('{id}', id));
        return http.get(url);
    }

    // ==================== 换色相关 ====================

    /**
     * 一键换色（通过颜色 ID）
     */
    static async recolorById(file, colorId) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.car.recolorById);
        const formData = new FormData();
        formData.append('file', file);
        formData.append('colorId', colorId);
        return http.postFormData(url, formData);
    }

    /**
     * 一键换色（通过颜色描述）
     */
    static async recolor(file, color) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.car.recolor);
        const formData = new FormData();
        formData.append('file', file);
        formData.append('color', color);
        return http.postFormData(url, formData);
    }

    /**
     * 应用纹理（通过 ID）
     */
    static async recolorWithTextureById(imageFile, textureFile, colorId, positionId) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.car.recolorWithTextureById);
        const formData = new FormData();
        formData.append('image', imageFile);
        formData.append('texture', textureFile);
        if (colorId) {
            formData.append('colorId', colorId);
        }
        formData.append('positionId', positionId);
        return http.postFormData(url, formData);
    }

    /**
     * 应用纹理（通过描述）
     */
    static async recolorWithTexture(imageFile, textureFile, color, position) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.car.recolorWithTexture);
        const formData = new FormData();
        formData.append('image', imageFile);
        formData.append('texture', textureFile);
        if (color) {
            formData.append('color', color);
        }
        if (position) {
            formData.append('position', position);
        }
        return http.postFormData(url, formData);
    }

    // ==================== 视频相关 ====================

    /**
     * 获取视频模板列表
     */
    static async getVideoPrompts(isHot = null) {
        const url = isHot !== null
            ? API_CONFIG.getUrl(API_CONFIG.endpoints.video.prompts) + `?isHot=${isHot}`
            : API_CONFIG.getUrl(API_CONFIG.endpoints.video.prompts);
        return http.get(url);
    }

    /**
     * 获取热门视频模板
     */
    static async getHotVideoPrompts() {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.video.hotPrompts);
        return http.get(url);
    }

    /**
     * 获取视频模板详情
     */
    static async getVideoPromptDetail(id) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.video.promptDetail.replace('{id}', id));
        return http.get(url);
    }

    /**
     * 生成视频
     */
    static async generateVideo(file, promptId, customPrompt, resolution, duration) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.video.generate);
        const formData = new FormData();
        formData.append('file', file);
        formData.append('promptId', promptId);
        if (customPrompt) {
            formData.append('customPrompt', customPrompt);
        }
        if (resolution) {
            formData.append('resolution', resolution);
        }
        if (duration) {
            formData.append('duration', duration);
        }
        return http.postFormData(url, formData);
    }

    /**
     * 查询视频生成状态
     */
    static async getVideoStatus(id) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.video.status.replace('{id}', id));
        return http.get(url);
    }

    /**
     * 获取视频生成历史
     */
    static async getVideoHistory(page = 1, pageSize = 10) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.video.history) 
            + `?page=${page}&pageSize=${pageSize}`;
        return http.get(url);
    }

    /**
     * 删除视频生成记录
     */
    static async deleteVideo(id) {
        const url = API_CONFIG.getUrl(API_CONFIG.endpoints.video.delete.replace('{id}', id));
        return http.delete(url);
    }
}

// 暴露到全局环境，供非模块化脚本直接使用
window.ApiService = ApiService;
window.HttpClient = HttpClient;
