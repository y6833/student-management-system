package com.yangy.controller.admin;

import com.yangy.entity.StudentWrongQuestion;
import com.yangy.service.LearningDiagnosisService;
import com.yangy.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学习诊断控制器
 */
@Api(tags = "学习诊断管理")
@RestController
@RequestMapping("/sms/admin/learning/diagnosis")
public class LearningDiagnosisController {

    @Autowired
    private LearningDiagnosisService learningDiagnosisService;

    /**
     * 添加学生错题记录
     * @param wrongQuestion 错题信息
     * @return 添加结果
     */
    @ApiOperation("添加学生错题记录")
    @PostMapping("/wrongQuestion/add")
    public Result addStudentWrongQuestion(@RequestBody StudentWrongQuestion wrongQuestion) {
        boolean success = learningDiagnosisService.addStudentWrongQuestion(wrongQuestion);

        if (success) {
            return Result.ok().message("添加学生错题记录成功");
        } else {
            return Result.fail().message("添加学生错题记录失败");
        }
    }

    /**
     * 更新学生错题记录
     * @param wrongQuestion 错题信息
     * @return 更新结果
     */
    @ApiOperation("更新学生错题记录")
    @PutMapping("/wrongQuestion/update")
    public Result updateStudentWrongQuestion(@RequestBody StudentWrongQuestion wrongQuestion) {
        boolean success = learningDiagnosisService.updateStudentWrongQuestion(wrongQuestion);

        if (success) {
            return Result.ok().message("更新学生错题记录成功");
        } else {
            return Result.fail().message("更新学生错题记录失败");
        }
    }

    /**
     * 标记错题为已解决
     * @param id 错题记录ID
     * @param note 解决笔记
     * @return 标记结果
     */
    @ApiOperation("标记错题为已解决")
    @PostMapping("/wrongQuestion/resolve")
    public Result resolveWrongQuestion(
            @ApiParam(value = "错题记录ID", required = true) @RequestParam String id,
            @ApiParam(value = "解决笔记") @RequestParam(required = false) String note) {

        boolean success = learningDiagnosisService.resolveWrongQuestion(id, note);

        if (success) {
            return Result.ok().message("标记错题为已解决成功");
        } else {
            return Result.fail().message("标记错题为已解决失败");
        }
    }

    /**
     * 获取学生错题列表
     * @param studentId 学生ID
     * @param subjectId 学科ID，可为空
     * @param isResolved 是否已解决，可为空
     * @return 错题列表
     */
    @ApiOperation("获取学生错题列表")
    @GetMapping("/wrongQuestion/list")
    public Result getStudentWrongQuestions(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "是否已解决") @RequestParam(required = false) Boolean isResolved) {

        List<Map<String, Object>> wrongQuestions = learningDiagnosisService.getStudentWrongQuestions(studentId, subjectId, isResolved);

        return Result.ok(wrongQuestions).message("获取学生错题列表成功");
    }

    /**
     * 获取学生错题分析
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 错题分析结果
     */
    @ApiOperation("获取学生错题分析")
    @GetMapping("/wrongQuestion/analyze")
    public Result analyzeStudentWrongQuestions(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        Map<String, Object> analysisResult = learningDiagnosisService.analyzeStudentWrongQuestions(studentId, subjectId);

        return Result.ok(analysisResult).message("获取学生错题分析成功");
    }

    /**
     * 获取学生错题知识点分布
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 知识点分布数据
     */
    @ApiOperation("获取学生错题知识点分布")
    @GetMapping("/wrongQuestion/knowledgeDistribution")
    public Result getWrongQuestionKnowledgeDistribution(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        Map<String, Object> distributionData = learningDiagnosisService.getWrongQuestionKnowledgeDistribution(studentId, subjectId);

        return Result.ok(distributionData).message("获取学生错题知识点分布成功");
    }

    /**
     * 获取学生错题类型分布
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 类型分布数据
     */
    @ApiOperation("获取学生错题类型分布")
    @GetMapping("/wrongQuestion/typeDistribution")
    public Result getWrongQuestionTypeDistribution(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        Map<String, Object> distributionData = learningDiagnosisService.getWrongQuestionTypeDistribution(studentId, subjectId);

        return Result.ok(distributionData).message("获取学生错题类型分布成功");
    }

    /**
     * 获取学生错题频率最高的知识点
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 知识点列表
     */
    @ApiOperation("获取学生错题频率最高的知识点")
    @GetMapping("/wrongQuestion/frequentKnowledgePoints")
    public Result getMostFrequentWrongKnowledgePoints(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId,
            @ApiParam(value = "限制数量", defaultValue = "5") @RequestParam(defaultValue = "5") int limit) {

        List<Map<String, Object>> knowledgePoints = learningDiagnosisService.getMostFrequentWrongKnowledgePoints(studentId, subjectId, limit);

        return Result.ok(knowledgePoints).message("获取学生错题频率最高的知识点成功");
    }

    /**
     * 智能识别学生薄弱环节
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 薄弱环节列表
     */
    @ApiOperation("智能识别学生薄弱环节")
    @GetMapping("/weakPoints")
    public Result identifyWeakPoints(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        List<Map<String, Object>> weakPoints = learningDiagnosisService.identifyWeakPoints(studentId, subjectId);

        return Result.ok(weakPoints).message("智能识别学生薄弱环节成功");
    }

    /**
     * 获取学生能力评估
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 能力评估结果
     */
    @ApiOperation("获取学生能力评估")
    @GetMapping("/abilityAssessment")
    public Result getStudentAbilityAssessment(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        Map<String, Object> assessmentResult = learningDiagnosisService.getStudentAbilityAssessment(studentId, subjectId);

        return Result.ok(assessmentResult).message("获取学生能力评估成功");
    }

    /**
     * 获取学生学习状态诊断
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 学习状态诊断结果
     */
    @ApiOperation("获取学生学习状态诊断")
    @GetMapping("/learningStatus")
    public Result getLearningStatusDiagnosis(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        Map<String, Object> diagnosisResult = learningDiagnosisService.getLearningStatusDiagnosis(studentId, subjectId);

        return Result.ok(diagnosisResult).message("获取学生学习状态诊断成功");
    }

    /**
     * 获取学生错题推荐练习
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 推荐练习列表
     */
    @ApiOperation("获取学生错题推荐练习")
    @GetMapping("/recommendedExercises")
    public Result getRecommendedExercises(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId,
            @ApiParam(value = "限制数量", defaultValue = "5") @RequestParam(defaultValue = "5") int limit) {

        List<Map<String, Object>> recommendedExercises = learningDiagnosisService.getRecommendedExercises(studentId, subjectId, limit);

        return Result.ok(recommendedExercises).message("获取学生错题推荐练习成功");
    }
}
