/**
 * 地理位置工具函数
 * 用于获取用户的真实地理位置信息
 * 支持全局缓存到sessionStorage，避免重复获取
 */

import { AMAP_WEB_SERVICE_KEY, TENCENT_MAP_API_KEY } from '@/config/mapConfig';
import { cachedIpLocation } from '@/utils/apiCache';

// 内存缓存地理位置信息，避免重复请求
let cachedLocation = null;
let locationPromise = null;

// sessionStorage的key
const LOCATION_CACHE_KEY = 'userLocationCache';
const LOCATION_CACHE_TIMESTAMP_KEY = 'userLocationCacheTimestamp';
// 缓存有效期：24小时
const CACHE_EXPIRY = 24 * 60 * 60 * 1000;

/**
 * 从sessionStorage加载缓存的位置信息
 */
function loadLocationFromCache() {
  try {
    const cached = sessionStorage.getItem(LOCATION_CACHE_KEY);
    const timestamp = sessionStorage.getItem(LOCATION_CACHE_TIMESTAMP_KEY);
    
    if (cached && timestamp) {
      const age = Date.now() - Number(timestamp);
      if (age < CACHE_EXPIRY) {
        // 缓存有效
        return JSON.parse(cached);
      } else {
        // 缓存过期，清除
        sessionStorage.removeItem(LOCATION_CACHE_KEY);
        sessionStorage.removeItem(LOCATION_CACHE_TIMESTAMP_KEY);
      }
    }
  } catch (error) {
    console.warn('加载位置缓存失败:', error);
  }
  return null;
}

/**
 * 保存位置信息到sessionStorage
 */
function saveLocationToCache(location) {
  try {
    sessionStorage.setItem(LOCATION_CACHE_KEY, JSON.stringify(location));
    sessionStorage.setItem(LOCATION_CACHE_TIMESTAMP_KEY, String(Date.now()));
  } catch (error) {
    console.warn('保存位置缓存失败:', error);
  }
}

/**
 * 获取用户地理位置信息（带超时控制，优先使用IP定位）
 * 优先从sessionStorage缓存读取，如果不存在或过期，则重新获取
 * @returns {Promise<Object>} 包含省市区信息的对象
 */
export async function getUserLocation() {
  // 1. 优先检查内存缓存
  if (cachedLocation) {
    return cachedLocation;
  }

  // 2. 检查sessionStorage缓存
  const cached = loadLocationFromCache();
  if (cached) {
    cachedLocation = cached;
    return cached;
  }

  // 3. 如果正在请求中，返回同一个Promise
  if (locationPromise) {
    return locationPromise;
  }

  // 优先使用IP定位（更快更可靠），总超时3秒
  locationPromise = Promise.race([
    new Promise(async (resolve) => {
      try {
        // 方法1: 优先使用IP地址获取大概位置（最快最可靠）
        const ipLocation = await Promise.race([
          getLocationByIP(),
          new Promise((_, reject) => setTimeout(() => reject(new Error('IP位置获取超时')), 2000))
        ]);
        cachedLocation = ipLocation;
        saveLocationToCache(ipLocation); // 保存到sessionStorage
        resolve(ipLocation);
        return;
      } catch (error) {
        console.warn('获取IP位置失败:', error);
      }

      try {
        // 方法2: 备用方案 - 使用浏览器Geolocation API获取坐标（带超时）
        const coordinates = await Promise.race([
          getCoordinates(),
          new Promise((_, reject) => setTimeout(() => reject(new Error('获取坐标超时')), 2000))
        ]);
        
        if (coordinates) {
          // 使用逆地理编码API获取地址信息（带超时）
          const locationInfo = await Promise.race([
            reverseGeocode(coordinates.latitude, coordinates.longitude),
            new Promise((_, reject) => setTimeout(() => reject(new Error('逆地理编码超时')), 1500))
          ]);
          cachedLocation = locationInfo;
          saveLocationToCache(locationInfo); // 保存到sessionStorage
          resolve(locationInfo);
          return;
        }
      } catch (error) {
        console.warn('获取坐标或逆地理编码失败:', error);
      }

      // 方法3: 使用默认位置
      cachedLocation = {
        province: '未知',
        city: '未知',
        district: '未知',
        fullLocation: '未知地区'
      };
      saveLocationToCache(cachedLocation); // 也保存默认位置，避免重复请求
      resolve(cachedLocation);
    }),
    // 总超时：3秒后强制返回默认值（缩短超时时间）
    new Promise((resolve) => {
      setTimeout(() => {
        if (!cachedLocation) {
          console.warn('地理位置获取总超时，使用默认值');
          cachedLocation = {
            province: '未知',
            city: '未知',
            district: '未知',
            fullLocation: '未知地区'
          };
          saveLocationToCache(cachedLocation); // 保存默认位置
        }
        resolve(cachedLocation);
      }, 3000);
    })
  ]);

  return locationPromise;
}

/**
 * 使用浏览器Geolocation API获取坐标
 * @returns {Promise<Object>} 包含经纬度的对象
 */
function getCoordinates() {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error('浏览器不支持地理位置API'));
      return;
    }

    navigator.geolocation.getCurrentPosition(
      (position) => {
        resolve({
          latitude: position.coords.latitude,
          longitude: position.coords.longitude
        });
      },
      (error) => {
        reject(error);
      },
      {
        enableHighAccuracy: false, // 改为false，加快获取速度
        timeout: 3000, // 减少超时时间到3秒
        maximumAge: 300000 // 5分钟缓存
      }
    );
  });
}

/**
 * 拼音到中文的映射表
 */
const pinyinToChinese = {
  // 省份
  'beijing': '北京',
  'tianjin': '天津',
  'hebei': '河北',
  'shanxi': '山西',
  'neimenggu': '内蒙古',
  'liaoning': '辽宁',
  'jilin': '吉林',
  'heilongjiang': '黑龙江',
  'shanghai': '上海',
  'jiangsu': '江苏',
  'zhejiang': '浙江',
  'anhui': '安徽',
  'fujian': '福建',
  'jiangxi': '江西',
  'shandong': '山东',
  'henan': '河南',
  'hubei': '湖北',
  'hunan': '湖南',
  'guangdong': '广东',
  'guangxi': '广西',
  'hainan': '海南',
  'chongqing': '重庆',
  'sichuan': '四川',
  'guizhou': '贵州',
  'yunnan': '云南',
  'xizang': '西藏',
  'shaanxi': '陕西',
  'gansu': '甘肃',
  'qinghai': '青海',
  'ningxia': '宁夏',
  'xinjiang': '新疆',
  
  // 主要城市
  'guangzhou': '广州',
  'shenzhen': '深圳',
  'dongguan': '东莞',
  'foshan': '佛山',
  'zhongshan': '中山',
  'huizhou': '惠州',
  'jiangmen': '江门',
  'zhaoqing': '肇庆',
  'yangjiang': '阳江',
  'maoming': '茂名',
  'zhuhai': '珠海',
  'shantou': '汕头',
  'shaoguan': '韶关',
  'heyuan': '河源',
  'meizhou': '梅州',
  'shanwei': '汕尾',
  'qingyuan': '清远',
  'chaozhou': '潮州',
  'jieyang': '揭阳',
  'yunfu': '云浮',
  'suzhou': '苏州',
  'wuxi': '无锡',
  'changzhou': '常州',
  'zhengzhou': '郑州',
  'wuhan': '武汉',
  'changsha': '长沙',
  'nanchang': '南昌',
  'hefei': '合肥',
  'fuzhou': '福州',
  'xiamen': '厦门',
  'nanning': '南宁',
  'kunming': '昆明',
  'guiyang': '贵阳',
  'chengdu': '成都',
  'xian': '西安',
  'taiyuan': '太原',
  'shijiazhuang': '石家庄',
  'harbin': '哈尔滨',
  'changchun': '长春',
  'shenyang': '沈阳',
  'dalian': '大连',
  'qingdao': '青岛',
  'jinan': '济南',
  'nanjing': '南京',
  'hangzhou': '杭州',
  'ningbo': '宁波',
  'wenzhou': '温州',
  'jiaxing': '嘉兴',
  'huzhou': '湖州',
  'shaoxing': '绍兴',
  'jinhua': '金华',
  'quzhou': '衢州',
  'zhoushan': '舟山',
  'taizhou': '台州',
  'lishui': '丽水'
};

/**
 * 将拼音地址转换为中文
 * @param {string} pinyinAddress 拼音地址
 * @returns {string} 中文地址
 */
function convertPinyinToChinese(pinyinAddress) {
  if (!pinyinAddress) return '未知地区';
  
  let chineseAddress = pinyinAddress.toLowerCase();
  
  // 替换省份
  for (const [pinyin, chinese] of Object.entries(pinyinToChinese)) {
    chineseAddress = chineseAddress.replace(new RegExp(pinyin, 'gi'), chinese);
  }
  
  // 如果还是拼音，尝试其他常见转换
  const commonMappings = {
    'guangdongguangzhou': '广东广州',
    'beijingbeijing': '北京北京',
    'shanghaishanghai': '上海上海',
    'tianjintianjin': '天津天津',
    'chongqingchongqing': '重庆重庆',
    'jiangsu nanjing': '江苏南京',
    'zhejiang hangzhou': '浙江杭州',
    'shandong qingdao': '山东青岛',
    'hubei wuhan': '湖北武汉',
    'hunan changsha': '湖南长沙',
    'fujian xiamen': '福建厦门',
    'jiangxi nanchang': '江西南昌',
    'anhui hefei': '安徽合肥',
    'henan zhengzhou': '河南郑州',
    'shanxi taiyuan': '山西太原',
    'shaanxi xian': '陕西西安',
    'gansu lanzhou': '甘肃兰州',
    'qinghai xining': '青海西宁',
    'ningxia yinchuan': '宁夏银川',
    'xinjiang urumqi': '新疆乌鲁木齐',
    'xizang lhasa': '西藏拉萨',
    'yunnan kunming': '云南昆明',
    'guizhou guiyang': '贵州贵阳',
    'sichuan chengdu': '四川成都',
    'guangxi nanning': '广西南宁',
    'hainan haikou': '海南海口',
    'heilongjiang harbin': '黑龙江哈尔滨',
    'jilin changchun': '吉林长春',
    'liaoning shenyang': '辽宁沈阳',
    'neimenggu hohhot': '内蒙古呼和浩特',
    'hebei shijiazhuang': '河北石家庄'
  };
  
  for (const [pinyin, chinese] of Object.entries(commonMappings)) {
    if (chineseAddress.includes(pinyin.toLowerCase())) {
      return chinese;
    }
  }
  
  return chineseAddress || '未知地区';
}

/**
 * 使用免费的逆地理编码API获取地址信息
 * @param {number} lat 纬度
 * @param {number} lng 经度
 * @returns {Promise<Object>} 地址信息
 */
async function reverseGeocode(lat, lng) {
  try {
    // 使用免费的Nominatim API (OpenStreetMap)，添加超时控制
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 2000); // 2秒超时
    
    try {
      const response = await fetch(
        `https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lng}&zoom=18&addressdetails=1`,
        {
          headers: {
            'User-Agent': 'HealthPlatform/1.0'
          },
          signal: controller.signal
        }
      );
      
      clearTimeout(timeoutId);
      
      if (!response.ok) {
        throw new Error('逆地理编码请求失败');
      }

      const data = await response.json();
      
      if (data.address) {
        const address = data.address;
        const rawLocation = `${address.state || ''}${address.city || address.town || ''}${address.suburb || ''}`.replace(/未知/g, '');
        const chineseLocation = convertPinyinToChinese(rawLocation);
        
        return {
          province: convertPinyinToChinese(address.state || address.province || ''),
          city: convertPinyinToChinese(address.city || address.town || address.village || ''),
          district: convertPinyinToChinese(address.suburb || address.county || ''),
          fullLocation: chineseLocation || '未知地区'
        };
      }
      
      throw new Error('逆地理编码数据解析失败');
    } catch (fetchError) {
      clearTimeout(timeoutId);
      if (fetchError.name === 'AbortError') {
        throw new Error('逆地理编码请求超时');
      }
      throw fetchError;
    }
  } catch (error) {
    console.warn('逆地理编码失败:', error);
    throw error;
  }
}

/**
 * 使用IP地址获取大概位置（使用多个备用API）
 * @returns {Promise<Object>} 地址信息
 */
async function getLocationByIP() {
  // 尝试多个IP定位API，按优先级排序
  const apis = [
    // API 1: 高德地图IP定位（最准确，支持中国城市级定位）
    async () => {
      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), 2000);
      try {
        // 使用缓存包装器
        const result = await cachedIpLocation(async () => {
          console.log('[位置获取] 发起高德IP定位请求');
          const response = await fetch(`/amap-rest/v3/ip?key=${AMAP_WEB_SERVICE_KEY}&output=json`, {
            signal: controller.signal
          });
          if (!response.ok) throw new Error('请求失败');
          const data = await response.json();
          if (data.status === '1' && data.province) {
            return data;
          }
          throw new Error('数据解析失败');
        });
        
        clearTimeout(timeoutId);
        const province = result.province.replace(/省|市|自治区|特别行政区/g, '') || '未知';
        const city = result.city ? result.city.replace(/市|地区|自治州|盟/g, '') : '未知';
        const district = result.district ? result.district.replace(/区|县|市/g, '') : '未知';
        const fullLocation = `${province}${city}${district !== '未知' ? district : ''}`;
        return {
          province: province,
          city: city,
          district: district,
          fullLocation: fullLocation || '未知地区'
        };
      } catch (e) {
        clearTimeout(timeoutId);
        throw e;
      }
    },
    // API 2: 腾讯位置服务IP定位（备用，也很准确）
    async () => {
      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), 2000);
      try {
        // 腾讯位置服务IP定位API（使用配置的API Key）
        const response = await fetch(`https://apis.map.qq.com/ws/location/v1/ip?key=${TENCENT_MAP_API_KEY}&output=json`, {
          signal: controller.signal
        });
        clearTimeout(timeoutId);
        if (!response.ok) throw new Error('请求失败');
        const data = await response.json();
        if (data.status === 0 && data.result) {
          const result = data.result;
          const adInfo = result.ad_info || {};
          const province = adInfo.province ? adInfo.province.replace(/省|市|自治区|特别行政区/g, '') : '未知';
          const city = adInfo.city ? adInfo.city.replace(/市|地区|自治州|盟/g, '') : '未知';
          const district = adInfo.district ? adInfo.district.replace(/区|县|市/g, '') : '未知';
          const fullLocation = `${province}${city}${district !== '未知' ? district : ''}`;
          return {
            province: province,
            city: city,
            district: district,
            fullLocation: fullLocation || '未知地区'
          };
        }
        throw new Error('数据解析失败');
      } catch (e) {
        clearTimeout(timeoutId);
        throw e;
      }
    },
    // API 3: ip-api.com (备用，中文城市)
    async () => {
      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), 1500);
      try {
        const response = await fetch('http://ip-api.com/json/?lang=zh-CN', {
          signal: controller.signal
        });
        clearTimeout(timeoutId);
        if (!response.ok) throw new Error('请求失败');
        const data = await response.json();
        if (data.status === 'success') {
          const rawLocation = `${data.regionName || ''}${data.city || ''}`;
          return {
            province: data.regionName || '未知',
            city: data.city || '未知',
            district: '未知',
            fullLocation: rawLocation || '未知地区'
          };
        }
        throw new Error('数据解析失败');
      } catch (e) {
        clearTimeout(timeoutId);
        throw e;
      }
    },
    // API 4: ipapi.co (最后备用)
    async () => {
      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), 1500);
      try {
        const response = await fetch('https://ipapi.co/json/', {
          signal: controller.signal
        });
        clearTimeout(timeoutId);
        if (!response.ok) throw new Error('请求失败');
        const data = await response.json();
        if (data.country_code) {
          const rawLocation = `${data.region || ''}${data.city || ''}`;
          const chineseLocation = convertPinyinToChinese(rawLocation);
          return {
            province: convertPinyinToChinese(data.region || ''),
            city: convertPinyinToChinese(data.city || ''),
            district: '未知',
            fullLocation: chineseLocation || '未知地区'
          };
        }
        throw new Error('数据解析失败');
      } catch (e) {
        clearTimeout(timeoutId);
        throw e;
      }
    }
  ];

  // 依次尝试各个API
  for (const api of apis) {
    try {
      const result = await api();
      return result;
    } catch (error) {
      console.warn('IP定位API失败，尝试下一个:', error);
      continue;
    }
  }

  // 所有API都失败，抛出错误
  throw new Error('所有IP定位API都失败');
}

/**
 * 获取简化的位置显示文本
 * @returns {Promise<string>} 位置文本
 */
export async function getLocationText() {
  try {
    const location = await getUserLocation();
    return location.fullLocation || '未知地区';
  } catch (error) {
    console.warn('获取位置文本失败:', error);
    return '未知地区';
  }
}

/**
 * 清除位置缓存（用于测试或重新获取）
 */
export function clearLocationCache() {
  cachedLocation = null;
  locationPromise = null;
  sessionStorage.removeItem(LOCATION_CACHE_KEY);
  sessionStorage.removeItem(LOCATION_CACHE_TIMESTAMP_KEY);
}

/**
 * 初始化位置获取（登录后调用）
 * 异步获取位置并缓存，不阻塞主流程
 */
export function initUserLocation() {
  // 如果已有缓存，直接返回
  if (cachedLocation) {
    return Promise.resolve(cachedLocation);
  }
  
  const cached = loadLocationFromCache();
  if (cached) {
    cachedLocation = cached;
    return Promise.resolve(cached);
  }
  
  // 如果正在请求中，返回同一个Promise
  if (locationPromise) {
    return locationPromise;
  }
  
  // 开始异步获取位置（不等待结果）
  locationPromise = getUserLocation().catch(error => {
    console.warn('初始化位置获取失败:', error);
    return {
      province: '未知',
      city: '未知',
      district: '未知',
      fullLocation: '未知地区'
    };
  }).finally(() => {
    locationPromise = null; // 完成后清除Promise引用
  });
  
  return locationPromise;
}
