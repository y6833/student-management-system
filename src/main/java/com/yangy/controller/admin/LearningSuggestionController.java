package com.yangy.controller.admin;

import com.yangy.entity.LearningPlan;
import com.yangy.entity.LearningPlanItem;
import com.yangy.entity.LearningSuggestion;
import com.yangy.service.LearningSuggestionService;
import com.yangy.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学习建议控制器
 */
@Api(tags = "学习建议管理")
@RestController
@RequestMapping("/sms/admin/learning/suggestion")
public class LearningSuggestionController {

    @Autowired
    private LearningSuggestionService learningSuggestionService;

    /**
     * 生成学习建议
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 生成结果
     */
    @ApiOperation("生成学习建议")
    @PostMapping("/generate")
    public Result generateLearningSuggestions(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId) {

        boolean success = learningSuggestionService.generateLearningSuggestions(studentId, subjectId);

        if (success) {
            return Result.ok().message("生成学习建议成功");
        } else {
            return Result.fail().message("生成学习建议失败");
        }
    }

    /**
     * 添加学习建议
     * @param suggestion 学习建议信息
     * @return 添加结果
     */
    @ApiOperation("添加学习建议")
    @PostMapping("/add")
    public Result addLearningSuggestion(@RequestBody LearningSuggestion suggestion) {
        boolean success = learningSuggestionService.addLearningSuggestion(suggestion);

        if (success) {
            return Result.ok().message("添加学习建议成功");
        } else {
            return Result.fail().message("添加学习建议失败");
        }
    }

    /**
     * 更新学习建议
     * @param suggestion 学习建议信息
     * @return 更新结果
     */
    @ApiOperation("更新学习建议")
    @PutMapping("/update")
    public Result updateLearningSuggestion(@RequestBody LearningSuggestion suggestion) {
        boolean success = learningSuggestionService.updateLearningSuggestion(suggestion);

        if (success) {
            return Result.ok().message("更新学习建议成功");
        } else {
            return Result.fail().message("更新学习建议失败");
        }
    }

    /**
     * 删除学习建议
     * @param id 学习建议ID
     * @return 删除结果
     */
    @ApiOperation("删除学习建议")
    @DeleteMapping("/delete/{id}")
    public Result deleteLearningSuggestion(@PathVariable String id) {
        boolean success = learningSuggestionService.deleteLearningSuggestion(id);

        if (success) {
            return Result.ok().message("删除学习建议成功");
        } else {
            return Result.fail().message("删除学习建议失败");
        }
    }

    /**
     * 标记学习建议为已读
     * @param id 学习建议ID
     * @return 标记结果
     */
    @ApiOperation("标记学习建议为已读")
    @PostMapping("/markAsRead/{id}")
    public Result markSuggestionAsRead(@PathVariable String id) {
        boolean success = learningSuggestionService.markSuggestionAsRead(id);

        if (success) {
            return Result.ok().message("标记学习建议为已读成功");
        } else {
            return Result.fail().message("标记学习建议为已读失败");
        }
    }

    /**
     * 标记学习建议为已执行
     * @param id 学习建议ID
     * @param feedback 执行反馈
     * @return 标记结果
     */
    @ApiOperation("标记学习建议为已执行")
    @PostMapping("/markAsImplemented")
    public Result markSuggestionAsImplemented(
            @ApiParam(value = "学习建议ID", required = true) @RequestParam String id,
            @ApiParam(value = "执行反馈") @RequestParam(required = false) String feedback) {

        boolean success = learningSuggestionService.markSuggestionAsImplemented(id, feedback);

        if (success) {
            return Result.ok().message("标记学习建议为已执行成功");
        } else {
            return Result.fail().message("标记学习建议为已执行失败");
        }
    }

    /**
     * 获取学生学习建议列表
     * @param studentId 学生ID
     * @param suggestionType 建议类型，可为空
     * @param isRead 是否已读，可为空
     * @param isImplemented 是否已执行，可为空
     * @return 学习建议列表
     */
    @ApiOperation("获取学生学习建议列表")
    @GetMapping("/list")
    public Result getStudentLearningSuggestions(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "建议类型") @RequestParam(required = false) String suggestionType,
            @ApiParam(value = "是否已读") @RequestParam(required = false) Boolean isRead,
            @ApiParam(value = "是否已执行") @RequestParam(required = false) Boolean isImplemented) {

        List<LearningSuggestion> suggestions = learningSuggestionService.getStudentLearningSuggestions(studentId, suggestionType, isRead, isImplemented);

        return Result.ok(suggestions).message("获取学生学习建议列表成功");
    }

    /**
     * 获取学生未读的学习建议
     * @param studentId 学生ID
     * @return 未读的学习建议列表
     */
    @ApiOperation("获取学生未读的学习建议")
    @GetMapping("/unread/{studentId}")
    public Result getStudentUnreadSuggestions(@PathVariable String studentId) {
        List<LearningSuggestion> suggestions = learningSuggestionService.getStudentUnreadSuggestions(studentId);

        return Result.ok(suggestions).message("获取学生未读的学习建议成功");
    }

    /**
     * 获取学生高优先级的学习建议
     * @param studentId 学生ID
     * @param minPriority 最小优先级
     * @return 高优先级的学习建议列表
     */
    @ApiOperation("获取学生高优先级的学习建议")
    @GetMapping("/highPriority")
    public Result getStudentHighPrioritySuggestions(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "最小优先级", defaultValue = "3") @RequestParam(defaultValue = "3") int minPriority) {

        List<LearningSuggestion> suggestions = learningSuggestionService.getStudentHighPrioritySuggestions(studentId, minPriority);

        return Result.ok(suggestions).message("获取学生高优先级的学习建议成功");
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
    @ApiOperation("创建个性化学习计划")
    @PostMapping("/plan/create")
    public Result createLearningPlan(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID列表，逗号分隔", required = true) @RequestParam String subjectIds,
            @ApiParam(value = "开始日期", required = true) @RequestParam String startDate,
            @ApiParam(value = "结束日期", required = true) @RequestParam String endDate,
            @ApiParam(value = "计划标题", required = true) @RequestParam String title,
            @ApiParam(value = "计划描述") @RequestParam(required = false) String description) {

        String planId = learningSuggestionService.createLearningPlan(studentId, subjectIds, startDate, endDate, title, description);

        if (planId != null) {
            return Result.ok(planId).message("创建个性化学习计划成功");
        } else {
            return Result.fail().message("创建个性化学习计划失败");
        }
    }

    /**
     * 添加学习计划项目
     * @param planItem 计划项目信息
     * @return 添加结果
     */
    @ApiOperation("添加学习计划项目")
    @PostMapping("/plan/item/add")
    public Result addLearningPlanItem(@RequestBody LearningPlanItem planItem) {
        boolean success = learningSuggestionService.addLearningPlanItem(planItem);

        if (success) {
            return Result.ok().message("添加学习计划项目成功");
        } else {
            return Result.fail().message("添加学习计划项目失败");
        }
    }

    /**
     * 更新学习计划项目
     * @param planItem 计划项目信息
     * @return 更新结果
     */
    @ApiOperation("更新学习计划项目")
    @PutMapping("/plan/item/update")
    public Result updateLearningPlanItem(@RequestBody LearningPlanItem planItem) {
        boolean success = learningSuggestionService.updateLearningPlanItem(planItem);

        if (success) {
            return Result.ok().message("更新学习计划项目成功");
        } else {
            return Result.fail().message("更新学习计划项目失败");
        }
    }

    /**
     * 删除学习计划项目
     * @param id 计划项目ID
     * @return 删除结果
     */
    @ApiOperation("删除学习计划项目")
    @DeleteMapping("/plan/item/delete/{id}")
    public Result deleteLearningPlanItem(@PathVariable String id) {
        boolean success = learningSuggestionService.deleteLearningPlanItem(id);

        if (success) {
            return Result.ok().message("删除学习计划项目成功");
        } else {
            return Result.fail().message("删除学习计划项目失败");
        }
    }

    /**
     * 完成学习计划项目
     * @param id 计划项目ID
     * @param feedback 完成反馈
     * @return 完成结果
     */
    @ApiOperation("完成学习计划项目")
    @PostMapping("/plan/item/complete")
    public Result completeLearningPlanItem(
            @ApiParam(value = "计划项目ID", required = true) @RequestParam String id,
            @ApiParam(value = "完成反馈") @RequestParam(required = false) String feedback) {

        boolean success = learningSuggestionService.completeLearningPlanItem(id, feedback);

        if (success) {
            return Result.ok().message("完成学习计划项目成功");
        } else {
            return Result.fail().message("完成学习计划项目失败");
        }
    }

    /**
     * 获取学生学习计划列表
     * @param studentId 学生ID
     * @param status 计划状态，可为空
     * @return 学习计划列表
     */
    @ApiOperation("获取学生学习计划列表")
    @GetMapping("/plan/list")
    public Result getStudentLearningPlans(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "计划状态") @RequestParam(required = false) String status) {

        List<LearningPlan> plans = learningSuggestionService.getStudentLearningPlans(studentId, status);

        return Result.ok(plans).message("获取学生学习计划列表成功");
    }

    /**
     * 获取学习计划详情
     * @param planId 计划ID
     * @return 计划详情
     */
    @ApiOperation("获取学习计划详情")
    @GetMapping("/plan/details/{planId}")
    public Result getLearningPlanDetails(@PathVariable String planId) {
        Map<String, Object> planDetails = learningSuggestionService.getLearningPlanDetails(planId);

        if (planDetails != null) {
            return Result.ok(planDetails).message("获取学习计划详情成功");
        } else {
            return Result.fail().message("获取学习计划详情失败");
        }
    }

    /**
     * 获取学习计划项目列表
     * @param planId 计划ID
     * @param status 项目状态，可为空
     * @return 计划项目列表
     */
    @ApiOperation("获取学习计划项目列表")
    @GetMapping("/plan/items")
    public Result getLearningPlanItems(
            @ApiParam(value = "计划ID", required = true) @RequestParam String planId,
            @ApiParam(value = "项目状态") @RequestParam(required = false) String status) {

        List<LearningPlanItem> planItems = learningSuggestionService.getLearningPlanItems(planId, status);

        return Result.ok(planItems).message("获取学习计划项目列表成功");
    }

    /**
     * 更新学习计划状态
     * @param planId 计划ID
     * @param status 计划状态
     * @return 更新结果
     */
    @ApiOperation("更新学习计划状态")
    @PostMapping("/plan/updateStatus")
    public Result updateLearningPlanStatus(
            @ApiParam(value = "计划ID", required = true) @RequestParam String planId,
            @ApiParam(value = "计划状态", required = true) @RequestParam String status) {

        boolean success = learningSuggestionService.updateLearningPlanStatus(planId, status);

        if (success) {
            return Result.ok().message("更新学习计划状态成功");
        } else {
            return Result.fail().message("更新学习计划状态失败");
        }
    }

    /**
     * 获取学习方法建议
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param knowledgeId 知识点ID，可为空
     * @return 学习方法建议列表
     */
    @ApiOperation("获取学习方法建议")
    @GetMapping("/method")
    public Result getLearningMethodSuggestions(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId,
            @ApiParam(value = "知识点ID") @RequestParam(required = false) String knowledgeId) {

        List<Map<String, Object>> suggestions = learningSuggestionService.getLearningMethodSuggestions(studentId, subjectId, knowledgeId);

        return Result.ok(suggestions).message("获取学习方法建议成功");
    }

    /**
     * 获取复习重点建议
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param examId 考试ID，可为空
     * @return 复习重点建议
     */
    @ApiOperation("获取复习重点建议")
    @GetMapping("/reviewFocus")
    public Result getReviewFocusSuggestions(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId,
            @ApiParam(value = "考试ID") @RequestParam(required = false) String examId) {

        Map<String, Object> reviewFocus = learningSuggestionService.getReviewFocusSuggestions(studentId, subjectId, examId);

        return Result.ok(reviewFocus).message("获取复习重点建议成功");
    }

    /**
     * 生成时间管理计划
     * @param studentId 学生ID
     * @param subjectIds 学科ID列表，逗号分隔
     * @param daysBeforeExam 考试前天数
     * @return 时间管理计划
     */
    @ApiOperation("生成时间管理计划")
    @GetMapping("/timeManagement")
    public Result generateTimeManagementPlan(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID列表，逗号分隔", required = true) @RequestParam String subjectIds,
            @ApiParam(value = "考试前天数", required = true) @RequestParam int daysBeforeExam) {

        Map<String, Object> timeManagementPlan = learningSuggestionService.generateTimeManagementPlan(studentId, subjectIds, daysBeforeExam);

        return Result.ok(timeManagementPlan).message("生成时间管理计划成功");
    }
}
