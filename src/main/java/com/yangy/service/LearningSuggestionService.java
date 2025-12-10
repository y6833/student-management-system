package com.yangy.service;

import com.yangy.entity.LearningPlan;
import com.yangy.entity.LearningPlanItem;
import com.yangy.entity.LearningSuggestion;

import java.util.List;
import java.util.Map;

/**
 * 学习建议服务接口
 */
public interface LearningSuggestionService {
    
    /**
     * 生成学习建议
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 是否生成成功
     */
    boolean generateLearningSuggestions(String studentId, String subjectId);
    
    /**
     * 添加学习建议
     * @param suggestion 学习建议信息
     * @return 是否添加成功
     */
    boolean addLearningSuggestion(LearningSuggestion suggestion);
    
    /**
     * 更新学习建议
     * @param suggestion 学习建议信息
     * @return 是否更新成功
     */
    boolean updateLearningSuggestion(LearningSuggestion suggestion);
    
    /**
     * 删除学习建议
     * @param id 学习建议ID
     * @return 是否删除成功
     */
    boolean deleteLearningSuggestion(String id);
    
    /**
     * 标记学习建议为已读
     * @param id 学习建议ID
     * @return 是否标记成功
     */
    boolean markSuggestionAsRead(String id);
    
    /**
     * 标记学习建议为已执行
     * @param id 学习建议ID
     * @param feedback 执行反馈
     * @return 是否标记成功
     */
    boolean markSuggestionAsImplemented(String id, String feedback);
    
    /**
     * 获取学生学习建议列表
     * @param studentId 学生ID
     * @param suggestionType 建议类型，可为空
     * @param isRead 是否已读，可为空
     * @param isImplemented 是否已执行，可为空
     * @return 学习建议列表
     */
    List<LearningSuggestion> getStudentLearningSuggestions(String studentId, String suggestionType, Boolean isRead, Boolean isImplemented);
    
    /**
     * 获取学生未读的学习建议
     * @param studentId 学生ID
     * @return 未读的学习建议列表
     */
    List<LearningSuggestion> getStudentUnreadSuggestions(String studentId);
    
    /**
     * 获取学生高优先级的学习建议
     * @param studentId 学生ID
     * @param minPriority 最小优先级
     * @return 高优先级的学习建议列表
     */
    List<LearningSuggestion> getStudentHighPrioritySuggestions(String studentId, int minPriority);
    
    /**
     * 创建个性化学习计划
     * @param studentId 学生ID
     * @param subjectIds 学科ID列表，逗号分隔
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param title 计划标题
     * @param description 计划描述
     * @return 学习计划ID
     */
    String createLearningPlan(String studentId, String subjectIds, String startDate, String endDate, String title, String description);
    
    /**
     * 添加学习计划项目
     * @param planItem 计划项目信息
     * @return 是否添加成功
     */
    boolean addLearningPlanItem(LearningPlanItem planItem);
    
    /**
     * 更新学习计划项目
     * @param planItem 计划项目信息
     * @return 是否更新成功
     */
    boolean updateLearningPlanItem(LearningPlanItem planItem);
    
    /**
     * 删除学习计划项目
     * @param id 计划项目ID
     * @return 是否删除成功
     */
    boolean deleteLearningPlanItem(String id);
    
    /**
     * 完成学习计划项目
     * @param id 计划项目ID
     * @param feedback 完成反馈
     * @return 是否完成成功
     */
    boolean completeLearningPlanItem(String id, String feedback);
    
    /**
     * 获取学生学习计划列表
     * @param studentId 学生ID
     * @param status 计划状态，可为空
     * @return 学习计划列表
     */
    List<LearningPlan> getStudentLearningPlans(String studentId, String status);
    
    /**
     * 获取学习计划详情
     * @param planId 计划ID
     * @return 计划详情
     */
    Map<String, Object> getLearningPlanDetails(String planId);
    
    /**
     * 获取学习计划项目列表
     * @param planId 计划ID
     * @param status 项目状态，可为空
     * @return 计划项目列表
     */
    List<LearningPlanItem> getLearningPlanItems(String planId, String status);
    
    /**
     * 更新学习计划状态
     * @param planId 计划ID
     * @param status 计划状态
     * @return 是否更新成功
     */
    boolean updateLearningPlanStatus(String planId, String status);
    
    /**
     * 计算学习计划完成率
     * @param planId 计划ID
     * @return 完成率
     */
    double calculateLearningPlanCompletionRate(String planId);
    
    /**
     * 获取学习方法建议
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param knowledgeId 知识点ID，可为空
     * @return 学习方法建议列表
     */
    List<Map<String, Object>> getLearningMethodSuggestions(String studentId, String subjectId, String knowledgeId);
    
    /**
     * 获取复习重点建议
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param examId 考试ID，可为空
     * @return 复习重点建议
     */
    Map<String, Object> getReviewFocusSuggestions(String studentId, String subjectId, String examId);
    
    /**
     * 生成时间管理计划
     * @param studentId 学生ID
     * @param subjectIds 学科ID列表，逗号分隔
     * @param daysBeforeExam 考试前天数
     * @return 时间管理计划
     */
    Map<String, Object> generateTimeManagementPlan(String studentId, String subjectIds, int daysBeforeExam);
}
