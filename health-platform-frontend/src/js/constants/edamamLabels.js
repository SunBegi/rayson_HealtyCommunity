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

    // 饮食标签（diet）：中文展示，值为Edamam英文标识
    diets: [
        { label: '低脂', value: 'Low-Fat' },
        { label: '高蛋白', value: 'High-Protein' },
        { label: '低碳水', value: 'Low-Carb' },
        { label: '素食', value: 'Vegetarian' },
        { label: '纯素食', value: 'Vegan' },
        { label: '无麸质', value: 'Gluten-Free' },
        { label: '低钠', value: 'Low-Sodium' }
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

    // 餐品类型（按餐段分）：中文展示，值为Edamam dish标识
    mealDishes: {
        breakfast: [
            { label: '主菜', value: 'Main Course' },
            { label: '饼干和饼干', value: 'Cookies & Biscuits' },
            { label: '面包', value: 'Bread' },
            { label: '谷物', value: 'Grain' },
            { label: '饮料', value: 'Beverage' },
            { label: '蛋', value: 'Egg' },
            { label: '煎饼', value: 'Pancake' },
            { label: '糕点', value: 'Pastry' },
            { label: '馅饼和蛋挞', value: 'Pie & Tart' },
            { label: '三明治', value: 'Sandwich' }
        ],
        lunch: [
            { label: '主菜', value: 'Main Course' },
            { label: '沙拉', value: 'Salad' },
            { label: '海鲜', value: 'Seafood' },
            { label: '配菜', value: 'Side Dish' },
            { label: '汤', value: 'Soup' },
            { label: '披萨', value: 'Pizza' },
            { label: '意大利面', value: 'Pasta' },
            { label: '三明治', value: 'Sandwich' }
        ],
        dinner: [
            { label: '主菜', value: 'Main Course' },
            { label: '沙拉', value: 'Salad' },
            { label: '海鲜', value: 'Seafood' },
            { label: '配菜', value: 'Side Dish' },
            { label: '汤', value: 'Soup' },
            { label: '披萨', value: 'Pizza' },
            { label: '意大利面', value: 'Pasta' },
            { label: '三明治', value: 'Sandwich' }
        ]
    }
};