// src/constants/edamamLabels.js
export const edamamLabels = {
    // 活动水平（基本信息）
    activityLevels: [
        { label: '轻度', value: 'light' },
        { label: '中度', value: 'moderate' },
        { label: '重度', value: 'active' }
    ],

    // 过敏警示（caution）：中文展示，值为Edamam英文标识
    cautions: [
        { label: '无鱼', value: 'Fish-Free' },
        { label: '无麸质', value: 'Gluten-Free' },
        { label: '不含乳制品', value: 'Dairy-Free' },
        { label: '无蛋', value: 'Egg-Free' },
        { label: '不含坚果', value: 'Nut-Free' },
        { label: '不含贝类', value: 'Shellfish-Free' },
        { label: '不含大豆', value: 'Soy-Free' },
        { label: '不含小麦', value: 'Wheat-Free' }
    ],

    // 饮食标签（diet）：中文展示，值为Edamam英文标识（注意：Meal Planner API要求全小写）
    diets: [
        { label: '低脂', value: 'low-fat' },
        { label: '高蛋白', value: 'high-protein' },
        { label: '低碳水', value: 'low-carb' },
        { label: '低钠', value: 'low-sodium' },
        { label: '高纤维', value: 'high-fiber' },
        { label: '均衡', value: 'balanced' }
    ],

    // 健康标签（health）：中文展示，值为Edamam英文标识
    healthLabels: [
        { label: '素食', value: 'vegetarian' },
        { label: '纯素食', value: 'vegan' },
        { label: '无麸质', value: 'gluten-free' },
        { label: '无花生', value: 'peanut-free' },
        { label: '无树坚果', value: 'tree-nut-free' },
        { label: '无大豆', value: 'soy-free' },
        { label: '无鱼', value: 'fish-free' },
        { label: '无贝类', value: 'shellfish-free' },
        { label: '无蛋', value: 'egg-free' },
        { label: '无乳制品', value: 'dairy-free' },
        { label: '无酒精', value: 'alcohol-free' },
        { label: '无猪肉', value: 'pork-free' },
        { label: '无红肉', value: 'red-meat-free' },
        { label: '无加工肉', value: 'crustacean-free' },
        { label: '无芝麻', value: 'sesame-free' },
        { label: '无小麦', value: 'wheat-free' }
    ],

    // 营养素筛选（fit参数）：中文展示，值为Edamam营养代码，附带单位
    nutrientFilters: [
        { label: '卡路里', value: 'ENERC_KCAL', unit: 'kcal' },
        { label: '蛋白质', value: 'PROCNT', unit: '克' },
        { label: '脂肪', value: 'FAT', unit: '克' },
        { label: '饱和脂肪', value: 'FASAT', unit: '克' },
        { label: '不饱和脂肪', value: 'FAPU', unit: '克' },
        { label: '碳水化合物', value: 'CHOCDF', unit: '克' },
        { label: '纤维', value: 'FIBTG', unit: '克' },
        { label: '糖', value: 'SUGAR', unit: '克' },
        { label: '钠', value: 'NA', unit: '毫克' },
        { label: '钙', value: 'CA', unit: '毫克' },
        { label: '镁', value: 'MG', unit: '毫克' },
        { label: '钾', value: 'K', unit: '毫克' },
        { label: '铁', value: 'FE', unit: '毫克' },
        { label: '维生素A', value: 'VITA_RAE', unit: '微克' },
        { label: '维生素C', value: 'VITC', unit: '毫克' },
        { label: '硫胺素(B1)', value: 'THIA', unit: '毫克' },
        { label: '核黄素(B2)', value: 'RIBF', unit: '毫克' },
        { label: '烟酸(B3)', value: 'NIA', unit: '毫克' },
        { label: '维生素B6', value: 'VITB6A', unit: '毫克' },
        { label: '叶酸', value: 'FOLAC', unit: '微克' },
        { label: '维生素B12', value: 'VITB12', unit: '微克' },
        { label: '维生素D', value: 'VITD', unit: '微克' },
        { label: '维生素E', value: 'TOCPHA', unit: '毫克' },
        { label: '维生素K', value: 'VITK1', unit: '微克' }
    ],

    // 餐品类型（按餐段分）：中文展示，值为Edamam dish标识（注意：API要求全小写）
    mealDishes: {
        breakfast: [
            { label: '主菜', value: 'main course' },
            { label: '饼干和饼干', value: 'cookies & biscuits' },
            { label: '面包', value: 'bread' },
            { label: '谷物', value: 'grain' },
            { label: '饮料', value: 'beverage' },
            { label: '蛋', value: 'egg' },
            { label: '煎饼', value: 'pancake' },
            { label: '糕点', value: 'pastry' },
            { label: '馅饼和蛋挞', value: 'pie & tart' },
            { label: '三明治', value: 'sandwich' }
        ],
        lunch: [
            { label: '主菜', value: 'main course' },
            { label: '沙拉', value: 'salad' },
            { label: '海鲜', value: 'seafood' },
            { label: '配菜', value: 'side dish' },
            { label: '汤', value: 'soup' },
            { label: '披萨', value: 'pizza' },
            { label: '意大利面', value: 'pasta' },
            { label: '三明治', value: 'sandwich' }
        ],
        dinner: [
            { label: '主菜', value: 'main course' },
            { label: '沙拉', value: 'salad' },
            { label: '海鲜', value: 'seafood' },
            { label: '配菜', value: 'side dish' },
            { label: '汤', value: 'soup' },
            { label: '披萨', value: 'pizza' },
            { label: '意大利面', value: 'pasta' },
            { label: '三明治', value: 'sandwich' }
        ]
    }
};