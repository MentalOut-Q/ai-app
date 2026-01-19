package com.example.backend.service;

import com.example.backend.model.CorrectionResult;
import com.example.backend.model.GrammarError;
import com.example.backend.model.VocabularyReplacement;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory; // 新增：引入日志框架（替代System.out，更规范）
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AIServiceClient {

    // 新增：日志对象（用于打印关键信息，方便排查问题）
    private static final Logger log = LoggerFactory.getLogger(AIServiceClient.class);

    // 仅保留DeepSeek API配置（移除通义千问相关配置）
    @Value("${deepseek.api.key}")
    private String deepSeekApiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 统一调用DeepSeek API实现所有批改功能（语法检查+写作建议+词汇替换）
     */
    /**
     * 修改主方法，使用新的内容生成方式
     */
    public CorrectionResult correctEssay(String essayContent) {
        CorrectionResult result = new CorrectionResult();
        String aiResponse = null;
        JsonNode correctionNode = null;

        try {
            // 1. 调用DeepSeek API获取完整批改结果
            aiResponse = callDeepSeekForFullCorrection(essayContent);
            if (aiResponse != null) {
                log.info("开始解析AI响应，净化后内容：{}", aiResponse);
                correctionNode = objectMapper.readTree(aiResponse);
                result.setGrammarErrors(parseGrammarErrors(correctionNode));
                result.setWritingSuggestions(parseWritingSuggestions(correctionNode));
                result.setVocabularyReplacements(parseVocabularyReplacements(correctionNode));
            } else {
                // API调用失败，使用模拟数据
                log.warn("DeepSeek API调用失败，使用模拟数据返回");
                result.setGrammarErrors(generateMockGrammarErrors());
                Map<String, Object> mockSuggestions = generateMockSuggestions();
                result.setWritingSuggestions((List<String>) mockSuggestions.get("writingSuggestions"));
                result.setVocabularyReplacements((List<VocabularyReplacement>) mockSuggestions.get("vocabularyReplacements"));
            }

            // 2. 生成修改后的内容（使用AI返回的完整优化版本）
            result.setCorrectedContent(generateCorrectedContent(essayContent, result.getGrammarErrors(), correctionNode));

            // 3. 计算作文评分
            result.setScore(calculateScore(essayContent, result.getGrammarErrors()));

        } catch (Exception e) {
            log.error("作文批改流程异常", e);
            // 异常时填充模拟数据
            result.setGrammarErrors(generateMockGrammarErrors());
            Map<String, Object> mockSuggestions = generateMockSuggestions();
            result.setWritingSuggestions((List<String>) mockSuggestions.get("writingSuggestions"));
            result.setVocabularyReplacements((List<VocabularyReplacement>) mockSuggestions.get("vocabularyReplacements"));
            result.setCorrectedContent(essayContent);
            result.setScore(60);
        }
        return result;
    }

    /**
     * 调用DeepSeek API，获取包含所有批改维度的完整响应
     * 核心修改：添加响应内容净化（去除反引号）和格式校验
     */
    private String callDeepSeekForFullCorrection(String essayContent) {
        try {
            // 1. 构建请求头（DeepSeek要求Bearer Token认证）
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + deepSeekApiKey);

            // 2. 构建请求体（符合DeepSeek Chat Completions接口格式）
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-chat"); // DeepSeek对话模型（支持中文）
            requestBody.put("messages", buildFullCorrectionMessages(essayContent)); // 核心提示词
            requestBody.put("max_tokens", 2000); // 足够长的响应长度（避免截断）
            requestBody.put("temperature", 0.6); // 适中随机性（平衡准确性和多样性）
            requestBody.put("response_format", Map.of("type", "text")); // 返回文本格式（后续手动解析JSON）

            // 新增：打印发送给DeepSeek的请求体（排查参数错误）
            log.info("发送给DeepSeek的请求体：{}", new ObjectMapper().writeValueAsString(requestBody));

            // 3. 发送POST请求到DeepSeek API
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    "https://api.deepseek.com/v1/chat/completions",
                    request,
                    String.class
            );

            // 4. 处理响应：提取AI返回的内容（纯文本格式的JSON）
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // 解析DeepSeek的标准响应（外层JSON）
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.get("choices");
                if (choices != null && choices.isArray() && choices.size() > 0) {
                    // 步骤1：提取AI生成的文本内容（可能带反引号）
                    String aiContent = choices.get(0).get("message").get("content").asText().trim();
                    log.info("DeepSeek AI原始响应内容：{}", aiContent);

                    // 步骤2：净化内容（核心修复！去除首尾反引号、多余空格）
                    aiContent = AIResponse(aiContent);

                    // 步骤3：校验净化后是否为空（避免空字符串导致解析错误）
                    if (aiContent.isEmpty()) {
                        log.error("AI响应净化后为空，无法解析");
                        return null;
                    }

                    return aiContent;
                } else {
                    log.error("DeepSeek响应中无有效choices字段，响应内容：{}", response.getBody());
                }
            } else {
                log.error("DeepSeek API返回非200状态码：{}，响应内容：{}", response.getStatusCode(), response.getBody());
            }
        } catch (Exception e) {
            log.error("调用DeepSeek API异常", e);
        }
        return null; // 调用失败返回null
    }

    /**
     * 新增：净化AI响应内容（去除反引号、多余空格、换行符）
     */
    private String AIResponse(String aiContent) {
        if (aiContent == null) {
            return "";
        }
        // 1. 去除首尾空格和换行符
        aiContent = aiContent.trim().replaceAll("^[\\n\\r]+|[\\n\\r]+$", "");
        // 2. 去除首尾的反引号（处理 `{"grammarErrors":...}` 格式）
        if (aiContent.startsWith("`") && aiContent.endsWith("`")) {
            aiContent = aiContent.substring(1, aiContent.length() - 1);
        }
        // 3. 去除JSON内部可能的多余反引号（如AI误加的转义问题）
        aiContent = aiContent.replaceAll("\\\\`", "`");
        return aiContent;
    }

    /**
     * 构建DeepSeek提示词：明确要求返回包含所有批改维度的标准化JSON
     * 优化：补充"禁止添加反引号"的提示，从源头减少非标准格式
     */
    private List<Map<String, String>> buildFullCorrectionMessages(String essayContent) {
        List<Map<String, String>> messages = new ArrayList<>();

        // System角色：定义AI的身份和输出格式（关键！确保AI按要求返回JSON）
        messages.add(Map.of("role", "system", "content",
                "你是专业的中英文作文批改老师，需要对用户提供的作文进行全面批改，" +
                        "并严格按照以下格式返回JSON数据（仅返回JSON，不要包含其他文字，禁止用反引号包裹）：\n" +
                        "{\n" +
                        "  \"grammarErrors\": [ // 语法错误列表，每个错误包含4个字段\n" +
                        "    {\n" +
                        "      \"position\": \"错误位置描述（如：第一段第三句）\",\n" +
                        "      \"type\": \"错误类型（如：用词不当、语法错误、标点错误）\",\n" +
                        "      \"reason\": \"错误原因（简洁说明问题）\",\n" +
                        "      \"suggestion\": \"修改建议（具体的修正内容）\"\n" +
                        "    }\n" +
                        "  ],\n" + // 数组闭合+逗号
                        "  \"writingSuggestions\": [ // 写作建议列表，3-5条具体建议\n" +
                        "    \"建议1（如：增加具体例子支撑观点）\",\n" +
                        "    \"建议2（如：优化段落过渡）\"\n" +
                        "  ],\n" + // 数组闭合+逗号
                        "  \"vocabularyReplacements\": [ // 词汇替换列表，5-8组替换\n" +
                        "    {\n" +
                        "      \"originalWord\": \"原词（如：很好）\",\n" +
                        "      \"replacementWord\": \"替换词（如：卓越）\",\n" +
                        "      \"explanation\": \"替换理由（如：更符合书面表达）\"\n" +
                        "    }\n" +
                        "  ],\n" +
                        "  \"correctedEssay\": \"完整的修改后作文内容\"\n" +
                        "}\n" +
                        "注意：\n" +
                        "1. 若没有语法错误，grammarErrors返回空数组；\n" +
                        "2. 写作建议需具体可操作，避免空泛；\n" +
                        "3. 词汇替换需符合原文语境，优先选择更精准的书面词汇；\n" +
                        "4. correctedEssay字段必须包含全文优化后的完整内容（不可为空/片段）；\n" +
                        "5. 输出仅保留JSON，不要添加任何注释、反引号或额外说明文字。"
        ));

        // User角色：传递用户的作文内容
        messages.add(Map.of("role", "user", "content",
                "请批改以下作文：\n" + essayContent
        ));

        return messages;
    }

    // 以下方法无需修改，保持原有逻辑
    private List<GrammarError> parseGrammarErrors(JsonNode correctionNode) {
        List<GrammarError> errors = new ArrayList<>();
        try {
            JsonNode grammarNode = correctionNode.get("grammarErrors");
            if (grammarNode != null && grammarNode.isArray()) {
                for (JsonNode errorNode : grammarNode) {
                    GrammarError error = new GrammarError(
                            errorNode.get("position").asText(),
                            errorNode.get("type").asText(),
                            errorNode.get("reason").asText(),
                            errorNode.get("suggestion").asText()
                    );
                    errors.add(error);
                }
            }
        } catch (Exception e) {
            log.error("解析语法错误列表异常", e);
        }
        return errors;
    }

    private List<String> parseWritingSuggestions(JsonNode correctionNode) {
        List<String> suggestions = new ArrayList<>();
        try {
            JsonNode suggestNode = correctionNode.get("writingSuggestions");
            if (suggestNode != null && suggestNode.isArray()) {
                for (JsonNode node : suggestNode) {
                    suggestions.add(node.asText());
                }
            }
        } catch (Exception e) {
            log.error("解析写作建议列表异常", e);
        }
        return suggestions;
    }

    private List<VocabularyReplacement> parseVocabularyReplacements(JsonNode correctionNode) {
        List<VocabularyReplacement> replacements = new ArrayList<>();
        try {
            JsonNode vocabNode = correctionNode.get("vocabularyReplacements");
            if (vocabNode != null && vocabNode.isArray()) {
                for (JsonNode node : vocabNode) {
                    VocabularyReplacement replacement = new VocabularyReplacement(
                            node.get("originalWord").asText(),
                            node.get("replacementWord").asText(),
                            node.get("explanation").asText()
                    );
                    replacements.add(replacement);
                }
            }
        } catch (Exception e) {
            log.error("解析词汇替换列表异常", e);
        }
        return replacements;
    }

    /**
     * 解析AI返回的修改后完整作文
     */
    private String parseCorrectedEssay(JsonNode correctionNode) {
        try {
            if (correctionNode.has("correctedEssay")) {
                return correctionNode.get("correctedEssay").asText();
            }
        } catch (Exception e) {
            log.error("解析修改后作文异常", e);
        }
        return null;
    }

    /**
     * 生成修改后的内容（直接使用AI返回的完整优化版本）
     */
    private String generateCorrectedContent(String originalContent, List<GrammarError> errors, JsonNode correctionNode) {
        try {
            // 优先使用AI返回的完整优化内容
            String correctedEssay = parseCorrectedEssay(correctionNode);
            if (correctedEssay != null && !correctedEssay.trim().isEmpty()) {
                log.info("使用AI返回的完整优化内容，长度：{}字符", correctedEssay.length());
                return correctedEssay;
            }
        } catch (Exception e) {
            log.error("获取AI优化内容失败", e);
        }

        // 如果AI没有返回优化内容，使用原有的替换逻辑（降级方案）
        log.warn("AI未返回优化内容，使用替换逻辑生成修改版本");
        String corrected = originalContent;
        for (GrammarError error : errors) {
            String errorText = error.getPosition().replaceAll("（.*?）", "");
            if (corrected.contains(errorText)) {
                corrected = corrected.replace(errorText, error.getSuggestion());
            }
        }
        return corrected;
    }


    private int calculateScore(String content, List<GrammarError> errors) {
        int baseScore = 80;
        int errorDeduction = errors.size() * 2;
        return Math.max(baseScore - errorDeduction, 60); // 最低分不低于60
    }

    private List<GrammarError> generateMockGrammarErrors() {
        List<GrammarError> errors = new ArrayList<>();
        errors.add(new GrammarError(
                "第一段第三句（“非常开心”）",
                "用词不当",
                "'非常'使用频繁，词汇丰富度不足",
                "替换为“格外开心”或“异常开心”"
        ));
        errors.add(new GrammarError(
                "第二段第一句（“使我们的生活更好”）",
                "表达冗余",
                "“使”和“我们的”可简化，提升简洁度",
                "简化为“让生活更美好”"
        ));
        return errors;
    }

    private Map<String, Object> generateMockSuggestions() {
        List<String> writingSuggestions = new ArrayList<>();
        writingSuggestions.add("可在第二段添加具体案例（如“去年参加的志愿者活动”），让观点更具象；");
        writingSuggestions.add("结尾可呼应开头的“成长”主题，如“这些经历最终构成了我的成长轨迹”，提升结构完整性；");
        writingSuggestions.add("减少“然后”“接着”等连接词，改用“此外”“更重要的是”等更正式的过渡词。");

        List<VocabularyReplacement> vocabularyReplacements = new ArrayList<>();
        vocabularyReplacements.add(new VocabularyReplacement(
                "很好",
                "卓越",
                "“卓越”比“很好”更具书面感，适合作文场景"
        ));
        vocabularyReplacements.add(new VocabularyReplacement(
                "很多",
                "诸多",
                "“诸多”是书面语，比“很多”更精准（如“诸多挑战”）"
        ));
        vocabularyReplacements.add(new VocabularyReplacement(
                "喜欢",
                "青睐",
                "“青睐”更正式，适合表达对事物的认可（如“我格外青睐阅读”）"
        ));

        Map<String, Object> result = new HashMap<>();
        result.put("writingSuggestions", writingSuggestions);
        result.put("vocabularyReplacements", vocabularyReplacements);
        return result;
    }
}