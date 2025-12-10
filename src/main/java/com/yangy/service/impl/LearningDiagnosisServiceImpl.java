package com.yangy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yangy.entity.*;
import com.yangy.mapper.*;
import com.yangy.service.KnowledgePointService;
import com.yangy.service.LearningDiagnosisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学习诊断服务实现类
 */
@Service
public class LearningDiagnosisServiceImpl implements LearningDiagnosisService {

    @Autowired
    private StudentWrongQuestionMapper studentWrongQuestionMapper;
    
    @Autowired
    private KnowledgePointMapper knowledgePointMapper;
    
    @Autowired
    private StudentKnowledgeMasteryMapper studentKnowledgeMasteryMapper;
    
    @Autowired
    private StudentAbilityLevelMapper studentAbilityLevelMapper;
    
    @Autowired
    private SubjectAbilityMapper subjectAbilityMapper;
    
    @Autowired
    private KnowledgeAbilityMapper knowledgeAbilityMapper;
    
    @Autowired
    private QuestionKnowledgeMapper questionKnowledgeMapper;
    
    @Autowired
    private KnowledgePointService knowledgePointService;
    
    /**
     * 添加学生错题记录
     * @param wrongQuestion 错题信息
     * @return 是否添加成功
     */
    @Override
    @Transactional
    public boolean addStudentWrongQuestion(StudentWrongQuestion wrongQuestion) {
        // 检查是否已存在该错题记录
        QueryWrapper<StudentWrongQuestion> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", wrongQuestion.getStudentId())
                .eq("question_id", wrongQuestion.getQuestionId());
        
        StudentWrongQuestion existingRecord = studentWrongQuestionMapper.selectOne(queryWrapper);
        
        if (existingRecord != null) {
            // 已存在记录，更新错误次数和最后错误时间
            existingRecord.setWrongCount(existingRecord.getWrongCount() + 1);
            existingRecord.setLastWrongTime(new Date());
            existingRecord.setLastAnswer(wrongQuestion.getLastAnswer());
            existingRecord.setIsResolved(false); // 重新标记为未解决
            
            return studentWrongQuestionMapper.updateById(existingRecord) > 0;
        } else {
            // 不存在记录，创建新记录
            wrongQuestion.setId(UUID.randomUUID().toString().replace("-", ""));
            wrongQuestion.setWrongCount(1);
            wrongQuestion.setLastWrongTime(new Date());
            wrongQuestion.setIsResolved(false);
            
            return studentWrongQuestionMapper.insert(wrongQuestion) > 0;
        }
    }
    
    /**
     * 更新学生错题记录
     * @param wrongQuestion 错题信息
     * @return 是否更新成功
     */
    @Override
    @Transactional
    public boolean updateStudentWrongQuestion(StudentWrongQuestion wrongQuestion) {
        return studentWrongQuestionMapper.updateById(wrongQuestion) > 0;
    }
    
    /**
     * 标记错题为已解决
     * @param id 错题记录ID
     * @param note 解决笔记
     * @return 是否标记成功
     */
    @Override
    @Transactional
    public boolean resolveWrongQuestion(String id, String note) {
        StudentWrongQuestion wrongQuestion = studentWrongQuestionMapper.selectById(id);
        
        if (wrongQuestion == null) {
            return false;
        }
        
        wrongQuestion.setIsResolved(true);
        wrongQuestion.setResolvedTime(new Date());
        wrongQuestion.setNote(note);
        
        return studentWrongQuestionMapper.updateById(wrongQuestion) > 0;
    }
    
    /**
     * 获取学生错题列表
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param isResolved 是否已解决，可为空
     * @return 错题列表
     */
    @Override
    public List<Map<String, Object>> getStudentWrongQuestions(String studentId, String subjectId, Boolean isResolved) {
        // 构建查询条件
        QueryWrapper<StudentWrongQuestion> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);
        
        if (isResolved != null) {
            queryWrapper.eq("is_resolved", isResolved);
        }
        
        // 获取错题记录
        List<StudentWrongQuestion> wrongQuestions = studentWrongQuestionMapper.selectList(queryWrapper);
        
        // 如果指定了学科ID，需要过滤出该学科的错题
        if (subjectId != null && !subjectId.isEmpty()) {
            // 获取该学科的所有知识点ID
            List<KnowledgePoint> knowledgePoints = knowledgePointMapper.findBySubjectId(subjectId);
            Set<String> knowledgeIds = knowledgePoints.stream()
                    .map(KnowledgePoint::getId)
                    .collect(Collectors.toSet());
            
            // 获取这些知识点关联的题目ID
            List<String> questionIds = new ArrayList<>();
            for (String knowledgeId : knowledgeIds) {
                QueryWrapper<QuestionKnowledge> qkQueryWrapper = new QueryWrapper<>();
                qkQueryWrapper.eq("knowledge_id", knowledgeId);
                List<QuestionKnowledge> questionKnowledges = questionKnowledgeMapper.selectList(qkQueryWrapper);
                
                for (QuestionKnowledge qk : questionKnowledges) {
                    questionIds.add(qk.getQuestionId());
                }
            }
            
            // 过滤错题记录
            wrongQuestions = wrongQuestions.stream()
                    .filter(wq -> questionIds.contains(wq.getQuestionId()))
                    .collect(Collectors.toList());
        }
        
        // 转换为Map列表，包含更多信息
        List<Map<String, Object>> result = new ArrayList<>();
        for (StudentWrongQuestion wq : wrongQuestions) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", wq.getId());
            map.put("studentId", wq.getStudentId());
            map.put("questionId", wq.getQuestionId());
            map.put("examId", wq.getExamId());
            map.put("wrongCount", wq.getWrongCount());
            map.put("lastWrongTime", wq.getLastWrongTime());
            map.put("lastAnswer", wq.getLastAnswer());
            map.put("isResolved", wq.getIsResolved());
            map.put("resolvedTime", wq.getResolvedTime());
            map.put("note", wq.getNote());
            
            // 获取题目关联的知识点
            QueryWrapper<QuestionKnowledge> qkQueryWrapper = new QueryWrapper<>();
            qkQueryWrapper.eq("question_id", wq.getQuestionId());
            List<QuestionKnowledge> questionKnowledges = questionKnowledgeMapper.selectList(qkQueryWrapper);
            
            List<Map<String, Object>> knowledgeList = new ArrayList<>();
            for (QuestionKnowledge qk : questionKnowledges) {
                KnowledgePoint kp = knowledgePointMapper.selectById(qk.getKnowledgeId());
                if (kp != null) {
                    Map<String, Object> knowledgeMap = new HashMap<>();
                    knowledgeMap.put("id", kp.getId());
                    knowledgeMap.put("name", kp.getName());
                    knowledgeMap.put("level", kp.getLevel());
                    knowledgeList.add(knowledgeMap);
                }
            }
            
            map.put("knowledgePoints", knowledgeList);
            result.add(map);
        }
        
        return result;
    }
    
    /**
     * 获取学生错题分析
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 错题分析结果
     */
    @Override
    public Map<String, Object> analyzeStudentWrongQuestions(String studentId, String subjectId) {
        // 获取学生在该学科的错题列表
        List<Map<String, Object>> wrongQuestions = getStudentWrongQuestions(studentId, subjectId, null);
        
        // 统计总错题数
        int totalWrongQuestions = wrongQuestions.size();
        
        // 统计已解决的错题数
        long resolvedCount = wrongQuestions.stream()
                .filter(wq -> (Boolean) wq.get("isResolved"))
                .count();
        
        // 统计未解决的错题数
        long unresolvedCount = totalWrongQuestions - resolvedCount;
        
        // 计算解决率
        double resolutionRate = totalWrongQuestions > 0 ? (double) resolvedCount / totalWrongQuestions * 100 : 0;
        
        // 获取错题知识点分布
        Map<String, Object> knowledgeDistribution = getWrongQuestionKnowledgeDistribution(studentId, subjectId);
        
        // 获取错题类型分布
        Map<String, Object> typeDistribution = getWrongQuestionTypeDistribution(studentId, subjectId);
        
        // 获取错误频率最高的知识点
        List<Map<String, Object>> frequentWrongKnowledgePoints = getMostFrequentWrongKnowledgePoints(studentId, subjectId, 5);
        
        // 构建分析结果
        Map<String, Object> analysisResult = new HashMap<>();
        analysisResult.put("totalWrongQuestions", totalWrongQuestions);
        analysisResult.put("resolvedCount", resolvedCount);
        analysisResult.put("unresolvedCount", unresolvedCount);
        analysisResult.put("resolutionRate", new BigDecimal(resolutionRate).setScale(2, RoundingMode.HALF_UP));
        analysisResult.put("knowledgeDistribution", knowledgeDistribution);
        analysisResult.put("typeDistribution", typeDistribution);
        analysisResult.put("frequentWrongKnowledgePoints", frequentWrongKnowledgePoints);
        
        return analysisResult;
    }
    
    /**
     * 获取学生错题知识点分布
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 知识点分布数据
     */
    @Override
    public Map<String, Object> getWrongQuestionKnowledgeDistribution(String studentId, String subjectId) {
        // 获取学生在该学科的错题列表
        List<Map<String, Object>> wrongQuestions = getStudentWrongQuestions(studentId, subjectId, null);
        
        // 统计每个知识点的错题数量
        Map<String, Integer> knowledgeCountMap = new HashMap<>();
        Map<String, String> knowledgeNameMap = new HashMap<>();
        
        for (Map<String, Object> wq : wrongQuestions) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> knowledgePoints = (List<Map<String, Object>>) wq.get("knowledgePoints");
            
            for (Map<String, Object> kp : knowledgePoints) {
                String knowledgeId = (String) kp.get("id");
                String knowledgeName = (String) kp.get("name");
                
                knowledgeCountMap.put(knowledgeId, knowledgeCountMap.getOrDefault(knowledgeId, 0) + 1);
                knowledgeNameMap.put(knowledgeId, knowledgeName);
            }
        }
        
        // 准备分布数据
        List<String> knowledgeNames = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        
        // 按错题数量降序排序
        List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(knowledgeCountMap.entrySet());
        sortedEntries.sort(Map.Entry.<String, Integer>comparingByValue().reversed());
        
        for (Map.Entry<String, Integer> entry : sortedEntries) {
            String knowledgeId = entry.getKey();
            int count = entry.getValue();
            
            knowledgeNames.add(knowledgeNameMap.get(knowledgeId));
            counts.add(count);
        }
        
        // 构建分布数据
        Map<String, Object> distributionData = new HashMap<>();
        distributionData.put("knowledgeNames", knowledgeNames);
        distributionData.put("counts", counts);
        
        return distributionData;
    }
    
    /**
     * 获取学生错题类型分布
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 类型分布数据
     */
    @Override
    public Map<String, Object> getWrongQuestionTypeDistribution(String studentId, String subjectId) {
        // 这里需要根据实际情况实现，例如根据题型（选择题、填空题等）统计
        // 由于没有题型相关的表结构，这里简化处理
        
        Map<String, Object> distributionData = new HashMap<>();
        List<String> typeNames = Arrays.asList("选择题", "填空题", "解答题", "计算题", "其他");
        List<Integer> counts = Arrays.asList(5, 3, 7, 4, 2); // 模拟数据
        
        distributionData.put("typeNames", typeNames);
        distributionData.put("counts", counts);
        
        return distributionData;
    }
    
    /**
     * 获取学生错题频率最高的知识点
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 知识点列表
     */
    @Override
    public List<Map<String, Object>> getMostFrequentWrongKnowledgePoints(String studentId, String subjectId, int limit) {
        // 获取学生在该学科的错题列表
        List<Map<String, Object>> wrongQuestions = getStudentWrongQuestions(studentId, subjectId, null);
        
        // 统计每个知识点的错题数量
        Map<String, Integer> knowledgeCountMap = new HashMap<>();
        Map<String, Map<String, Object>> knowledgeInfoMap = new HashMap<>();
        
        for (Map<String, Object> wq : wrongQuestions) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> knowledgePoints = (List<Map<String, Object>>) wq.get("knowledgePoints");
            
            for (Map<String, Object> kp : knowledgePoints) {
                String knowledgeId = (String) kp.get("id");
                
                knowledgeCountMap.put(knowledgeId, knowledgeCountMap.getOrDefault(knowledgeId, 0) + 1);
                knowledgeInfoMap.put(knowledgeId, kp);
            }
        }
        
        // 按错题数量降序排序
        List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(knowledgeCountMap.entrySet());
        sortedEntries.sort(Map.Entry.<String, Integer>comparingByValue().reversed());
        
        // 取前limit个
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, sortedEntries.size()); i++) {
            Map.Entry<String, Integer> entry = sortedEntries.get(i);
            String knowledgeId = entry.getKey();
            int count = entry.getValue();
            
            Map<String, Object> knowledgeInfo = new HashMap<>(knowledgeInfoMap.get(knowledgeId));
            knowledgeInfo.put("wrongCount", count);
            
            // 获取学生对该知识点的掌握度
            StudentKnowledgeMastery mastery = knowledgePointService.getStudentKnowledgeMastery(studentId, knowledgeId);
            if (mastery != null) {
                knowledgeInfo.put("masteryLevel", mastery.getMasteryLevel());
            } else {
                knowledgeInfo.put("masteryLevel", BigDecimal.ZERO);
            }
            
            result.add(knowledgeInfo);
        }
        
        return result;
    }
    
    /**
     * 智能识别学生薄弱环节
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 薄弱环节列表
     */
    @Override
    public List<Map<String, Object>> identifyWeakPoints(String studentId, String subjectId) {
        // 获取学生知识点掌握度低的知识点
        List<Map<String, Object>> weakKnowledgePoints = knowledgePointService.getStudentWeakKnowledgePoints(studentId, subjectId, 60);
        
        // 获取学生错题频率高的知识点
        List<Map<String, Object>> frequentWrongKnowledgePoints = getMostFrequentWrongKnowledgePoints(studentId, subjectId, 10);
        
        // 合并两个列表，优先考虑既掌握度低又错题频率高的知识点
        Map<String, Map<String, Object>> weakPointsMap = new HashMap<>();
        
        // 先添加掌握度低的知识点
        for (Map<String, Object> kp : weakKnowledgePoints) {
            String knowledgeId = (String) kp.get("knowledgeId");
            weakPointsMap.put(knowledgeId, kp);
            
            // 添加薄弱原因
            kp.put("weakReason", "掌握度低");
            kp.put("priority", 1); // 优先级：1-低，2-中，3-高
        }
        
        // 再添加错题频率高的知识点，如果已存在则更新信息
        for (Map<String, Object> kp : frequentWrongKnowledgePoints) {
            String knowledgeId = (String) kp.get("id");
            
            if (weakPointsMap.containsKey(knowledgeId)) {
                // 已存在，更新信息
                Map<String, Object> existingKp = weakPointsMap.get(knowledgeId);
                existingKp.put("wrongCount", kp.get("wrongCount"));
                existingKp.put("weakReason", "掌握度低且错题频率高");
                existingKp.put("priority", 3); // 高优先级
            } else {
                // 不存在，添加新记录
                kp.put("knowledgeId", knowledgeId);
                kp.put("knowledgeName", kp.get("name"));
                kp.put("weakReason", "错题频率高");
                kp.put("priority", 2); // 中优先级
                weakPointsMap.put(knowledgeId, kp);
            }
        }
        
        // 转换为列表并按优先级降序排序
        List<Map<String, Object>> weakPoints = new ArrayList<>(weakPointsMap.values());
        weakPoints.sort((p1, p2) -> {
            int priority1 = (int) p1.get("priority");
            int priority2 = (int) p2.get("priority");
            return Integer.compare(priority2, priority1);
        });
        
        return weakPoints;
    }
    
    /**
     * 获取学生能力评估
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 能力评估结果
     */
    @Override
    public Map<String, Object> getStudentAbilityAssessment(String studentId, String subjectId) {
        // 获取学科的能力维度
        QueryWrapper<SubjectAbility> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("subject_id", subjectId);
        List<SubjectAbility> abilities = subjectAbilityMapper.selectList(queryWrapper);
        
        // 获取学生在各能力维度的水平
        List<String> abilityNames = new ArrayList<>();
        List<BigDecimal> abilityLevels = new ArrayList<>();
        
        for (SubjectAbility ability : abilities) {
            abilityNames.add(ability.getName());
            
            // 查询学生能力水平
            QueryWrapper<StudentAbilityLevel> alQueryWrapper = new QueryWrapper<>();
            alQueryWrapper.eq("student_id", studentId).eq("ability_id", ability.getId());
            StudentAbilityLevel abilityLevel = studentAbilityLevelMapper.selectOne(alQueryWrapper);
            
            if (abilityLevel != null) {
                abilityLevels.add(abilityLevel.getLevel());
            } else {
                abilityLevels.add(BigDecimal.ZERO);
            }
        }
        
        // 计算总体能力水平
        BigDecimal totalLevel = BigDecimal.ZERO;
        if (!abilityLevels.isEmpty()) {
            for (BigDecimal level : abilityLevels) {
                totalLevel = totalLevel.add(level);
            }
            totalLevel = totalLevel.divide(new BigDecimal(abilityLevels.size()), 2, RoundingMode.HALF_UP);
        }
        
        // 构建能力评估结果
        Map<String, Object> assessmentResult = new HashMap<>();
        assessmentResult.put("abilityNames", abilityNames);
        assessmentResult.put("abilityLevels", abilityLevels);
        assessmentResult.put("totalLevel", totalLevel);
        
        // 添加能力评价
        String evaluation = getAbilityEvaluation(totalLevel.doubleValue());
        assessmentResult.put("evaluation", evaluation);
        
        return assessmentResult;
    }
    
    /**
     * 根据能力水平生成评价
     * @param level 能力水平
     * @return 评价
     */
    private String getAbilityEvaluation(double level) {
        if (level >= 90) {
            return "优秀：你在该学科的能力水平非常高，继续保持！";
        } else if (level >= 80) {
            return "良好：你在该学科的能力水平良好，还有提升空间。";
        } else if (level >= 70) {
            return "中等：你在该学科的能力水平中等，需要加强练习。";
        } else if (level >= 60) {
            return "及格：你在该学科的能力水平刚刚及格，需要更多的努力。";
        } else {
            return "不足：你在该学科的能力水平不足，需要系统性地提升。";
        }
    }
    
    /**
     * 获取学生学习状态诊断
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 学习状态诊断结果
     */
    @Override
    public Map<String, Object> getLearningStatusDiagnosis(String studentId, String subjectId) {
        // 获取学生知识点掌握情况
        List<StudentKnowledgeMastery> masteryList = studentKnowledgeMasteryMapper.findByStudentIdAndSubjectId(studentId, subjectId);
        
        // 计算平均掌握度
        BigDecimal totalMasteryLevel = BigDecimal.ZERO;
        for (StudentKnowledgeMastery mastery : masteryList) {
            totalMasteryLevel = totalMasteryLevel.add(mastery.getMasteryLevel());
        }
        
        BigDecimal averageMasteryLevel = BigDecimal.ZERO;
        if (!masteryList.isEmpty()) {
            averageMasteryLevel = totalMasteryLevel.divide(new BigDecimal(masteryList.size()), 2, RoundingMode.HALF_UP);
        }
        
        // 获取薄弱环节
        List<Map<String, Object>> weakPoints = identifyWeakPoints(studentId, subjectId);
        
        // 获取能力评估
        Map<String, Object> abilityAssessment = getStudentAbilityAssessment(studentId, subjectId);
        
        // 构建学习状态诊断结果
        Map<String, Object> diagnosisResult = new HashMap<>();
        diagnosisResult.put("averageMasteryLevel", averageMasteryLevel);
        diagnosisResult.put("masteredKnowledgeCount", masteryList.stream().filter(m -> m.getMasteryLevel().doubleValue() >= 80).count());
        diagnosisResult.put("totalKnowledgeCount", masteryList.size());
        diagnosisResult.put("weakPointsCount", weakPoints.size());
        diagnosisResult.put("topWeakPoints", weakPoints.stream().limit(3).collect(Collectors.toList()));
        diagnosisResult.put("abilityAssessment", abilityAssessment);
        
        // 生成学习状态评价
        String statusEvaluation = getLearningStatusEvaluation(averageMasteryLevel.doubleValue(), weakPoints.size());
        diagnosisResult.put("statusEvaluation", statusEvaluation);
        
        return diagnosisResult;
    }
    
    /**
     * 根据平均掌握度和薄弱环节数量生成学习状态评价
     * @param averageMasteryLevel 平均掌握度
     * @param weakPointsCount 薄弱环节数量
     * @return 学习状态评价
     */
    private String getLearningStatusEvaluation(double averageMasteryLevel, int weakPointsCount) {
        StringBuilder evaluation = new StringBuilder();
        
        if (averageMasteryLevel >= 80) {
            evaluation.append("你的学习状态良好，知识掌握程度高。");
        } else if (averageMasteryLevel >= 60) {
            evaluation.append("你的学习状态一般，知识掌握程度中等。");
        } else {
            evaluation.append("你的学习状态需要改善，知识掌握程度较低。");
        }
        
        if (weakPointsCount > 5) {
            evaluation.append("存在较多薄弱环节，建议针对性地进行强化学习。");
        } else if (weakPointsCount > 0) {
            evaluation.append("存在少量薄弱环节，建议及时巩固。");
        } else {
            evaluation.append("没有明显的薄弱环节，可以进一步提高学习效率。");
        }
        
        return evaluation.toString();
    }
    
    /**
     * 获取学生错题推荐练习
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 推荐练习列表
     */
    @Override
    public List<Map<String, Object>> getRecommendedExercises(String studentId, String subjectId, int limit) {
        // 获取学生薄弱环节
        List<Map<String, Object>> weakPoints = identifyWeakPoints(studentId, subjectId);
        
        // 根据薄弱环节推荐练习
        List<Map<String, Object>> recommendedExercises = new ArrayList<>();
        
        // 这里简化处理，实际应该根据薄弱环节查询相关的练习题
        for (int i = 0; i < Math.min(limit, weakPoints.size()); i++) {
            Map<String, Object> weakPoint = weakPoints.get(i);
            
            Map<String, Object> exercise = new HashMap<>();
            exercise.put("id", "ex" + i);
            exercise.put("title", "针对" + weakPoint.get("knowledgeName") + "的练习");
            exercise.put("description", "这是一套针对" + weakPoint.get("knowledgeName") + "的练习题，帮助你提高该知识点的掌握度。");
            exercise.put("difficulty", "中等");
            exercise.put("questionCount", 5);
            exercise.put("estimatedTime", 15); // 分钟
            exercise.put("knowledgePoint", weakPoint.get("knowledgeName"));
            
            recommendedExercises.add(exercise);
        }
        
        return recommendedExercises;
    }
}
