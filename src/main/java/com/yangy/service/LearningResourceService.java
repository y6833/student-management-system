package com.yangy.service;

import com.yangy.entity.LearningResource;
import com.yangy.entity.ResourceKnowledge;
import com.yangy.entity.StudentResourceFavorite;
import com.yangy.entity.StudentResourceLearning;

import java.util.List;
import java.util.Map;

/**
 * 学习资源服务接口
 */
public interface LearningResourceService {
    
    /**
     * 添加学习资源
     * @param resource 资源信息
     * @return 是否添加成功
     */
    boolean addLearningResource(LearningResource resource);
    
    /**
     * 更新学习资源
     * @param resource 资源信息
     * @return 是否更新成功
     */
    boolean updateLearningResource(LearningResource resource);
    
    /**
     * 删除学习资源
     * @param id 资源ID
     * @return 是否删除成功
     */
    boolean deleteLearningResource(String id);
    
    /**
     * 获取学习资源详情
     * @param id 资源ID
     * @return 资源详情
     */
    LearningResource getLearningResourceById(String id);
    
    /**
     * 获取学习资源列表
     * @param subjectId 学科ID，可为空
     * @param resourceType 资源类型，可为空
     * @param difficultyLevel 难度级别，可为空
     * @param keyword 关键词，可为空
     * @return 资源列表
     */
    List<LearningResource> getLearningResources(String subjectId, String resourceType, Integer difficultyLevel, String keyword);
    
    /**
     * 添加资源知识点关联
     * @param resourceKnowledge 关联信息
     * @return 是否添加成功
     */
    boolean addResourceKnowledge(ResourceKnowledge resourceKnowledge);
    
    /**
     * 删除资源知识点关联
     * @param id 关联ID
     * @return 是否删除成功
     */
    boolean deleteResourceKnowledge(String id);
    
    /**
     * 获取资源关联的知识点
     * @param resourceId 资源ID
     * @return 知识点列表
     */
    List<Map<String, Object>> getResourceKnowledgePoints(String resourceId);
    
    /**
     * 获取知识点关联的资源
     * @param knowledgeId 知识点ID
     * @return 资源列表
     */
    List<LearningResource> getKnowledgeResources(String knowledgeId);
    
    /**
     * 收藏学习资源
     * @param favorite 收藏信息
     * @return 是否收藏成功
     */
    boolean favoriteResource(StudentResourceFavorite favorite);
    
    /**
     * 取消收藏学习资源
     * @param studentId 学生ID
     * @param resourceId 资源ID
     * @return 是否取消成功
     */
    boolean unfavoriteResource(String studentId, String resourceId);
    
    /**
     * 获取学生收藏的资源列表
     * @param studentId 学生ID
     * @param groupName 分组名称，可为空
     * @return 收藏的资源列表
     */
    List<Map<String, Object>> getStudentFavoriteResources(String studentId, String groupName);
    
    /**
     * 记录学习资源学习情况
     * @param learning 学习记录
     * @return 是否记录成功
     */
    boolean recordResourceLearning(StudentResourceLearning learning);
    
    /**
     * 更新学习资源学习进度
     * @param id 记录ID
     * @param progress 学习进度
     * @param isCompleted 是否完成
     * @return 是否更新成功
     */
    boolean updateLearningProgress(String id, Integer progress, Boolean isCompleted);
    
    /**
     * 提交学习资源评分和反馈
     * @param id 记录ID
     * @param rating 评分
     * @param feedback 反馈
     * @return 是否提交成功
     */
    boolean submitLearningFeedback(String id, Integer rating, String feedback);
    
    /**
     * 获取学生的资源学习记录
     * @param studentId 学生ID
     * @param isCompleted 是否完成，可为空
     * @return 学习记录列表
     */
    List<Map<String, Object>> getStudentLearningRecords(String studentId, Boolean isCompleted);
    
    /**
     * 获取资源的学习统计数据
     * @param resourceId 资源ID
     * @return 统计数据
     */
    Map<String, Object> getResourceStatistics(String resourceId);
    
    /**
     * 基于学生薄弱环节推荐学习资源
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 推荐的资源列表
     */
    List<Map<String, Object>> recommendResourcesByWeakPoints(String studentId, String subjectId, int limit);
    
    /**
     * 基于学生学习历史推荐学习资源
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 推荐的资源列表
     */
    List<Map<String, Object>> recommendResourcesByHistory(String studentId, int limit);
    
    /**
     * 基于学生兴趣推荐学习资源
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 推荐的资源列表
     */
    List<Map<String, Object>> recommendResourcesByInterest(String studentId, int limit);
    
    /**
     * 获取热门学习资源
     * @param subjectId 学科ID，可为空
     * @param limit 限制数量
     * @return 热门资源列表
     */
    List<LearningResource> getHotResources(String subjectId, int limit);
    
    /**
     * 获取最新学习资源
     * @param subjectId 学科ID，可为空
     * @param limit 限制数量
     * @return 最新资源列表
     */
    List<LearningResource> getLatestResources(String subjectId, int limit);
    
    /**
     * 获取高评分学习资源
     * @param subjectId 学科ID，可为空
     * @param limit 限制数量
     * @return 高评分资源列表
     */
    List<LearningResource> getTopRatedResources(String subjectId, int limit);
}
