import axios from "axios";
import { ElMessage } from "element-plus";

const request = axios.create({
    baseURL: 'http://localhost:8080/',
    timeout: 30000
});

request.interceptors.request.use(config => {
    config.headers['Content-Type'] = 'application/json;charset=utf-8';
    return config
}, error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
});

request.interceptors.response.use(response => {
    let res = response.data;
    console.log('响应数据:', res)
    if (res.code === '200') {
        return res;
    } else {
        ElMessage.error(res.msg || '操作失败');
        return Promise.reject(res);
    }
}, error => {
    console.error('响应错误:', error)
    let res = error.response;
    if (res) {
        if (res.data.message) {
            ElMessage.error(res.data.message);
        } else {
            ElMessage.error(res.statusText);
        }
    } else {
        ElMessage.error("接口请求异常");
    }
    return Promise.reject(error);
});

export default request;