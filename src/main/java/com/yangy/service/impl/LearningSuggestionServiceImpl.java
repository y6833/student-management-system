package com.yangy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yangy.entity.*;
import com.yangy.mapper.*;
import com.yangy.service.KnowledgePointService;
import com.yangy.service.LearningDiagnosisService;
import com.yangy.service.LearningSuggestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学习建议服务实现类
 */
@Service
public class LearningSuggestionServiceImpl implements LearningSuggestionService {

    @Autowired
    private LearningSuggestionMapper learningSuggestionMapper;
    
    @Autowired
    private LearningPlanMapper learningPlanMapper;
    
    @Autowired
    private LearningPlanItemMapper learningPlanItemMapper;
    
    @Autowired
    private LearningMethodSuggestionMapper learningMethodSuggestionMapper;
    
    @Autowired
    private LearningResourceMapper learningResourceMapper;
    
    @Autowired
    private StudentLearningStyleMapper studentLearningStyleMapper;
    
    @Autowired
    private KnowledgePointService knowledgePointService;
    
    @Autowired
    private LearningDiagnosisService learningDiagnosisService;
    
    /**
     * 生成学习建议
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 是否生成成功
     */
    @Override
    @Transactional
    public boolean generateLearningSuggestions(String studentId, String subjectId) {
        // 1. 识别薄弱环节
        List<Map<String, Object>> weakPoints = learningDiagnosisService.identifyWeakPoints(studentId, subjectId);
        
        // 2. 为每个薄弱环节生成建议
        for (Map<String, Object> weakPoint : weakPoints) {
            String knowledgeId = (String) weakPoint.get("knowledgeId");
            String knowledgeName = (String) weakPoint.get("knowledgeName");
            
            // 创建薄弱环节建议
            LearningSuggestion suggestion = new LearningSuggestion();
            suggestion.setId(UUID.randomUUID().toString().replace("-", ""));
            suggestion.setStudentId(studentId);
            suggestion.setTitle("加强学习: " + knowledgeName);
            suggestion.setContent("你在知识点 \"" + knowledgeName + "\" 的掌握度较低，建议重点复习该知识点，并完成相关练习。");
            suggestion.setSuggestionType("weak_point");
            suggestion.setSubjectId(subjectId);
            suggestion.setKnowledgeId(knowledgeId);
            suggestion.setPriority((int) weakPoint.get("priority"));
            suggestion.setIsRead(false);
            suggestion.setIsImplemented(false);
            suggestion.setCreateTime(new Date());
            suggestion.setUpdateTime(new Date());
            
            learningSuggestionMapper.insert(suggestion);
        }
        
        // 3. 生成学习方法建议
        List<Map<String, Object>> methodSuggestions = getLearningMethodSuggestions(studentId, subjectId, null);
        
        for (Map<String, Object> methodSuggestion : methodSuggestions) {
            LearningSuggestion suggestion = new LearningSuggestion();
            suggestion.setId(UUID.randomUUID().toString().replace("-", ""));
            suggestion.setStudentId(studentId);
            suggestion.setTitle("学习方法: " + methodSuggestion.get("title"));
            suggestion.setContent((String) methodSuggestion.get("content"));
            suggestion.setSuggestionType("method");
            suggestion.setSubjectId(subjectId);
            suggestion.setPriority(2); // 中等优先级
            suggestion.setIsRead(false);
            suggestion.setIsImplemented(false);
            suggestion.setCreateTime(new Date());
            suggestion.setUpdateTime(new Date());
            
            learningSuggestionMapper.insert(suggestion);
        }
        
        // 4. 生成学习资源建议
        List<LearningResource> resources = learningResourceMapper.findBySubjectId(subjectId);
        
        // 筛选出推荐的资源
        List<LearningResource> recommendedResources = resources.stream()
                .filter(LearningResource::getIsRecommended)
                .limit(3)
                .collect(Collectors.toList());
        
        for (LearningResource resource : recommendedResources) {
            LearningSuggestion suggestion = new LearningSuggestion();
            suggestion.setId(UUID.randomUUID().toString().replace("-", ""));
            suggestion.setStudentId(studentId);
            suggestion.setTitle("推荐资源: " + resource.getTitle());
            suggestion.setContent("推荐你学习资源 \"" + resource.getTitle() + "\": " + resource.getDescription());
            suggestion.setSuggestionType("resource");
            suggestion.setSubjectId(subjectId);
            suggestion.setPriority(1); // 低优先级
            suggestion.setIsRead(false);
            suggestion.setIsImplemented(false);
            suggestion.setCreateTime(new Date());
            suggestion.setUpdateTime(new Date());
            
            learningSuggestionMapper.insert(suggestion);
        }
        
        return true;
    }
    
    /**
     * 添加学习建议
     * @param suggestion 学习建议信息
     * @return 是否添加成功
     */
    @Override
    @Transactional
    public boolean addLearningSuggestion(LearningSuggestion suggestion) {
        suggestion.setId(UUID.randomUUID().toString().replace("-", ""));
        suggestion.setIsRead(false);
        suggestion.setIsImplemented(false);
        suggestion.setCreateTime(new Date());
        suggestion.setUpdateTime(new Date());
        
        return learningSuggestionMapper.insert(suggestion) > 0;
    }
    
    /**
     * 更新学习建议
     * @param suggestion 学习建议信息
     * @return 是否更新成功
     */
    @Override
    @Transactional
    public boolean updateLearningSuggestion(LearningSuggestion suggestion) {
        suggestion.setUpdateTime(new Date());
        
        return learningSuggestionMapper.updateById(suggestion) > 0;
    }
    
    /**
     * 删除学习建议
     * @param id 学习建议ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    public boolean deleteLearningSuggestion(String id) {
        return learningSuggestionMapper.deleteById(id) > 0;
    }
    
    /**
     * 标记学习建议为已读
     * @param id 学习建议ID
     * @return 是否标记成功
     */
    @Override
    @Transactional
    public boolean markSuggestionAsRead(String id) {
        LearningSuggestion suggestion = learningSuggestionMapper.selectById(id);
        
        if (suggestion == null) {
            return false;
        }
        
        suggestion.setIsRead(true);
        suggestion.setReadTime(new Date());
        suggestion.setUpdateTime(new Date());
        
        return learningSuggestionMapper.updateById(suggestion) > 0;
    }
    
    /**
     * 标记学习建议为已执行
     * @param id 学习建议ID
     * @param feedback 执行反馈
     * @return 是否标记成功
     */
    @Override
    @Transactional
    public boolean markSuggestionAsImplemented(String id, String feedback) {
        LearningSuggestion suggestion = learningSuggestionMapper.selectById(id);
        
        if (suggestion == null) {
            return false;
        }
        
        suggestion.setIsImplemented(true);
        suggestion.setFeedback(feedback);
        suggestion.setUpdateTime(new Date());
        
        return learningSuggestionMapper.updateById(suggestion) > 0;
    }
    
    /**
     * 获取学生学习建议列表
     * @param studentId 学生ID
     * @param suggestionType 建议类型，可为空
     * @param isRead 是否已读，可为空
     * @param isImplemented 是否已执行，可为空
     * @return 学习建议列表
     */
    @Override
    public List<LearningSuggestion> getStudentLearningSuggestions(String studentId, String suggestionType, Boolean isRead, Boolean isImplemented) {
        QueryWrapper<LearningSuggestion> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);
        
        if (suggestionType != null && !suggestionType.isEmpty()) {
            queryWrapper.eq("suggestion_type", suggestionType);
        }
        
        if (isRead != null) {
            queryWrapper.eq("is_read", isRead);
        }
        
        if (isImplemented != null) {
            queryWrapper.eq("is_implemented", isImplemented);
        }
        
        queryWrapper.orderByDesc("priority", "create_time");
        
        return learningSuggestionMapper.selectList(queryWrapper);
    }
    
    /**
     * 获取学生未读的学习建议
     * @param studentId 学生ID
     * @return 未读的学习建议列表
     */
    @Override
    public List<LearningSuggestion> getStudentUnreadSuggestions(String studentId) {
        return learningSuggestionMapper.findUnreadSuggestions(studentId);
    }
    
    /**
     * 获取学生高优先级的学习建议
     * @param studentId 学生ID
     * @param minPriority 最小优先级
     * @return 高优先级的学习建议列表
     */
    @Override
    public List<LearningSuggestion> getStudentHighPrioritySuggestions(String studentId, int minPriority) {
        return learningSuggestionMapper.findHighPrioritySuggestions(studentId, minPriority);
    }
    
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
    @Override
    @Transactional
    public String createLearningPlan(String studentId, String subjectIds, String startDate, String endDate, String title, String description) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        try {
            Date start = dateFormat.parse(startDate);
            Date end = dateFormat.parse(endDate);
            
            LearningPlan plan = new LearningPlan();
            plan.setId(UUID.randomUUID().toString().replace("-", ""));
            plan.setStudentId(studentId);
            plan.setTitle(title);
            plan.setDescription(description);
            plan.setStartDate(start);
            plan.setEndDate(end);
            plan.setSubjectIds(subjectIds);
            plan.setStatus("active");
            plan.setCompletionRate(BigDecimal.ZERO);
            plan.setCreateTime(new Date());
            plan.setUpdateTime(new Date());
            
            learningPlanMapper.insert(plan);
            
            return plan.getId();
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 添加学习计划项目
     * @param planItem 计划项目信息
     * @return 是否添加成功
     */
    @Override
    @Transactional
    public boolean addLearningPlanItem(LearningPlanItem planItem) {
        planItem.setId(UUID.randomUUID().toString().replace("-", ""));
        planItem.setStatus("pending");
        planItem.setCreateTime(new Date());
        planItem.setUpdateTime(new Date());
        
        return learningPlanItemMapper.insert(planItem) > 0;
    }
    
    /**
     * 更新学习计划项目
     * @param planItem 计划项目信息
     * @return 是否更新成功
     */
    @Override
    @Transactional
    public boolean updateLearningPlanItem(LearningPlanItem planItem) {
        planItem.setUpdateTime(new Date());
        
        return learningPlanItemMapper.updateById(planItem) > 0;
    }
    
    /**
     * 删除学习计划项目
     * @param id 计划项目ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    public boolean deleteLearningPlanItem(String id) {
        return learningPlanItemMapper.deleteById(id) > 0;
    }
    
    /**
     * 完成学习计划项目
     * @param id 计划项目ID
     * @param feedback 完成反馈
     * @return 是否完成成功
     */
    @Override
    @Transactional
    public boolean completeLearningPlanItem(String id, String feedback) {
        LearningPlanItem planItem = learningPlanItemMapper.selectById(id);
        
        if (planItem == null) {
            return false;
        }
        
        planItem.setStatus("completed");
        planItem.setCompletionTime(new Date());
        planItem.setFeedback(feedback);
        planItem.setUpdateTime(new Date());
        
        boolean success = learningPlanItemMapper.updateById(planItem) > 0;
        
        if (success) {
            // 更新学习计划的完成率
            double completionRate = calculateLearningPlanCompletionRate(planItem.getPlanId());
            
            LearningPlan plan = learningPlanMapper.selectById(planItem.getPlanId());
            plan.setCompletionRate(new BigDecimal(completionRate).setScale(2, RoundingMode.HALF_UP));
            plan.setUpdateTime(new Date());
            
            learningPlanMapper.updateById(plan);
        }
        
        return success;
    }
    
    /**
     * 获取学生学习计划列表
     * @param studentId 学生ID
     * @param status 计划状态，可为空
     * @return 学习计划列表
     */
    @Override
    public List<LearningPlan> getStudentLearningPlans(String studentId, String status) {
        QueryWrapper<LearningPlan> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("create_time");
        
        return learningPlanMapper.selectList(queryWrapper);
    }
    
    /**
     * 获取学习计划详情
     * @param planId 计划ID
     * @return 计划详情
     */
    @Override
    public Map<String, Object> getLearningPlanDetails(String planId) {
        LearningPlan plan = learningPlanMapper.selectById(planId);
        
        if (plan == null) {
            return null;
        }
        
        // 获取计划项目列表
        List<LearningPlanItem> planItems = getLearningPlanItems(planId, null);
        
        // 统计各状态的项目数量
        long pendingCount = planItems.stream().filter(item -> "pending".equals(item.getStatus())).count();
        long inProgressCount = planItems.stream().filter(item -> "in_progress".equals(item.getStatus())).count();
        long completedCount = planItems.stream().filter(item -> "completed".equals(item.getStatus())).count();
        long skippedCount = planItems.stream().filter(item -> "skipped".equals(item.getStatus())).count();
        
        // 构建计划详情
        Map<String, Object> planDetails = new HashMap<>();
        planDetails.put("plan", plan);
        planDetails.put("items", planItems);
        planDetails.put("pendingCount", pendingCount);
        planDetails.put("inProgressCount", inProgressCount);
        planDetails.put("completedCount", completedCount);
        planDetails.put("skippedCount", skippedCount);
        planDetails.put("totalCount", planItems.size());
        
        return planDetails;
    }
    
    /**
     * 获取学习计划项目列表
     * @param planId 计划ID
     * @param status 项目状态，可为空
     * @return 计划项目列表
     */
    @Override
    public List<LearningPlanItem> getLearningPlanItems(String planId, String status) {
        QueryWrapper<LearningPlanItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("plan_id", planId);
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByAsc("scheduled_date", "scheduled_time");
        
        return learningPlanItemMapper.selectList(queryWrapper);
    }
    
    /**
     * 更新学习计划状态
     * @param planId 计划ID
     * @param status 计划状态
     * @return 是否更新成功
     */
    @Override
    @Transactional
    public boolean updateLearningPlanStatus(String planId, String status) {
        LearningPlan plan = learningPlanMapper.selectById(planId);
        
        if (plan == null) {
            return false;
        }
        
        plan.setStatus(status);
        plan.setUpdateTime(new Date());
        
        return learningPlanMapper.updateById(plan) > 0;
    }
    
    /**
     * 计算学习计划完成率
     * @param planId 计划ID
     * @return 完成率
     */
    @Override
    public double calculateLearningPlanCompletionRate(String planId) {
        List<LearningPlanItem> planItems = getLearningPlanItems(planId, null);
        
        if (planItems.isEmpty()) {
            return 0;
        }
        
        long completedCount = planItems.stream().filter(item -> "completed".equals(item.getStatus())).count();
        
        return (double) completedCount / planItems.size() * 100;
    }
    
    /**
     * 获取学习方法建议
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param knowledgeId 知识点ID，可为空
     * @return 学习方法建议列表
     */
    @Override
    public List<Map<String, Object>> getLearningMethodSuggestions(String studentId, String subjectId, String knowledgeId) {
        // 获取学生学习风格
        QueryWrapper<StudentLearningStyle> styleQueryWrapper = new QueryWrapper<>();
        styleQueryWrapper.eq("student_id", studentId);
        StudentLearningStyle learningStyle = studentLearningStyleMapper.selectOne(styleQueryWrapper);
        
        String primaryStyle = learningStyle != null ? learningStyle.getPrimaryStyle() : null;
        
        // 构建查询条件
        QueryWrapper<LearningMethodSuggestion> queryWrapper = new QueryWrapper<>();
        
        if (subjectId != null && !subjectId.isEmpty()) {
            queryWrapper.eq("subject_id", subjectId).or().isNull("subject_id");
        } else {
            queryWrapper.isNull("subject_id");
        }
        
        if (knowledgeId != null && !knowledgeId.isEmpty()) {
            queryWrapper.eq("knowledge_id", knowledgeId).or().isNull("knowledge_id");
        } else {
            queryWrapper.isNull("knowledge_id");
        }
        
        if (primaryStyle != null && !primaryStyle.isEmpty()) {
            queryWrapper.eq("learning_style", primaryStyle).or().isNull("learning_style");
        } else {
            queryWrapper.isNull("learning_style");
        }
        
        // 获取学习方法建议
        List<LearningMethodSuggestion> suggestions = learningMethodSuggestionMapper.selectList(queryWrapper);
        
        // 转换为Map列表
        List<Map<String, Object>> result = new ArrayList<>();
        for (LearningMethodSuggestion suggestion : suggestions) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", suggestion.getId());
            map.put("title", suggestion.getTitle());
            map.put("content", suggestion.getContent());
            map.put("subjectId", suggestion.getSubjectId());
            map.put("knowledgeId", suggestion.getKnowledgeId());
            map.put("learningStyle", suggestion.getLearningStyle());
            map.put("difficultyLevel", suggestion.getDifficultyLevel());
            map.put("tags", suggestion.getTags());
            
            result.add(map);
        }
        
        return result;
    }
    
    /**
     * 获取复习重点建议
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param examId 考试ID，可为空
     * @return 复习重点建议
     */
    @Override
    public Map<String, Object> getReviewFocusSuggestions(String studentId, String subjectId, String examId) {
        // 获取学生薄弱环节
        List<Map<String, Object>> weakPoints = learningDiagnosisService.identifyWeakPoints(studentId, subjectId);
        
        // 获取学生错题频率最高的知识点
        List<Map<String, Object>> frequentWrongKnowledgePoints = learningDiagnosisService.getMostFrequentWrongKnowledgePoints(studentId, subjectId, 5);
        
        // 构建复习重点建议
        Map<String, Object> reviewFocus = new HashMap<>();
        reviewFocus.put("weakPoints", weakPoints);
        reviewFocus.put("frequentWrongKnowledgePoints", frequentWrongKnowledgePoints);
        
        // 生成复习计划建议
        List<Map<String, Object>> reviewPlan = new ArrayList<>();
        
        // 第一阶段：重点复习薄弱环节
        Map<String, Object> phase1 = new HashMap<>();
        phase1.put("phase", "第一阶段");
        phase1.put("focus", "重点复习薄弱环节");
        phase1.put("duration", "3天");
        phase1.put("content", "集中精力复习以下薄弱环节：" + 
                weakPoints.stream()
                        .limit(3)
                        .map(wp -> (String) wp.get("knowledgeName"))
                        .collect(Collectors.joining("、")));
        
        // 第二阶段：巩固错题
        Map<String, Object> phase2 = new HashMap<>();
        phase2.put("phase", "第二阶段");
        phase2.put("focus", "巩固错题");
        phase2.put("duration", "2天");
        phase2.put("content", "重做错题，特别是以下知识点相关的题目：" + 
                frequentWrongKnowledgePoints.stream()
                        .limit(3)
                        .map(kp -> (String) kp.get("name"))
                        .collect(Collectors.joining("、")));
        
        // 第三阶段：全面复习
        Map<String, Object> phase3 = new HashMap<>();
        phase3.put("phase", "第三阶段");
        phase3.put("focus", "全面复习");
        phase3.put("duration", "2天");
        phase3.put("content", "全面复习所有知识点，确保没有遗漏。");
        
        reviewPlan.add(phase1);
        reviewPlan.add(phase2);
        reviewPlan.add(phase3);
        
        reviewFocus.put("reviewPlan", reviewPlan);
        
        return reviewFocus;
    }
    
    /**
     * 生成时间管理计划
     * @param studentId 学生ID
     * @param subjectIds 学科ID列表，逗号分隔
     * @param daysBeforeExam 考试前天数
     * @return 时间管理计划
     */
    @Override
    public Map<String, Object> generateTimeManagementPlan(String studentId, String subjectIds, int daysBeforeExam) {
        // 解析学科ID列表
        String[] subjectIdArray = subjectIds.split(",");
        
        // 计算每个学科分配的天数
        int totalSubjects = subjectIdArray.length;
        int daysPerSubject = daysBeforeExam / totalSubjects;
        int remainingDays = daysBeforeExam % totalSubjects;
        
        // 生成时间管理计划
        List<Map<String, Object>> dailyPlans = new ArrayList<>();
        
        int currentDay = 1;
        for (String subjectId : subjectIdArray) {
            // 获取学科信息
            // 这里简化处理，实际应该从数据库获取学科信息
            String subjectName = "学科" + subjectId;
            
            // 计算该学科分配的天数
            int daysForThisSubject = daysPerSubject;
            if (remainingDays > 0) {
                daysForThisSubject++;
                remainingDays--;
            }
            
            // 获取该学科的薄弱环节
            List<Map<String, Object>> weakPoints = learningDiagnosisService.identifyWeakPoints(studentId, subjectId);
            
            // 为每一天生成计划
            for (int i = 0; i < daysForThisSubject; i++) {
                Map<String, Object> dailyPlan = new HashMap<>();
                dailyPlan.put("day", currentDay);
                dailyPlan.put("subjectId", subjectId);
                dailyPlan.put("subjectName", subjectName);
                
                // 根据天数分配不同的学习内容
                if (i == 0) {
                    // 第一天：概览和薄弱环节
                    dailyPlan.put("focus", "概览和薄弱环节");
                    dailyPlan.put("content", "全面回顾" + subjectName + "的知识体系，重点关注以下薄弱环节：" + 
                            weakPoints.stream()
                                    .limit(2)
                                    .map(wp -> (String) wp.get("knowledgeName"))
                                    .collect(Collectors.joining("、")));
                } else if (i == daysForThisSubject - 1) {
                    // 最后一天：综合复习和模拟测试
                    dailyPlan.put("focus", "综合复习和模拟测试");
                    dailyPlan.put("content", "进行" + subjectName + "的综合复习，完成一套模拟试题，检验学习效果。");
                } else {
                    // 中间天数：按知识点分配
                    int weakPointIndex = i - 1;
                    if (weakPointIndex < weakPoints.size()) {
                        Map<String, Object> weakPoint = weakPoints.get(weakPointIndex);
                        dailyPlan.put("focus", "知识点：" + weakPoint.get("knowledgeName"));
                        dailyPlan.put("content", "集中学习知识点 \"" + weakPoint.get("knowledgeName") + "\"，完成相关练习题。");
                    } else {
                        dailyPlan.put("focus", "其他知识点");
                        dailyPlan.put("content", "学习" + subjectName + "的其他知识点，巩固基础。");
                    }
                }
                
                // 添加每日计划
                dailyPlans.add(dailyPlan);
                currentDay++;
            }
        }
        
        // 构建时间管理计划
        Map<String, Object> timeManagementPlan = new HashMap<>();
        timeManagementPlan.put("studentId", studentId);
        timeManagementPlan.put("subjectIds", subjectIds);
        timeManagementPlan.put("daysBeforeExam", daysBeforeExam);
        timeManagementPlan.put("dailyPlans", dailyPlans);
        
        return timeManagementPlan;
    }
}
