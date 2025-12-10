package com.yangy.controller.student;

import com.yangy.entity.LearningResource;
import com.yangy.entity.StudentResourceFavorite;
import com.yangy.entity.StudentResourceLearning;
import com.yangy.service.LearningResourceService;
import com.yangy.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生学习资源控制器
 */
@Api(tags = "学生学习资源")
@RestController
@RequestMapping("/sms/student/learning/resource")
public class StudentLearningResourceController {

    @Autowired
    private LearningResourceService learningResourceService;

    /**
     * 获取学习资源详情
     * @param id 资源ID
     * @return 资源详情
     */
    @ApiOperation("获取学习资源详情")
    @GetMapping("/detail/{id}")
    public Result getLearningResourceById(@PathVariable String id) {
        LearningResource resource = learningResourceService.getLearningResourceById(id);

        if (resource != null) {
            return Result.ok(resource).message("获取学习资源详情成功");
        } else {
            return Result.fail().message("获取学习资源详情失败");
        }
    }

    /**
     * 获取学习资源列表
     * @param subjectId 学科ID，可为空
     * @param resourceType 资源类型，可为空
     * @param difficultyLevel 难度级别，可为空
     * @param keyword 关键词，可为空
     * @return 资源列表
     */
    @ApiOperation("获取学习资源列表")
    @GetMapping("/list")
    public Result getLearningResources(
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "资源类型") @RequestParam(required = false) String resourceType,
            @ApiParam(value = "难度级别") @RequestParam(required = false) Integer difficultyLevel,
            @ApiParam(value = "关键词") @RequestParam(required = false) String keyword) {

        List<LearningResource> resources = learningResourceService.getLearningResources(subjectId, resourceType, difficultyLevel, keyword);

        return Result.ok(resources).message("获取学习资源列表成功");
    }

    /**
     * 获取资源关联的知识点
     * @param resourceId 资源ID
     * @return 知识点列表
     */
    @ApiOperation("获取资源关联的知识点")
    @GetMapping("/knowledge/list/{resourceId}")
    public Result getResourceKnowledgePoints(@PathVariable String resourceId) {
        List<Map<String, Object>> knowledgePoints = learningResourceService.getResourceKnowledgePoints(resourceId);

        return Result.ok(knowledgePoints).message("获取资源关联的知识点成功");
    }

    /**
     * 收藏学习资源
     * @param favorite 收藏信息
     * @return 收藏结果
     */
    @ApiOperation("收藏学习资源")
    @PostMapping("/favorite")
    public Result favoriteResource(@RequestBody StudentResourceFavorite favorite) {
        boolean success = learningResourceService.favoriteResource(favorite);

        if (success) {
            return Result.ok().message("收藏学习资源成功");
        } else {
            return Result.fail().message("收藏学习资源失败");
        }
    }

    /**
     * 取消收藏学习资源
     * @param studentId 学生ID
     * @param resourceId 资源ID
     * @return 取消收藏结果
     */
    @ApiOperation("取消收藏学习资源")
    @DeleteMapping("/unfavorite")
    public Result unfavoriteResource(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "资源ID", required = true) @RequestParam String resourceId) {

        boolean success = learningResourceService.unfavoriteResource(studentId, resourceId);

        if (success) {
            return Result.ok().message("取消收藏学习资源成功");
        } else {
            return Result.fail().message("取消收藏学习资源失败");
        }
    }

    /**
     * 获取学生收藏的资源列表
     * @param studentId 学生ID
     * @param groupName 分组名称，可为空
     * @return 收藏的资源列表
     */
    @ApiOperation("获取学生收藏的资源列表")
    @GetMapping("/favorite/list")
    public Result getStudentFavoriteResources(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "分组名称") @RequestParam(required = false) String groupName) {

        List<Map<String, Object>> favoriteResources = learningResourceService.getStudentFavoriteResources(studentId, groupName);

        return Result.ok(favoriteResources).message("获取学生收藏的资源列表成功");
    }

    /**
     * 记录学习资源学习情况
     * @param learning 学习记录
     * @return 记录结果
     */
    @ApiOperation("记录学习资源学习情况")
    @PostMapping("/learning/record")
    public Result recordResourceLearning(@RequestBody StudentResourceLearning learning) {
        boolean success = learningResourceService.recordResourceLearning(learning);

        if (success) {
            return Result.ok().message("记录学习资源学习情况成功");
        } else {
            return Result.fail().message("记录学习资源学习情况失败");
        }
    }

    /**
     * 更新学习资源学习进度
     * @param id 记录ID
     * @param progress 学习进度
     * @param isCompleted 是否完成
     * @return 更新结果
     */
    @ApiOperation("更新学习资源学习进度")
    @PostMapping("/learning/progress")
    public Result updateLearningProgress(
            @ApiParam(value = "记录ID", required = true) @RequestParam String id,
            @ApiParam(value = "学习进度", required = true) @RequestParam Integer progress,
            @ApiParam(value = "是否完成", required = true) @RequestParam Boolean isCompleted) {

        boolean success = learningResourceService.updateLearningProgress(id, progress, isCompleted);

        if (success) {
            return Result.ok().message("更新学习资源学习进度成功");
        } else {
            return Result.fail().message("更新学习资源学习进度失败");
        }
    }

    /**
     * 提交学习资源评分和反馈
     * @param id 记录ID
     * @param rating 评分
     * @param feedback 反馈
     * @return 提交结果
     */
    @ApiOperation("提交学习资源评分和反馈")
    @PostMapping("/learning/feedback")
    public Result submitLearningFeedback(
            @ApiParam(value = "记录ID", required = true) @RequestParam String id,
            @ApiParam(value = "评分", required = true) @RequestParam Integer rating,
            @ApiParam(value = "反馈") @RequestParam(required = false) String feedback) {

        boolean success = learningResourceService.submitLearningFeedback(id, rating, feedback);

        if (success) {
            return Result.ok().message("提交学习资源评分和反馈成功");
        } else {
            return Result.fail().message("提交学习资源评分和反馈失败");
        }
    }

    /**
     * 获取学生的资源学习记录
     * @param studentId 学生ID
     * @param isCompleted 是否完成，可为空
     * @return 学习记录列表
     */
    @ApiOperation("获取学生的资源学习记录")
    @GetMapping("/learning/records")
    public Result getStudentLearningRecords(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "是否完成") @RequestParam(required = false) Boolean isCompleted) {

        List<Map<String, Object>> learningRecords = learningResourceService.getStudentLearningRecords(studentId, isCompleted);

        return Result.ok(learningRecords).message("获取学生的资源学习记录成功");
    }

    /**
     * 基于学生薄弱环节推荐学习资源
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param limit 限制数量
     * @return 推荐的资源列表
     */
    @ApiOperation("基于学生薄弱环节推荐学习资源")
    @GetMapping("/recommend/weakPoints")
    public Result recommendResourcesByWeakPoints(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "学科ID", required = true) @RequestParam String subjectId,
            @ApiParam(value = "限制数量", defaultValue = "5") @RequestParam(defaultValue = "5") int limit) {

        List<Map<String, Object>> recommendedResources = learningResourceService.recommendResourcesByWeakPoints(studentId, subjectId, limit);

        return Result.ok(recommendedResources).message("基于学生薄弱环节推荐学习资源成功");
    }

    /**
     * 基于学生学习历史推荐学习资源
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 推荐的资源列表
     */
    @ApiOperation("基于学生学习历史推荐学习资源")
    @GetMapping("/recommend/history")
    public Result recommendResourcesByHistory(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "限制数量", defaultValue = "5") @RequestParam(defaultValue = "5") int limit) {

        List<Map<String, Object>> recommendedResources = learningResourceService.recommendResourcesByHistory(studentId, limit);

        return Result.ok(recommendedResources).message("基于学生学习历史推荐学习资源成功");
    }

    /**
     * 基于学生兴趣推荐学习资源
     * @param studentId 学生ID
     * @param limit 限制数量
     * @return 推荐的资源列表
     */
    @ApiOperation("基于学生兴趣推荐学习资源")
    @GetMapping("/recommend/interest")
    public Result recommendResourcesByInterest(
            @ApiParam(value = "学生ID", required = true) @RequestParam String studentId,
            @ApiParam(value = "限制数量", defaultValue = "5") @RequestParam(defaultValue = "5") int limit) {

        List<Map<String, Object>> recommendedResources = learningResourceService.recommendResourcesByInterest(studentId, limit);

        return Result.ok(recommendedResources).message("基于学生兴趣推荐学习资源成功");
    }

    /**
     * 获取热门学习资源
     * @param subjectId 学科ID，可为空
     * @param limit 限制数量
     * @return 热门资源列表
     */
    @ApiOperation("获取热门学习资源")
    @GetMapping("/hot")
    public Result getHotResources(
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "限制数量", defaultValue = "5") @RequestParam(defaultValue = "5") int limit) {

        List<LearningResource> hotResources = learningResourceService.getHotResources(subjectId, limit);

        return Result.ok(hotResources).message("获取热门学习资源成功");
    }

    /**
     * 获取最新学习资源
     * @param subjectId 学科ID，可为空
     * @param limit 限制数量
     * @return 最新资源列表
     */
    @ApiOperation("获取最新学习资源")
    @GetMapping("/latest")
    public Result getLatestResources(
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "限制数量", defaultValue = "5") @RequestParam(defaultValue = "5") int limit) {

        List<LearningResource> latestResources = learningResourceService.getLatestResources(subjectId, limit);

        return Result.ok(latestResources).message("获取最新学习资源成功");
    }

    /**
     * 获取高评分学习资源
     * @param subjectId 学科ID，可为空
     * @param limit 限制数量
     * @return 高评分资源列表
     */
    @ApiOperation("获取高评分学习资源")
    @GetMapping("/topRated")
    public Result getTopRatedResources(
            @ApiParam(value = "学科ID") @RequestParam(required = false) String subjectId,
            @ApiParam(value = "限制数量", defaultValue = "5") @RequestParam(defaultValue = "5") int limit) {

        List<LearningResource> topRatedResources = learningResourceService.getTopRatedResources(subjectId, limit);

        return Result.ok(topRatedResources).message("获取高评分学习资源成功");
    }
}
