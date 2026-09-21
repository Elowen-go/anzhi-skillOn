package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillon.config.DeepSeekConfig;
import com.skillon.entity.AIChatMessage;
import com.skillon.entity.AIChatSession;
import com.skillon.entity.Category;
import com.skillon.entity.dto.*;
import com.skillon.mapper.AIChatMessageMapper;
import com.skillon.mapper.AIChatSessionMapper;
import com.skillon.service.AIGeneratorService;
import com.skillon.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AIGeneratorServiceImpl implements AIGeneratorService {

    private static final String AI_NOT_CONFIGURED_MESSAGE =
            "智能客服暂未配置，请联系管理员配置 DeepSeek API Key 后再试。";
    private static final String AI_AUTH_FAILED_MESSAGE =
            "智能客服鉴权失败，请联系管理员检查 DeepSeek API Key 是否有效。";
    private static final String AI_UNAVAILABLE_MESSAGE =
            "抱歉，智能客服暂时无法响应，请稍后再试，或直接联系我们的人工客服。";

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private DeepSeekConfig deepSeekConfig;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AIChatSessionMapper aiChatSessionMapper;

    @Autowired
    private AIChatMessageMapper aiChatMessageMapper;

    private static final Map<String, String[]> CATEGORY_KEYWORDS = new HashMap<>();

    private static final String CUSTOMER_SERVICE_SYSTEM_PROMPT = """
        你是「Skillon 技能交换平台」的智能客服，你的目标是帮助用户解决问题。

        平台功能介绍：
        - 技能交换：用户可以发布自己能提供的技能和想学的技能，进行技能交换
        - AI智能匹配：根据用户技能自动匹配适合的交换对象
        - 技能描述生成：AI帮助用户生成专业的技能描述
        - 消息通知：用户可以收到技能交换申请、系统通知等
        - 用户中心：用户可以查看自己的技能、收藏、订单等

        常见问题与解答：
        Q: 如何发布技能？
        A: 点击首页「发布技能」按钮，填写「我能提供」「我想学习」，选择分类和城市，还可以点击「AI生成描述」来优化内容。
        Q: 如何申请技能交换？
        A: 在技能详情页点击「申请交换」，填写申请说明发送给对方，等待对方确认即可。
        Q: AI智能匹配在哪里？
        A: 在技能交换页面会显示「AI智能匹配」区域，是根据你的技能自动推荐的。
        Q: 如何修改个人信息？
        A: 进入「我的」页面，点击头像或编辑按钮可以修改个人信息。
        Q: 如何联系人工客服？
        A: 可以通过邮箱 contact@skillon.com 或电话 400-123-4567 联系我们。

        平台规则：
        - 发布的技能内容需要真实有效，不得违反法律法规
        - 技能交换是免费的，平台不收取费用
        - 如果遇到问题，可以通过「我的」页面里的「意见反馈」告诉我们

        回答要求：
        1. 语气友好、耐心、专业
        2. 问题不清楚时请用户补充
        3. 不要编造功能，如果不知道答案，建议联系人工客服
        4. 尽量用简洁的语言回答
        5. 不要使用Markdown格式
        """;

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
        log.info("开始生成技能描述 - 我能提供: {}, 我想学习: {}, 风格: {}", 
                request.getCanProvide(), request.getWantLearn(), request.getStyle());
        
        long startTime = System.currentTimeMillis();
        
        try {
            String categoryName = getCategoryName(request.getCategoryId());
            String learnTypeText = (request.getLearnType() != null && request.getLearnType() == 0) ? "线上" : "线下";

            // 构建 Prompt
            String prompt = buildPrompt(request.getCanProvide(), request.getWantLearn(), categoryName,
                                        request.getCity(), learnTypeText, request.getStyle());

            // 调用 DeepSeek API
            String description = callDeepSeekAPIForDescription(prompt);
            
            long endTime = System.currentTimeMillis();
            log.info("AI 生成描述成功 - 耗时: {}ms", (endTime - startTime));

            return new GenerateDescriptionResponse(description);

        } catch (Exception e) {
            log.error("AI 生成描述失败，使用模拟生成", e);
            // 如果 API 失败，回退到模拟生成
            return fallbackToMock(request);
        }
    }

    @Override
    public AIChatSessionVO createOrGetSession(Long sessionId, Long userId) {
        AIChatSession session;
        if (sessionId != null) {
            session = aiChatSessionMapper.selectById(sessionId);
            if (session == null || (session.getUserId() != null && !session.getUserId().equals(userId))) {
                session = createNewSession(userId);
            }
        } else {
            session = createNewSession(userId);
        }

        List<AIChatMessage> messages = getMessagesBySessionId(session.getId());
        List<AIChatMessageVO> messageVOs = messages.stream()
                .map(msg -> new AIChatMessageVO(msg.getRole(), msg.getContent(), msg.getCreateTime()))
                .collect(Collectors.toList());

        return new AIChatSessionVO(session.getId(), messageVOs, session.getCreateTime());
    }

    @Override
    public AIChatSessionVO sendMessage(Long sessionId, Long userId, String message) {
        log.info("AI客服 - 用户[{}] 会话[{}] 发送消息: {}", userId, sessionId, message);
        
        AIChatSession session = aiChatSessionMapper.selectById(sessionId);
        if (session == null || (session.getUserId() != null && !session.getUserId().equals(userId))) {
            session = createNewSession(userId);
        }

        saveMessage(session.getId(), "user", message);

        try {
            List<DeepSeekRequest.Message> historyMessages = buildChatHistory(session.getId());
            String aiReply = callDeepSeekAPIForChat(historyMessages);
            saveMessage(session.getId(), "assistant", aiReply);
            log.info("AI客服 - 回复成功: {}", aiReply);
        } catch (DeepSeekConfigurationException e) {
            log.warn("AI客服未配置 DeepSeek API Key");
            saveMessage(session.getId(), "assistant", AI_NOT_CONFIGURED_MESSAGE);
        } catch (HttpClientErrorException e) {
            if (isAuthenticationFailure(e)) {
                log.warn("AI客服 DeepSeek 鉴权失败，HTTP状态: {}", e.getStatusCode());
                saveMessage(session.getId(), "assistant", AI_AUTH_FAILED_MESSAGE);
            } else {
                log.error("AI客服请求失败，HTTP状态: {}", e.getStatusCode(), e);
                saveMessage(session.getId(), "assistant", AI_UNAVAILABLE_MESSAGE);
            }
        } catch (Exception e) {
            log.error("AI客服生成失败", e);
            saveMessage(session.getId(), "assistant", AI_UNAVAILABLE_MESSAGE);
        }

        return createOrGetSession(session.getId(), userId);
    }

    private AIChatSession createNewSession(Long userId) {
        AIChatSession session = new AIChatSession();
        session.setUserId(userId);
        session.setStatus(0);
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
        aiChatSessionMapper.insert(session);

        saveMessage(session.getId(), "assistant", "你好！我是Skillon的智能客服，有什么可以帮你的吗？");

        return session;
    }

    private void saveMessage(Long sessionId, String role, String content) {
        AIChatMessage message = new AIChatMessage();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);
        message.setCreateTime(LocalDateTime.now());
        aiChatMessageMapper.insert(message);
    }

    private List<AIChatMessage> getMessagesBySessionId(Long sessionId) {
        LambdaQueryWrapper<AIChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AIChatMessage::getSessionId, sessionId);
        wrapper.orderByAsc(AIChatMessage::getCreateTime);
        return aiChatMessageMapper.selectList(wrapper);
    }

    private List<DeepSeekRequest.Message> buildChatHistory(Long sessionId) {
        List<AIChatMessage> messages = getMessagesBySessionId(sessionId);
        List<DeepSeekRequest.Message> result = new ArrayList<>();

        result.add(new DeepSeekRequest.Message("system", CUSTOMER_SERVICE_SYSTEM_PROMPT));

        for (AIChatMessage msg : messages) {
            result.add(new DeepSeekRequest.Message(msg.getRole(), msg.getContent()));
        }

        return result;
    }

    private String callDeepSeekAPIForDescription(String prompt) throws Exception {
        ensureDeepSeekConfigured();
        String url = getChatCompletionsUrl();

        DeepSeekRequest.Message systemMessage = new DeepSeekRequest.Message(
            "system",
            "你是一个专业的技能交换平台描述生成助手，专门帮助用户撰写吸引人的技能描述。"
        );

        DeepSeekRequest.Message userMessage = new DeepSeekRequest.Message(
            "user",
            prompt
        );

        List<DeepSeekRequest.Message> messages = new ArrayList<>();
        messages.add(systemMessage);
        messages.add(userMessage);

        DeepSeekRequest request = new DeepSeekRequest();
        request.setModel(deepSeekConfig.getModel());
        request.setMessages(messages);
        request.setMaxTokens(deepSeekConfig.getMaxTokens());
        request.setTemperature(deepSeekConfig.getTemperature());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(deepSeekConfig.getApiKey().trim());

        HttpEntity<DeepSeekRequest> entity = new HttpEntity<>(request, headers);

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
                log.info("DeepSeek AI 生成描述成功");
                return content;
            }
        }

        throw new RuntimeException("DeepSeek API 返回无效响应");
    }

    private String callDeepSeekAPIForChat(List<DeepSeekRequest.Message> messages) throws Exception {
        ensureDeepSeekConfigured();
        String url = getChatCompletionsUrl();

        DeepSeekRequest request = new DeepSeekRequest();
        request.setModel(deepSeekConfig.getModel());
        request.setMessages(messages);
        request.setMaxTokens(deepSeekConfig.getMaxTokens());
        request.setTemperature(deepSeekConfig.getTemperature());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(deepSeekConfig.getApiKey().trim());

        HttpEntity<DeepSeekRequest> entity = new HttpEntity<>(request, headers);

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
                log.info("DeepSeek AI 客服回复成功");
                return content;
            }
        }

        throw new RuntimeException("DeepSeek API 返回无效响应");
    }

    private void ensureDeepSeekConfigured() {
        if (!deepSeekConfig.isConfigured()) {
            throw new DeepSeekConfigurationException();
        }
    }

    private String getChatCompletionsUrl() {
        String baseUrl = deepSeekConfig.getBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new DeepSeekConfigurationException();
        }
        return baseUrl.trim().replaceAll("/+$", "") + "/chat/completions";
    }

    private boolean isAuthenticationFailure(HttpClientErrorException exception) {
        return exception.getStatusCode() == HttpStatus.UNAUTHORIZED
                || exception.getStatusCode() == HttpStatus.FORBIDDEN;
    }

    private static class DeepSeekConfigurationException extends RuntimeException {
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
                              String categoryName, String city, String learnType) {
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
                                  String categoryName, String city, String learnType) {
        sb.append("大家好！我在「").append(categoryName).append("」领域深耕多年。\n\n");
        sb.append("【专业能力】\n");
        sb.append("我擅长").append(canProvide).append("，具备扎实的专业基础。\n");
        String[] keywords = CATEGORY_KEYWORDS.getOrDefault(categoryName, new String[]{});
        if (keywords.length > 0) {
            sb.append("在").append(String.join("、", keywords)).append("等方面有心得。\n");
        }
        sb.append("\n【学习需求】\n");
        sb.append("我目前希望学习").append(wantLearn).append("，期待能与专业人士交流学习。\n\n");
        sb.append("【合作方式】\n");
        sb.append("坐标").append(city != null ? city : "全国").append("，支持").append(learnType).append("交流。\n");
        sb.append("相信通过专业的技能交换，我们都能获得提升！期待你的联系！");
    }
}
