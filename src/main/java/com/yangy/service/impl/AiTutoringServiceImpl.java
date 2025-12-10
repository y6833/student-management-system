package com.yangy.service.impl;

import com.yangy.entity.AiTutoring;
import com.yangy.entity.AiTutoringMessage;
import com.yangy.mapper.AiTutoringMapper;
import com.yangy.mapper.AiTutoringMessageMapper;
import com.yangy.service.AiTutoringService;
import com.yangy.utils.SparkApiClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * AI辅导服务实现类
 */
@Service
public class AiTutoringServiceImpl implements AiTutoringService {

    @Autowired
    private AiTutoringMapper aiTutoringMapper;

    @Autowired
    private AiTutoringMessageMapper aiTutoringMessageMapper;

    @Autowired
    private SparkApiClient sparkApiClient;

    /**
     * 创建辅导会话
     * @param aiTutoring 辅导会话
     * @return 创建的辅导会话
     */
    @Override
    @Transactional
    public AiTutoring createTutoring(AiTutoring aiTutoring) {
        // 生成ID
        aiTutoring.setId(UUID.randomUUID().toString().replace("-", ""));

        // 设置初始状态
        aiTutoring.setStatus("active");

        // 设置创建和更新时间
        Date now = new Date();
        aiTutoring.setCreateTime(now);
        aiTutoring.setUpdateTime(now);
        aiTutoring.setLastMessageTime(now);

        // 设置初始消息数量
        aiTutoring.setMessageCount(0);

        // 保存会话
        aiTutoringMapper.insert(aiTutoring);

        // 添加欢迎消息
        AiTutoringMessage welcomeMessage = new AiTutoringMessage();
        welcomeMessage.setId(UUID.randomUUID().toString().replace("-", ""));
        welcomeMessage.setTutoringId(aiTutoring.getId());
        welcomeMessage.setRole("assistant");
        welcomeMessage.setContent(generateWelcomeMessage(aiTutoring.getType(), aiTutoring.getSubjectId()));
        welcomeMessage.setType("text");
        welcomeMessage.setCreateTime(now);
        welcomeMessage.setHasCode(false);
        welcomeMessage.setHasFormula(false);
        welcomeMessage.setIsRead(false);
        welcomeMessage.setSequence(1);

        aiTutoringMessageMapper.insert(welcomeMessage);

        // 更新消息数量
        aiTutoring.setMessageCount(1);
        aiTutoringMapper.updateMessageCount(aiTutoring.getId(), 1);

        return aiTutoring;
    }

    /**
     * 获取辅导会话
     * @param id 会话ID
     * @return 辅导会话
     */
    @Override
    public AiTutoring getTutoringById(String id) {
        return aiTutoringMapper.selectById(id);
    }

    /**
     * 获取学生的辅导会话列表
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 辅导会话列表
     */
    @Override
    public List<AiTutoring> getStudentTutorings(String studentId, int limit) {
        return aiTutoringMapper.findByStudentId(studentId, limit);
    }

    /**
     * 获取学生的活跃辅导会话
     * @param studentId 学生ID
     * @return 活跃辅导会话列表
     */
    @Override
    public List<AiTutoring> getStudentActiveTutorings(String studentId) {
        return aiTutoringMapper.findActiveByStudentId(studentId);
    }

    /**
     * 获取学生的已完成辅导会话
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 已完成辅导会话列表
     */
    @Override
    public List<AiTutoring> getStudentCompletedTutorings(String studentId, int limit) {
        return aiTutoringMapper.findCompletedByStudentId(studentId, limit);
    }

    /**
     * 获取学生的特定类型辅导会话
     * @param studentId 学生ID
     * @param type 会话类型
     * @param limit 限制数量
     * @return 特定类型辅导会话列表
     */
    @Override
    public List<AiTutoring> getStudentTutoringsByType(String studentId, String type, int limit) {
        return aiTutoringMapper.findByStudentIdAndType(studentId, type, limit);
    }

    /**
     * 获取学生的特定学科辅导会话
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 特定学科辅导会话列表
     */
    @Override
    public List<AiTutoring> getStudentTutoringsBySubject(String studentId, String subjectId, int limit) {
        return aiTutoringMapper.findByStudentIdAndSubject(studentId, subjectId, limit);
    }

    /**
     * 更新辅导会话
     * @param aiTutoring 辅导会话
     * @return 是否更新成功
     */
    @Override
    public boolean updateTutoring(AiTutoring aiTutoring) {
        aiTutoring.setUpdateTime(new Date());
        return aiTutoringMapper.updateById(aiTutoring) > 0;
    }

    /**
     * 更新辅导会话状态
     * @param id 会话ID
     * @param status 状态
     * @return 是否更新成功
     */
    @Override
    public boolean updateTutoringStatus(String id, String status) {
        return aiTutoringMapper.updateStatus(id, status) > 0;
    }

    /**
     * 删除辅导会话
     * @param id 会话ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    public boolean deleteTutoring(String id) {
        // 删除会话消息
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<AiTutoringMessage> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("tutoring_id", id);
        aiTutoringMessageMapper.delete(queryWrapper);

        // 删除会话
        return aiTutoringMapper.deleteById(id) > 0;
    }

    /**
     * 添加辅导消息
     * @param message 辅导消息
     * @return 添加的辅导消息
     */
    @Override
    @Transactional
    public AiTutoringMessage addMessage(AiTutoringMessage message) {
        // 生成ID
        message.setId(UUID.randomUUID().toString().replace("-", ""));

        // 设置创建时间
        message.setCreateTime(new Date());

        // 设置序号
        Integer maxSequence = aiTutoringMessageMapper.getMaxSequence(message.getTutoringId());
        message.setSequence(maxSequence == null ? 1 : maxSequence + 1);

        // 设置默认值
        if (message.getHasCode() == null) {
            message.setHasCode(false);
        }
        if (message.getHasFormula() == null) {
            message.setHasFormula(false);
        }
        if (message.getIsRead() == null) {
            message.setIsRead(false);
        }

        // 保存消息
        aiTutoringMessageMapper.insert(message);

        // 更新会话消息数量和最后消息时间
        int count = aiTutoringMessageMapper.countByTutoringId(message.getTutoringId());
        aiTutoringMapper.updateMessageCount(message.getTutoringId(), count);

        return message;
    }

    /**
     * 获取会话的消息列表
     * @param tutoringId 会话ID
     * @return 消息列表
     */
    @Override
    public List<AiTutoringMessage> getMessagesByTutoringId(String tutoringId) {
        return aiTutoringMessageMapper.findByTutoringId(tutoringId);
    }

    /**
     * 获取会话的最后一条消息
     * @param tutoringId 会话ID
     * @return 最后一条消息
     */
    @Override
    public AiTutoringMessage getLastMessageByTutoringId(String tutoringId) {
        return aiTutoringMessageMapper.findLastMessageByTutoringId(tutoringId);
    }

    /**
     * 标记会话消息为已读
     * @param tutoringId 会话ID
     * @param role 角色
     * @return 是否标记成功
     */
    @Override
    public boolean markMessagesAsRead(String tutoringId, String role) {
        return aiTutoringMessageMapper.markAsRead(tutoringId, role) > 0;
    }

    /**
     * 获取学生辅导会话统计数据
     * @param studentId 学生ID
     * @return 统计数据
     */
    @Override
    public Map<String, Object> getStudentTutoringStatistics(String studentId) {
        return aiTutoringMapper.getStudentTutoringStatistics(studentId);
    }

    /**
     * 生成辅导会话摘要
     * @param tutoringId 会话ID
     * @return 是否生成成功
     */
    @Override
    @Transactional
    public boolean generateTutoringSummary(String tutoringId) {
        // 获取会话
        AiTutoring tutoring = aiTutoringMapper.selectById(tutoringId);
        if (tutoring == null) {
            return false;
        }

        // 获取会话消息
        List<AiTutoringMessage> messages = aiTutoringMessageMapper.findByTutoringId(tutoringId);
        if (messages.isEmpty()) {
            return false;
        }

        // 构建摘要请求
        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据以下对话内容，生成一个简短的摘要（不超过100字）：\n\n");

        for (AiTutoringMessage message : messages) {
            String role = "assistant".equals(message.getRole()) ? "AI助手" : "学生";
            prompt.append(role).append("：").append(message.getContent()).append("\n");
        }

        // 调用AI生成摘要
        String summary = sparkApiClient.generateText(prompt.toString());

        // 更新会话摘要
        tutoring.setSummary(summary);
        tutoring.setUpdateTime(new Date());

        return aiTutoringMapper.updateById(tutoring) > 0;
    }

    /**
     * 发送AI辅导消息
     * @param tutoringId 会话ID
     * @param content 消息内容
     * @return AI回复的消息
     */
    @Override
    @Transactional
    public AiTutoringMessage sendAiTutoringMessage(String tutoringId, String content) {
        // 获取会话
        AiTutoring tutoring = aiTutoringMapper.selectById(tutoringId);
        if (tutoring == null) {
            return null;
        }

        // 添加用户消息
        AiTutoringMessage userMessage = new AiTutoringMessage();
        userMessage.setTutoringId(tutoringId);
        userMessage.setRole("user");
        userMessage.setContent(content);
        userMessage.setType("text");
        userMessage.setHasCode(false);
        userMessage.setHasFormula(false);
        userMessage.setIsRead(true);

        addMessage(userMessage);

        // 获取会话历史消息
        List<AiTutoringMessage> messages = aiTutoringMessageMapper.findByTutoringId(tutoringId);

        // 构建AI请求上下文
        List<Map<String, String>> context = new ArrayList<>();
        for (AiTutoringMessage message : messages) {
            Map<String, String> messageMap = new HashMap<>();
            messageMap.put("role", message.getRole());
            messageMap.put("content", message.getContent());
            context.add(messageMap);
        }

        // 调用AI生成回复
        String aiReply = sparkApiClient.generateChatResponse(context);

        // 添加AI回复消息
        AiTutoringMessage aiMessage = new AiTutoringMessage();
        aiMessage.setTutoringId(tutoringId);
        aiMessage.setRole("assistant");
        aiMessage.setContent(aiReply);
        aiMessage.setType("text");
        aiMessage.setHasCode(aiReply.contains("```"));
        aiMessage.setHasFormula(aiReply.contains("$") || aiReply.contains("\\(") || aiReply.contains("\\["));
        aiMessage.setIsRead(false);

        return addMessage(aiMessage);
    }

    /**
     * 生成欢迎消息
     * @param type 会话类型
     * @param subjectId 学科ID
     * @return 欢迎消息
     */
    private String generateWelcomeMessage(String type, String subjectId) {
        String subject = subjectId == null ? "" : subjectId;

        switch (type) {
            case "homework_help":
                return "你好！我是你的作业辅导助手。请告诉我你在" + subject + "作业中遇到了什么问题，我会尽力帮助你解决。";
            case "concept_explanation":
                return "你好！我是你的概念讲解助手。请告诉我你想了解" + subject + "中的哪些概念，我会为你详细解释。";
            case "exam_preparation":
                return "你好！我是你的考试准备助手。我可以帮助你复习" + subject + "的知识点，解答疑问，提供练习题。请告诉我你需要什么帮助？";
            case "problem_solving":
                return "你好！我是你的解题辅导助手。请将你在" + subject + "中遇到的难题告诉我，我会一步步引导你思考和解决。";
            case "general":
            default:
                return "你好！我是你的AI学习助手。无论你有什么学习上的问题，都可以向我提问，我会尽力帮助你。";
        }
    }
}
