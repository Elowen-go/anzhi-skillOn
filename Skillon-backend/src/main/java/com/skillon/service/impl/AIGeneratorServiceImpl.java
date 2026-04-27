package com.skillon.service.impl;

import com.skillon.entity.Category;
import com.skillon.entity.dto.GenerateDescriptionRequest;
import com.skillon.entity.dto.GenerateDescriptionResponse;
import com.skillon.service.AIGeneratorService;
import com.skillon.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AIGeneratorServiceImpl implements AIGeneratorService {
    
    @Autowired
    private CategoryService categoryService;
    
    private static final Map<String, String[]> CATEGORY_KEYWORDS = new HashMap<>();
    
    static {
        CATEGORY_KEYWORDS.put("艺术设计", new String[]{"作品集", "设计风格", "软件技能", "创意灵感", "审美能力"});
        CATEGORY_KEYWORDS.put("音乐舞蹈", new String[]{"教学经验", "曲目风格", "考级辅导", "零基础入门", "舞台表演"});
        CATEGORY_KEYWORDS.put("运动健身", new String[]{"专业指导", "训练计划", "健康管理", "入门进阶", "运动安全"});
        CATEGORY_KEYWORDS.put("教育培训", new String[]{"教学方法", "知识点梳理", "应试技巧", "能力提升", "学习规划"});
        CATEGORY_KEYWORDS.put("生活服务", new String[]{"专业技能", "服务经验", "品质保证", "客户满意", "效率提升"});
        CATEGORY_KEYWORDS.put("技术技能", new String[]{"项目经验", "技术栈", "代码规范", "实战演练", "问题解决"});
    }
    
    @Override
    public GenerateDescriptionResponse generateDescription(GenerateDescriptionRequest request) {
        String categoryName = getCategoryName(request.getCategoryId());
        String learnTypeText = (request.getLearnType() != null && request.getLearnType() == 0) ? "线上" : "线下";
        
        String description = generateByStyle(
            request.getCanProvide(), 
            request.getWantLearn(), 
            categoryName, 
            request.getCity(), 
            learnTypeText, 
            request.getStyle()
        );
        
        return new GenerateDescriptionResponse(description);
    }
    
    private String getCategoryName(Long categoryId) {
        if (categoryId == null) {
            return "技能交换";
        }
        Category category = categoryService.getById(categoryId);
        return category != null ? category.getName() : "技能交换";
    }
    
    private String generateByStyle(String iCan, String iWant, String categoryName, 
                                    String city, String learnType, String style) {
        StringBuilder sb = new StringBuilder();
        
        String[] keywords = CATEGORY_KEYWORDS.getOrDefault(categoryName, 
            new String[]{"经验分享", "技能交流", "互相学习", "共同进步"});
        
        switch (style) {
            case "concise":
                generateConcise(sb, iCan, iWant, categoryName, city, learnType);
                break;
            case "professional":
                generateProfessional(sb, iCan, iWant, categoryName, city, learnType, keywords);
                break;
            case "detailed":
            default:
                generateDetailed(sb, iCan, iWant, categoryName, city, learnType, keywords);
                break;
        }
        
        return sb.toString();
    }
    
    private void generateConcise(StringBuilder sb, String iCan, String iWant, 
                                  String categoryName, String city, String learnType) {
        sb.append("你好！我能提供「").append(iCan).append("」。\n");
        sb.append("我想学习「").append(iWant).append("」。\n");
        sb.append("坐标").append(city != null ? city : "全国").append("，支持").append(learnType).append("交流。\n");
        sb.append("期待和志同道合的朋友一起学习！");
    }
    
    private void generateDetailed(StringBuilder sb, String iCan, String iWant, 
                                   String categoryName, String city, String learnType, String[] keywords) {
        sb.append("大家好！很高兴在技能交换平台认识大家。\n\n");
        sb.append("关于我能提供的：\n");
        sb.append("我在「").append(categoryName).append("」领域有一定经验，擅长").append(iCan).append("。\n");
        sb.append("我会认真准备每次交流，希望能把知识分享给需要的朋友。\n\n");
        sb.append("关于我想学习的：\n");
        sb.append("我特别想学习").append(iWant).append("，如果你在这方面有经验，非常希望能向你请教！\n\n");
        sb.append("关于学习方式：\n");
        sb.append("我目前在").append(city != null ? city : "全国").append("，支持").append(learnType).append("交流。\n");
        sb.append("我们可以根据双方的时间灵活安排，互相学习，共同进步！\n\n");
        sb.append("期待和你成为技能交换的伙伴！");
    }
    
    private void generateProfessional(StringBuilder sb, String iCan, String iWant, 
                                       String categoryName, String city, String learnType, String[] keywords) {
        sb.append("大家好！我在「").append(categoryName).append("」领域深耕多年。\n\n");
        sb.append("【专业能力】\n");
        sb.append("我擅长").append(iCan).append("，具备扎实的专业基础。\n");
        if (keywords.length > 0) {
            sb.append("在").append(String.join("、", keywords)).append("等方面有心得。\n");
        }
        sb.append("\n【学习需求】\n");
        sb.append("我目前希望学习").append(iWant).append("，期待能与专业人士交流学习。\n\n");
        sb.append("【合作方式】\n");
        sb.append("坐标").append(city != null ? city : "全国").append("，支持").append(learnType).append("交流。\n");
        sb.append("相信通过专业的技能交换，我们都能获得提升！期待您的联系！");
    }
}
