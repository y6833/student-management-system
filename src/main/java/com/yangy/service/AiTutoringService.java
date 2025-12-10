package com.yangy.service;

import com.yangy.entity.AiTutoring;
import com.yangy.entity.AiTutoringMessage;

import java.util.List;
import java.util.Map;

/**
 * AI辅导服务接口
 */
public interface AiTutoringService {
    
    /**
     * 创建辅导会话
     * @param aiTutoring 辅导会话
     * @return 创建的辅导会话
     */
    AiTutoring createTutoring(AiTutoring aiTutoring);
    
    /**
     * 获取辅导会话
     * @param id 会话ID
     * @return 辅导会话
     */
    AiTutoring getTutoringById(String id);
    
    /**
     * 获取学生的辅导会话列表
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 辅导会话列表
     */
    List<AiTutoring> getStudentTutorings(String studentId, int limit);
    
    /**
     * 获取学生的活跃辅导会话
     * @param studentId 学生ID
     * @return 活跃辅导会话列表
     */
    List<AiTutoring> getStudentActiveTutorings(String studentId);
    
    /**
     * 获取学生的已完成辅导会话
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 已完成辅导会话列表
     */
    List<AiTutoring> getStudentCompletedTutorings(String studentId, int limit);
    
    /**
     * 获取学生的特定类型辅导会话
     * @param studentId 学生ID
     * @param type 会话类型
     * @param limit 限制数量
     * @return 特定类型辅导会话列表
     */
    List<AiTutoring> getStudentTutoringsByType(String studentId, String type, int limit);
    
    /**
     * 获取学生的特定学科辅导会话
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 特定学科辅导会话列表
     */
    List<AiTutoring> getStudentTutoringsBySubject(String studentId, String subjectId, int limit);
    
    /**
     * 更新辅导会话
     * @param aiTutoring 辅导会话
     * @return 是否更新成功
     */
    boolean updateTutoring(AiTutoring aiTutoring);
    
    /**
     * 更新辅导会话状态
     * @param id 会话ID
     * @param status 状态
     * @return 是否更新成功
     */
    boolean updateTutoringStatus(String id, String status);
    
    /**
     * 删除辅导会话
     * @param id 会话ID
     * @return 是否删除成功
     */
    boolean deleteTutoring(String id);
    
    /**
     * 添加辅导消息
     * @param message 辅导消息
     * @return 添加的辅导消息
     */
    AiTutoringMessage addMessage(AiTutoringMessage message);
    
    /**
     * 获取会话的消息列表
     * @param tutoringId 会话ID
     * @return 消息列表
     */
    List<AiTutoringMessage> getMessagesByTutoringId(String tutoringId);
    
    /**
     * 获取会话的最后一条消息
     * @param tutoringId 会话ID
     * @return 最后一条消息
     */
    AiTutoringMessage getLastMessageByTutoringId(String tutoringId);
    
    /**
     * 标记会话消息为已读
     * @param tutoringId 会话ID
     * @param role 角色
     * @return 是否标记成功
     */
    boolean markMessagesAsRead(String tutoringId, String role);
    
    /**
     * 获取学生辅导会话统计数据
     * @param studentId 学生ID
     * @return 统计数据
     */
    Map<String, Object> getStudentTutoringStatistics(String studentId);
    
    /**
     * 生成辅导会话摘要
     * @param tutoringId 会话ID
     * @return 是否生成成功
     */
    boolean generateTutoringSummary(String tutoringId);
    
    /**
     * 发送AI辅导消息
     * @param tutoringId 会话ID
     * @param content 消息内容
     * @return AI回复的消息
     */
    AiTutoringMessage sendAiTutoringMessage(String tutoringId, String content);
}
