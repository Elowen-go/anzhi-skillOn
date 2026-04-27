package com.skillon.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillon.config.DeepSeekConfig;
import com.skillon.entity.Category;
import com.skillon.entity.dto.DeepSeekRequest;
import com.skillon.entity.dto.DeepSeekResponse;
import com.skillon.entity.dto.GenerateDescriptionRequest;
import com.skillon.entity.dto.GenerateDescriptionResponse;
import com.skillon.service.AIGeneratorService;
import com.skillon.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class AIGeneratorServiceImpl implements AIGeneratorService {
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private DeepSeekConfig deepSeekConfig;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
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
        try {
            String categoryName = getCategoryName(request.getCategoryId());
            String learnTypeText = (request.getLearnType() != null && request.getLearnType() == 0) ? "线上" : "线下";
            
            // 构建 Prompt
            String prompt = buildPrompt(request.getCanProvide(), request.getWantLearn(), categoryName, 
                                        request.getCity(), learnTypeText, request.getStyle());
            
            // 调用 DeepSeek API
            String description = callDeepSeekAPI(prompt);
            
            return new GenerateDescriptionResponse(description);
            
        } catch (Exception e) {
            log.error("AI 生成描述失败，使用模拟生成", e);
            // 如果 API 失败，回退到模拟生成
            return fallbackToMock(request);
        }
    }
    
    private String callDeepSeekAPI(String prompt) throws Exception {
        String url = deepSeekConfig.getBaseUrl() + "/chat/completions";
        
        // 构建请求
        DeepSeekRequest.Message systemMessage = new DeepSeekRequest.Message(
            "system",
            "你是一个专业的技能交换平台描述生成助手，专门帮助用户撰写吸引人的技能描述。"
        );
        
        DeepSeekRequest.Message userMessage = new DeepSeekRequest.Message(
            "user",
            prompt
        );
        
        DeepSeekRequest deepSeekRequest = new DeepSeekRequest();
        deepSeekRequest.setModel(deepSeekConfig.getModel());
        deepSeekRequest.setMessages(Collections.singletonList(userMessage));
        deepSeekRequest.setMessages(Collections.singletonList(systemMessage));
        deepSeekRequest.setMessages(Collections.singletonList(userMessage));
        deepSeekRequest.setMax_tokens(deepSeekConfig.getMaxTokens());
        deepSeekRequest.setTemperature(deepSeekConfig.getTemperature());
        
        // 修复：正确构建 messages 列表
        java.util.List<DeepSeekRequest.Message> messages = new java.util.ArrayList<>();
        messages.add(systemMessage);
        messages.add(userMessage);
        deepSeekRequest.setMessages(messages);
        
        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(deepSeekConfig.getApiKey());
        
        HttpEntity<DeepSeekRequest> entity = new HttpEntity<>(deepSeekRequest, headers);
        
        // 发送请求
        ResponseEntity<DeepSeekResponse> response = restTemplate.exchange(
            url,
            HttpMethod.POST,
            entity,
            DeepSeekResponse.class
        );
        
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            DeepSeekResponse responseBody = response.getBody();
            if (responseBody.getChoices() != null && !responseBody.getChoices().isEmpty()) {
                String content = responseBody.getChoices().get(0).getMessage().getContent();
                log.info("DeepSeek AI 生成成功");
                return content;
            }
        }
        
        throw new RuntimeException("DeepSeek API 返回无效响应");
    }
    
    private String buildPrompt(String canProvide, String wantLearn, String categoryName, 
                               String city, String learnType, String style) {
        StringBuilder sb = new StringBuilder();
        sb.append("请为技能交换平台生成一段专业的技能描述。\n\n");
        sb.append("用户信息：\n");
        sb.append("- 我能提供：").append(canProvide).append("\n");
        sb.append("- 我想学习：").append(wantLearn).append("\n");
        sb.append("- 技能分类：").append(categoryName).append("\n");
        sb.append("- 所在城市：").append(city != null ? city : "全国").append("\n");
        sb.append("- 学习类型：").append(learnType).append("\n\n");
        
        sb.append("生成风格：").append(style).append("\n\n");
        
        sb.append("风格说明：\n");
        sb.append("- 简洁版：50-100字，直接明了\n");
        sb.append("- 详细版：150-250字，内容丰富\n");
        sb.append("- 专业版：使用专业术语，权威性强\n\n");
        
        sb.append("要求：\n");
        sb.append("1. 语气友好、真诚\n");
        sb.append("2. 突出技能优势和学习意愿\n");
        sb.append("3. 不要使用Markdown格式\n");
        sb.append("4. 只返回描述内容本身，不要任何额外说明\n");
        
        return sb.toString();
    }
    
    private GenerateDescriptionResponse fallbackToMock(GenerateDescriptionRequest request) {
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
    
    private String generateByStyle(String canProvide, String wantLearn, String categoryName, 
                                    String city, String learnType, String style) {
        StringBuilder sb = new StringBuilder();
        
        switch (style) {
            case "concise":
                generateConcise(sb, canProvide, wantLearn, categoryName, city, learnType);
                break;
            case "professional":
                generateProfessional(sb, canProvide, wantLearn, categoryName, city, learnType);
                break;
            case "detailed":
            default:
                generateDetailed(sb, canProvide, wantLearn, categoryName, city, learnType);
                break;
        }
        
        return sb.toString();
    }
    
    private void generateConcise(StringBuilder sb, String canProvide, String wantLearn, 
                                  String categoryName, String city, String learnType) {
        sb.append("你好！我能提供「").append(canProvide).append("」。\n");
        sb.append("我想学习「").append(wantLearn).append("」。\n");
        sb.append("坐标").append(city != null ? city : "全国").append("，支持").append(learnType).append("交流。\n");
        sb.append("期待和志同道合的朋友一起学习！");
    }
    
    private void generateDetailed(StringBuilder sb, String canProvide, String wantLearn, 
                                   String categoryName, String city, String learnType, String[] keywords) {
        sb.append("大家好！很高兴在技能交换平台认识大家。\n\n");
        sb.append("关于我能提供的：\n");
        sb.append("我在「").append(categoryName).append("」领域有一定经验，擅长").append(canProvide).append("。\n");
        sb.append("我会认真准备每次交流，希望能把知识分享给需要的朋友。\n\n");
        sb.append("关于我想学习的：\n");
        sb.append("我特别想学习").append(wantLearn).append("，如果你在这方面有经验，非常希望能向你请教！\n\n");
        sb.append("关于学习方式：\n");
        sb.append("我目前在").append(city != null ? city : "全国").append("，支持").append(learnType).append("交流。\n");
        sb.append("我们可以根据双方的时间灵活安排，互相学习，共同进步！\n\n");
        sb.append("期待和你成为技能交换的伙伴！");
    }
    
    private void generateProfessional(StringBuilder sb, String canProvide, String wantLearn, 
                                       String categoryName, String city, String learnType, String[] keywords) {
        sb.append("大家好！我在「").append(categoryName).append("」领域深耕多年。\n\n");
        sb.append("【专业能力】\n");
        sb.append("我擅长").append(canProvide).append("，具备扎实的专业基础。\n");
        if (keywords != null && keywords.length > 0) {
            sb.append("在").append(String.join("、", keywords)).append("等方面有心得。\n");
        }
        sb.append("\n【学习需求】\n");
        sb.append("我目前希望学习").append(wantLearn).append("，期待能与专业人士交流学习。\n\n");
        sb.append("【合作方式】\n");
        sb.append("坐标").append(city != null ? city : "全国").append("，支持").append(learnType).append("交流。\n");
        sb.append("相信通过专业的技能交换，我们都能获得提升！期待你的联系！");
    }
    
    private void generateDetailed(StringBuilder sb, String canProvide, String wantLearn, 
                                   String categoryName, String city, String learnType) {
        generateDetailed(sb, canProvide, wantLearn, categoryName, city, learnType, 
                        CATEGORY_KEYWORDS.getOrDefault(categoryName, new String[]{}));
    }
    
    private void generateProfessional(StringBuilder sb, String canProvide, String wantLearn, 
                                       String categoryName, String city, String learnType) {
        generateProfessional(sb, canProvide, wantLearn, categoryName, city, learnType, 
                            CATEGORY_KEYWORDS.getOrDefault(categoryName, new String[]{}));
    }
}
