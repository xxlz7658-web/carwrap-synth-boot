// 管理后台 API 服务
class AdminHttpClient {
    constructor(config) {
        this.config = config;
    }

    getHeaders(contentType = 'application/json') {
        const headers = {
            'Content-Type': contentType,
            'Accept': 'application/json'
        };

        const token = localStorage.getItem('admin_token');
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        return headers;
    }

    async handleResponse(response) {
        const data = await response.json();
        
        if (!response.ok) {
            throw new Error(data.message || `HTTP Error: ${response.status}`);
        }

        if (data.code !== 0 && data.code !== 200) {
            throw new Error(data.message || '请求失败');
        }

        return data.data || data;
    }

    async get(url) {
        const response = await fetch(url, {
            method: 'GET',
            headers: this.getHeaders(),
            timeout: this.config.timeout
        });
        return this.handleResponse(response);
    }

    async post(url, data) {
        const response = await fetch(url, {
            method: 'POST',
            headers: this.getHeaders('application/json'),
            body: JSON.stringify(data),
            timeout: this.config.timeout
        });
        return this.handleResponse(response);
    }

    async put(url, data) {
        const response = await fetch(url, {
            method: 'PUT',
            headers: this.getHeaders('application/json'),
            body: JSON.stringify(data),
            timeout: this.config.timeout
        });
        return this.handleResponse(response);
    }

    async delete(url) {
        const response = await fetch(url, {
            method: 'DELETE',
            headers: this.getHeaders(),
            timeout: this.config.timeout
        });
        return this.handleResponse(response);
    }
}

const adminHttp = new AdminHttpClient(ADMIN_API_CONFIG);

// 管理后台 API 服务
class AdminApiService {
    // ==================== 颜色管理 ====================

    static async getColorList(page = 1, size = 10, keyword = '', status = null) {
        let url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.color.list)
            + `?page=${page}&size=${size}`;
        if (keyword) url += `&keyword=${encodeURIComponent(keyword)}`;
        if (status !== null) url += `&status=${status}`;
        return adminHttp.get(url);
    }

    static async getAllColors() {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.color.all);
        return adminHttp.get(url);
    }

    static async getColorDetail(id) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.color.detail.replace('{id}', id));
        return adminHttp.get(url);
    }

    static async saveColor(data) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.color.save);
        return adminHttp.post(url, data);
    }

    static async deleteColor(id) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.color.delete.replace('{id}', id));
        return adminHttp.delete(url);
    }

    static async updateColorStatus(id, status) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.color.status.replace('{id}', id))
            + `?status=${status}`;
        return adminHttp.put(url, {});
    }

    static async updateColorHot(id, isHot) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.color.hot.replace('{id}', id))
            + `?isHot=${isHot}`;
        return adminHttp.put(url, {});
    }

    // ==================== 位置管理 ====================

    static async getPositionList(page = 1, size = 10, keyword = '', status = null) {
        let url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.position.list)
            + `?page=${page}&size=${size}`;
        if (keyword) url += `&keyword=${encodeURIComponent(keyword)}`;
        if (status !== null) url += `&status=${status}`;
        return adminHttp.get(url);
    }

    static async getAllPositions() {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.position.all);
        return adminHttp.get(url);
    }

    static async getPositionDetail(id) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.position.detail.replace('{id}', id));
        return adminHttp.get(url);
    }

    static async savePosition(data) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.position.save);
        return adminHttp.post(url, data);
    }

    static async deletePosition(id) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.position.delete.replace('{id}', id));
        return adminHttp.delete(url);
    }

    static async updatePositionStatus(id, status) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.position.status.replace('{id}', id))
            + `?status=${status}`;
        return adminHttp.put(url, {});
    }

    static async updatePositionHot(id, isHot) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.position.hot.replace('{id}', id))
            + `?isHot=${isHot}`;
        return adminHttp.put(url, {});
    }

    // ==================== 视频模板管理 ====================

    static async getPromptList(page = 1, size = 10, keyword = '', status = null) {
        let url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.prompt.list)
            + `?page=${page}&size=${size}`;
        if (keyword) url += `&keyword=${encodeURIComponent(keyword)}`;
        if (status !== null) url += `&status=${status}`;
        return adminHttp.get(url);
    }

    static async getAllPrompts() {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.prompt.all);
        return adminHttp.get(url);
    }

    static async getPromptDetail(id) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.prompt.detail.replace('{id}', id));
        return adminHttp.get(url);
    }

    static async savePrompt(data) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.prompt.save);
        return adminHttp.post(url, data);
    }

    static async deletePrompt(id) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.prompt.delete.replace('{id}', id));
        return adminHttp.delete(url);
    }

    static async updatePromptStatus(id, status) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.prompt.status.replace('{id}', id))
            + `?status=${status}`;
        return adminHttp.put(url, {});
    }

    static async updatePromptHot(id, isHot) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.prompt.hot.replace('{id}', id))
            + `?isHot=${isHot}`;
        return adminHttp.put(url, {});
    }

    static async updatePromptSort(id, sortOrder) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.prompt.sort.replace('{id}', id))
            + `?sortOrder=${sortOrder}`;
        return adminHttp.put(url, {});
    }

    // ==================== 视频生成记录 ====================

    static async getVideoList(page = 1, size = 10, userId = null, promptId = null, status = null) {
        let url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.video.list)
            + `?page=${page}&size=${size}`;
        if (userId) url += `&userId=${userId}`;
        if (promptId) url += `&promptId=${promptId}`;
        if (status !== null && status !== '') url += `&status=${status}`;
        return adminHttp.get(url);
    }

    static async getVideoDetail(id) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.video.detail.replace('{id}', id));
        return adminHttp.get(url);
    }

    static async deleteVideo(id) {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.video.delete.replace('{id}', id));
        return adminHttp.delete(url);
    }

    static async getVideoStatistics() {
        const url = ADMIN_API_CONFIG.getUrl(ADMIN_API_CONFIG.endpoints.video.statistics);
        return adminHttp.get(url);
    }
}

// 导出
export { AdminApiService };
