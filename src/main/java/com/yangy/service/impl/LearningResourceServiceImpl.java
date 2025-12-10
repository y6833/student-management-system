package com.yangy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yangy.entity.*;
import com.yangy.mapper.*;
import com.yangy.service.LearningDiagnosisService;
import com.yangy.service.LearningResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学习资源服务实现类
 */
@Service
public class LearningResourceServiceImpl implements LearningResourceService {

    @Autowired
    private LearningResourceMapper learningResourceMapper;

    @Autowired
    private ResourceKnowledgeMapper resourceKnowledgeMapper;

    @Autowired
    private StudentResourceFavoriteMapper studentResourceFavoriteMapper;

    @Autowired
    private StudentResourceLearningMapper studentResourceLearningMapper;

    @Autowired
    private KnowledgePointMapper knowledgePointMapper;

    @Autowired
    private LearningDiagnosisService learningDiagnosisService;

    /**
     * 添加学习资源
     * @param resource 资源信息
     * @return 是否添加成功
     */
    @Override
    @Transactional
    public boolean addLearningResource(LearningResource resource) {
        resource.setId(UUID.randomUUID().toString().replace("-", ""));
        resource.setViewCount(0);
        resource.setRating(new BigDecimal("0"));
        resource.setCreateTime(new Date());
        resource.setUpdateTime(new Date());

        return learningResourceMapper.insert(resource) > 0;
    }

    /**
     * 更新学习资源
     * @param resource 资源信息
     * @return 是否更新成功
     */
    @Override
    @Transactional
    public boolean updateLearningResource(LearningResource resource) {
        resource.setUpdateTime(new Date());

        return learningResourceMapper.updateById(resource) > 0;
    }

    /**
     * 删除学习资源
     * @param id 资源ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    public boolean deleteLearningResource(String id) {
        // 删除资源知识点关联
        QueryWrapper<ResourceKnowledge> resourceKnowledgeQueryWrapper = new QueryWrapper<>();
        resourceKnowledgeQueryWrapper.eq("resource_id", id);
        resourceKnowledgeMapper.delete(resourceKnowledgeQueryWrapper);

        // 删除资源收藏记录
        QueryWrapper<StudentResourceFavorite> favoriteQueryWrapper = new QueryWrapper<>();
        favoriteQueryWrapper.eq("resource_id", id);
        studentResourceFavoriteMapper.delete(favoriteQueryWrapper);

        // 删除资源学习记录
        QueryWrapper<StudentResourceLearning> learningQueryWrapper = new QueryWrapper<>();
        learningQueryWrapper.eq("resource_id", id);
        studentResourceLearningMapper.delete(learningQueryWrapper);

        // 删除资源
        return learningResourceMapper.deleteById(id) > 0;
    }

    /**
     * 获取学习资源详情
     * @param id 资源ID
     * @return 资源详情
     */
    @Override
    public LearningResource getLearningResourceById(String id) {
        return learningResourceMapper.selectById(id);
    }

    /**
     * 获取学习资源列表
     * @param subjectId 学科ID，可为空
     * @param resourceType 资源类型，可为空
     * @param difficultyLevel 难度级别，可为空
     * @param keyword 关键词，可为空
     * @return 资源列表
     */
    @Override
    public List<LearningResource> getLearningResources(String subjectId, String resourceType, Integer difficultyLevel, String keyword) {
        QueryWrapper<LearningResource> queryWrapper = new QueryWrapper<>();

        // 添加查询条件
        if (StringUtils.hasText(subjectId)) {
            queryWrapper.eq("subject_id", subjectId);
        }

        if (StringUtils.hasText(resourceType)) {
            queryWrapper.eq("resource_type", resourceType);
        }

        if (difficultyLevel != null) {
            queryWrapper.eq("difficulty_level", difficultyLevel);
        }

        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                    .like("title", keyword)
                    .or()
                    .like("description", keyword)
                    .or()
                    .like("tags", keyword)
            );
        }

        // 只查询启用的资源
        queryWrapper.eq("status", true);

        // 按更新时间降序排序
        queryWrapper.orderByDesc("update_time");

        return learningResourceMapper.selectList(queryWrapper);
    }

    /**
     * 添加资源知识点关联
     * @param resourceKnowledge 关联信息
     * @return 是否添加成功
     */
    @Override
    @Transactional
    public boolean addResourceKnowledge(ResourceKnowledge resourceKnowledge) {
        resourceKnowledge.setId(UUID.randomUUID().toString().replace("-", ""));
        resourceKnowledge.setCreateTime(new Date());
        resourceKnowledge.setUpdateTime(new Date());

        return resourceKnowledgeMapper.insert(resourceKnowledge) > 0;
    }

    /**
     * 删除资源知识点关联
     * @param id 关联ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    public boolean deleteResourceKnowledge(String id) {
        return resourceKnowledgeMapper.deleteById(id) > 0;
    }

    /**
     * 获取资源关联的知识点
     * @param resourceId 资源ID
     * @return 知识点列表
     */
    @Override
    public List<Map<String, Object>> getResourceKnowledgePoints(String resourceId) {
        return resourceKnowledgeMapper.findKnowledgePointsByResourceId(resourceId);
    }

    /**
     * 获取知识点关联的资源
     * @param knowledgeId 知识点ID
     * @return 资源列表
     */
    @Override
    public List<LearningResource> getKnowledgeResources(String knowledgeId) {
        return resourceKnowledgeMapper.findResourcesByKnowledgeId(knowledgeId);
    }

    /**
     * 收藏学习资源
     * @param favorite 收藏信息
     * @return 是否收藏成功
     */
    @Override
    @Transactional
    public boolean favoriteResource(StudentResourceFavorite favorite) {
        // 检查是否已收藏
        QueryWrapper<StudentResourceFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", favorite.getStudentId())
                .eq("resource_id", favorite.getResourceId());

        StudentResourceFavorite existingFavorite = studentResourceFavoriteMapper.selectOne(queryWrapper);

        if (existingFavorite != null) {
            // 已收藏，更新收藏信息
            existingFavorite.setRemark(favorite.getRemark());
            existingFavorite.setGroupName(favorite.getGroupName());
            existingFavorite.setUpdateTime(new Date());

            return studentResourceFavoriteMapper.updateById(existingFavorite) > 0;
        } else {
            // 未收藏，添加收藏
            favorite.setId(UUID.randomUUID().toString().replace("-", ""));
            favorite.setFavoriteTime(new Date());
            favorite.setCreateTime(new Date());
            favorite.setUpdateTime(new Date());

            return studentResourceFavoriteMapper.insert(favorite) > 0;
        }
    }

    /**
     * 取消收藏学习资源
     * @param studentId 学生ID
     * @param resourceId 资源ID
     * @return 是否取消成功
     */
    @Override
    @Transactional
    public boolean unfavoriteResource(String studentId, String resourceId) {
        QueryWrapper<StudentResourceFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId)
                .eq("resource_id", resourceId);

        return studentResourceFavoriteMapper.delete(queryWrapper) > 0;
    }

    /**
     * 获取学生收藏的资源列表
     * @param studentId 学生ID
     * @param groupName 分组名称，可为空
     * @return 收藏的资源列表
     */
    @Override
    public List<Map<String, Object>> getStudentFavoriteResources(String studentId, String groupName) {
        return studentResourceFavoriteMapper.findStudentFavoriteResources(studentId, groupName);
    }

    /**
     * 记录学习资源学习情况
     * @param learning 学习记录
     * @return 是否记录成功
     */
    @Override
    @Transactional
    public boolean recordResourceLearning(StudentResourceLearning learning) {
        // 检查是否已有学习记录
        QueryWrapper<StudentResourceLearning> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", learning.getStudentId())
                .eq("resource_id", learning.getResourceId())
                .eq("is_completed", false);

        StudentResourceLearning existingLearning = studentResourceLearningMapper.selectOne(queryWrapper);

        if (existingLearning != null) {
            // 已有学习记录，更新学习记录
            existingLearning.setStartTime(learning.getStartTime());
            existingLearning.setEndTime(learning.getEndTime());
            existingLearning.setDuration(learning.getDuration());
            existingLearning.setProgress(learning.getProgress());
            existingLearning.setIsCompleted(learning.getIsCompleted());

            if (learning.getIsCompleted()) {
                existingLearning.setCompletionTime(new Date());
            }

            existingLearning.setUpdateTime(new Date());

            return studentResourceLearningMapper.updateById(existingLearning) > 0;
        } else {
            // 未有学习记录，添加学习记录
            learning.setId(UUID.randomUUID().toString().replace("-", ""));

            if (learning.getIsCompleted()) {
                learning.setCompletionTime(new Date());
            }

            learning.setCreateTime(new Date());
            learning.setUpdateTime(new Date());

            return studentResourceLearningMapper.insert(learning) > 0;
        }
    }

    /**
     * 更新学习资源学习进度
     * @param id 记录ID
     * @param progress 学习进度
     * @param isCompleted 是否完成
     * @return 是否更新成功
     */
    @Override
    @Transactional
    public boolean updateLearningProgress(String id, Integer progress, Boolean isCompleted) {
        StudentResourceLearning learning = studentResourceLearningMapper.selectById(id);

        if (learning == null) {
            return false;
        }

        learning.setProgress(progress);
        learning.setIsCompleted(isCompleted);

        if (isCompleted) {
            learning.setCompletionTime(new Date());
        }

        learning.setUpdateTime(new Date());

        return studentResourceLearningMapper.updateById(learning) > 0;
    }

    /**
     * 提交学习资源评分和反馈
     * @param id 记录ID
     * @param rating 评分
     * @param feedback 反馈
     * @return 是否提交成功
     */
    @Override
    @Transactional
    public boolean submitLearningFeedback(String id, Integer rating, String feedback) {
        StudentResourceLearning learning = studentResourceLearningMapper.selectById(id);

        if (learning == null) {
            return false;
        }

        learning.setRating(rating);
        learning.setFeedback(feedback);
        learning.setUpdateTime(new Date());

        boolean success = studentResourceLearningMapper.updateById(learning) > 0;

        if (success && rating != null) {
            // 更新资源的评分
            LearningResource resource = learningResourceMapper.selectById(learning.getResourceId());

            if (resource != null) {
                // 获取资源的所有评分记录
                QueryWrapper<StudentResourceLearning> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("resource_id", resource.getId())
                        .isNotNull("rating");

                List<StudentResourceLearning> ratingRecords = studentResourceLearningMapper.selectList(queryWrapper);

                if (!ratingRecords.isEmpty()) {
                    // 计算平均评分
                    double averageRating = ratingRecords.stream()
                            .mapToInt(StudentResourceLearning::getRating)
                            .average()
                            .orElse(0);

                    resource.setRating(new BigDecimal(averageRating));
                    resource.setUpdateTime(new Date());

                    learningResourceMapper.updateById(resource);
                }
            }
        }

        return success;
    }

    /**
     * 获取学生的资源学习记录
     * @param studentId 学生ID
     * @param isCompleted 是否完成，可为空
     * @return 学习记录列表
     */
    @Override
    public List<Map<String, Object>> getStudentLearningRecords(String studentId, Boolean isCompleted) {
        return studentResourceLearningMapper.findStudentLearningRecords(studentId, isCompleted);
    }

    /**
     * 获取资源的学习统计数据
     * @param resourceId 资源ID
     * @return 统计数据
     */
    @Override
    public Map<String, Object> getResourceStatistics(String resourceId) {
        Map<String, Object> statistics = new HashMap<>();

        // 获取资源信息
        LearningResource resource = learningResourceMapper.selectById(resourceId);

        if (resource == null) {
            return statistics;
        }

        // 获取学习人数
        QueryWrapper<StudentResourceLearning> learningQueryWrapper = new QueryWrapper<>();
        learningQueryWrapper.eq("resource_id", resourceId)
                .select("DISTINCT student_id");

        Long learnerCountLong = studentResourceLearningMapper.selectCount(learningQueryWrapper);
        int learnerCount = learnerCountLong != null ? learnerCountLong.intValue() : 0;

        // 获取完成人数
        QueryWrapper<StudentResourceLearning> completedQueryWrapper = new QueryWrapper<>();
        completedQueryWrapper.eq("resource_id", resourceId)
                .eq("is_completed", true)
                .select("DISTINCT student_id");

        Long completedCountLong = studentResourceLearningMapper.selectCount(completedQueryWrapper);
        int completedCount = completedCountLong != null ? completedCountLong.intValue() : 0;

        // 获取收藏人数
        QueryWrapper<StudentResourceFavorite> favoriteQueryWrapper = new QueryWrapper<>();
        favoriteQueryWrapper.eq("resource_id", resourceId)
                .select("DISTINCT student_id");

        Long favoriteCountLong = studentResourceFavoriteMapper.selectCount(favoriteQueryWrapper);
        int favoriteCount = favoriteCountLong != null ? favoriteCountLong.intValue() : 0;

        // 计算完成率
        double completionRate = learnerCount > 0 ? (double) completedCount / learnerCount * 100 : 0;

        // 构建统计数据
        statistics.put("resourceId", resourceId);
        statistics.put("title", resource.getTitle());
        statistics.put("viewCount", resource.getViewCount());
        statistics.put("rating", resource.getRating());
        statistics.put("learnerCount", learnerCount);
        statistics.put("completedCount", completedCount);
        statistics.put("favoriteCount", favoriteCount);
        statistics.put("completionRate", completionRate);

        return statistics;
    }

    /**
     * 基于学生薄弱环节推荐学习资源
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 推荐的资源列表
     */
    @Override
    public List<Map<String, Object>> recommendResourcesByWeakPoints(String studentId, String subjectId, int limit) {
        // 获取学生薄弱环节
        List<Map<String, Object>> weakPoints = learningDiagnosisService.identifyWeakPoints(studentId, subjectId);

        if (weakPoints.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取薄弱环节的知识点ID列表
        List<String> weakKnowledgeIds = weakPoints.stream()
                .map(wp -> (String) wp.get("knowledgeId"))
                .collect(Collectors.toList());

        // 获取这些知识点关联的资源
        List<LearningResource> recommendedResources = new ArrayList<>();

        for (String knowledgeId : weakKnowledgeIds) {
            List<LearningResource> resources = getKnowledgeResources(knowledgeId);
            recommendedResources.addAll(resources);

            if (recommendedResources.size() >= limit) {
                break;
            }
        }

        // 去重
        recommendedResources = recommendedResources.stream()
                .distinct()
                .limit(limit)
                .collect(Collectors.toList());

        // 转换为Map列表
        List<Map<String, Object>> result = new ArrayList<>();

        for (LearningResource resource : recommendedResources) {
            Map<String, Object> resourceMap = new HashMap<>();
            resourceMap.put("resource", resource);

            // 获取资源关联的知识点
            List<Map<String, Object>> knowledgePoints = getResourceKnowledgePoints(resource.getId());
            resourceMap.put("knowledgePoints", knowledgePoints);

            // 获取推荐理由
            String reason = "针对您的薄弱环节：";
            List<String> knowledgeNames = knowledgePoints.stream()
                    .map(kp -> (String) kp.get("name"))
                    .collect(Collectors.toList());

            reason += String.join("、", knowledgeNames);

            resourceMap.put("recommendReason", reason);

            result.add(resourceMap);
        }

        return result;
    }

    /**
     * 基于学生学习历史推荐学习资源
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 推荐的资源列表
     */
    @Override
    public List<Map<String, Object>> recommendResourcesByHistory(String studentId, int limit) {
        // 获取学生已学习的资源
        List<Map<String, Object>> learningRecords = getStudentLearningRecords(studentId, true);

        if (learningRecords.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取学生已学习资源的知识点
        Set<String> learnedKnowledgeIds = new HashSet<>();

        for (Map<String, Object> record : learningRecords) {
            String resourceId = (String) record.get("resourceId");
            List<Map<String, Object>> knowledgePoints = getResourceKnowledgePoints(resourceId);

            for (Map<String, Object> kp : knowledgePoints) {
                learnedKnowledgeIds.add((String) kp.get("id"));
            }
        }

        // 获取相关知识点
        Set<String> relatedKnowledgeIds = new HashSet<>();

        for (String knowledgeId : learnedKnowledgeIds) {
            // 获取知识点的关联知识点
            List<Map<String, Object>> relatedKnowledgePoints = knowledgePointMapper.findRelatedKnowledgePoints(knowledgeId);

            for (Map<String, Object> kp : relatedKnowledgePoints) {
                relatedKnowledgeIds.add((String) kp.get("id"));
            }
        }

        // 移除已学习的知识点
        relatedKnowledgeIds.removeAll(learnedKnowledgeIds);

        // 获取相关知识点的资源
        List<LearningResource> recommendedResources = new ArrayList<>();

        for (String knowledgeId : relatedKnowledgeIds) {
            List<LearningResource> resources = getKnowledgeResources(knowledgeId);
            recommendedResources.addAll(resources);

            if (recommendedResources.size() >= limit) {
                break;
            }
        }

        // 去重
        recommendedResources = recommendedResources.stream()
                .distinct()
                .limit(limit)
                .collect(Collectors.toList());

        // 转换为Map列表
        List<Map<String, Object>> result = new ArrayList<>();

        for (LearningResource resource : recommendedResources) {
            Map<String, Object> resourceMap = new HashMap<>();
            resourceMap.put("resource", resource);

            // 获取资源关联的知识点
            List<Map<String, Object>> knowledgePoints = getResourceKnowledgePoints(resource.getId());
            resourceMap.put("knowledgePoints", knowledgePoints);

            // 获取推荐理由
            resourceMap.put("recommendReason", "基于您的学习历史推荐");

            result.add(resourceMap);
        }

        return result;
    }

    /**
     * 基于学生兴趣推荐学习资源
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 推荐的资源列表
     */
    @Override
    public List<Map<String, Object>> recommendResourcesByInterest(String studentId, int limit) {
        // 获取学生收藏的资源
        List<Map<String, Object>> favoriteResources = getStudentFavoriteResources(studentId, null);

        if (favoriteResources.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取学生收藏资源的标签
        Map<String, Integer> tagFrequency = new HashMap<>();

        for (Map<String, Object> resource : favoriteResources) {
            String tags = (String) resource.get("tags");

            if (StringUtils.hasText(tags)) {
                String[] tagArray = tags.split(",");

                for (String tag : tagArray) {
                    tagFrequency.put(tag, tagFrequency.getOrDefault(tag, 0) + 1);
                }
            }
        }

        // 获取最常见的标签
        List<String> commonTags = tagFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 获取包含这些标签的资源
        List<LearningResource> recommendedResources = new ArrayList<>();

        for (String tag : commonTags) {
            QueryWrapper<LearningResource> queryWrapper = new QueryWrapper<>();
            queryWrapper.like("tags", tag)
                    .eq("status", true);

            List<LearningResource> resources = learningResourceMapper.selectList(queryWrapper);
            recommendedResources.addAll(resources);

            if (recommendedResources.size() >= limit) {
                break;
            }
        }

        // 去重
        recommendedResources = recommendedResources.stream()
                .distinct()
                .limit(limit)
                .collect(Collectors.toList());

        // 转换为Map列表
        List<Map<String, Object>> result = new ArrayList<>();

        for (LearningResource resource : recommendedResources) {
            Map<String, Object> resourceMap = new HashMap<>();
            resourceMap.put("resource", resource);

            // 获取资源关联的知识点
            List<Map<String, Object>> knowledgePoints = getResourceKnowledgePoints(resource.getId());
            resourceMap.put("knowledgePoints", knowledgePoints);

            // 获取推荐理由
            resourceMap.put("recommendReason", "基于您的兴趣推荐");

            result.add(resourceMap);
        }

        return result;
    }

    /**
     * 获取热门学习资源
     * @param subjectId 学科ID，可为空
     * @param limit 限制数量
     * @return 热门资源列表
     */
    @Override
    public List<LearningResource> getHotResources(String subjectId, int limit) {
        QueryWrapper<LearningResource> queryWrapper = new QueryWrapper<>();

        if (StringUtils.hasText(subjectId)) {
            queryWrapper.eq("subject_id", subjectId);
        }

        queryWrapper.eq("status", true)
                .orderByDesc("view_count")
                .last("LIMIT " + limit);

        return learningResourceMapper.selectList(queryWrapper);
    }

    /**
     * 获取最新学习资源
     * @param subjectId 学科ID，可为空
     * @param limit 限制数量
     * @return 最新资源列表
     */
    @Override
    public List<LearningResource> getLatestResources(String subjectId, int limit) {
        QueryWrapper<LearningResource> queryWrapper = new QueryWrapper<>();

        if (StringUtils.hasText(subjectId)) {
            queryWrapper.eq("subject_id", subjectId);
        }

        queryWrapper.eq("status", true)
                .orderByDesc("create_time")
                .last("LIMIT " + limit);

        return learningResourceMapper.selectList(queryWrapper);
    }

    /**
     * 获取高评分学习资源
     * @param subjectId 学科ID，可为空
     * @param limit 限制数量
     * @return 高评分资源列表
     */
    @Override
    public List<LearningResource> getTopRatedResources(String subjectId, int limit) {
        QueryWrapper<LearningResource> queryWrapper = new QueryWrapper<>();

        if (StringUtils.hasText(subjectId)) {
            queryWrapper.eq("subject_id", subjectId);
        }

        queryWrapper.eq("status", true)
                .orderByDesc("rating")
                .last("LIMIT " + limit);

        return learningResourceMapper.selectList(queryWrapper);
    }
}
