/**
 * 地理位置工具函数
 * 用于获取用户的真实地理位置信息
 */

// 缓存地理位置信息，避免重复请求
let cachedLocation = null;
let locationPromise = null;

/**
 * 获取用户地理位置信息
 * @returns {Promise<Object>} 包含省市区信息的对象
 */
export async function getUserLocation() {
  // 如果已有缓存，直接返回
  if (cachedLocation) {
    return cachedLocation;
  }

  // 如果正在请求中，返回同一个Promise
  if (locationPromise) {
    return locationPromise;
  }

  locationPromise = new Promise(async (resolve) => {
    try {
      // 方法1: 使用浏览器Geolocation API获取坐标
      const coordinates = await getCoordinates();
      
      if (coordinates) {
        // 使用高德地图逆地理编码API获取地址信息
        const locationInfo = await reverseGeocode(coordinates.latitude, coordinates.longitude);
        cachedLocation = locationInfo;
        resolve(locationInfo);
        return;
      }
    } catch (error) {
      console.warn('获取坐标失败:', error);
    }

    try {
      // 方法2: 使用IP地址获取大概位置
      const ipLocation = await getLocationByIP();
      cachedLocation = ipLocation;
      resolve(ipLocation);
    } catch (error) {
      console.warn('获取IP位置失败:', error);
      // 方法3: 使用默认位置
      cachedLocation = {
        province: '未知',
        city: '未知',
        district: '未知',
        fullLocation: '未知地区'
      };
      resolve(cachedLocation);
    }
  });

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
        enableHighAccuracy: true,
        timeout: 10000,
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
  'yangjiang': '阳江',
  'qingyuan': '清远',
  'chaozhou': '潮州',
  'jieyang': '揭阳',
  'yunfu': '云浮',
  
  'beijing': '北京',
  'shanghai': '上海',
  'tianjin': '天津',
  'chongqing': '重庆',
  'hangzhou': '杭州',
  'nanjing': '南京',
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
    // 使用免费的Nominatim API (OpenStreetMap)
    const response = await fetch(
      `https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lng}&zoom=18&addressdetails=1`,
      {
        headers: {
          'User-Agent': 'HealthPlatform/1.0'
        }
      }
    );
    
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
  } catch (error) {
    console.warn('逆地理编码失败:', error);
    throw error;
  }
}

/**
 * 使用IP地址获取大概位置
 * @returns {Promise<Object>} 地址信息
 */
async function getLocationByIP() {
  try {
    // 使用免费的IP地理位置API
    const response = await fetch('https://ipapi.co/json/');
    
    if (!response.ok) {
      throw new Error('IP位置请求失败');
    }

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
    
    throw new Error('IP位置数据解析失败');
  } catch (error) {
    console.warn('IP位置获取失败:', error);
    throw error;
  }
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
}
