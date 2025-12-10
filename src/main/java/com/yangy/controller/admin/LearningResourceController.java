package com.yangy.controller.admin;

import com.yangy.entity.LearningResource;
import com.yangy.entity.ResourceKnowledge;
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
 * 学习资源控制器
 */
@Api(tags = "学习资源管理")
@RestController
@RequestMapping("/sms/admin/learning/resource")
public class LearningResourceController {

    @Autowired
    private LearningResourceService learningResourceService;

    /**
     * 添加学习资源
     * @param resource 资源信息
     * @return 添加结果
     */
    @ApiOperation("添加学习资源")
    @PostMapping("/add")
    public Result addLearningResource(@RequestBody LearningResource resource) {
        boolean success = learningResourceService.addLearningResource(resource);

        if (success) {
            return Result.ok().message("添加学习资源成功");
        } else {
            return Result.fail().message("添加学习资源失败");
        }
    }

    /**
     * 更新学习资源
     * @param resource 资源信息
     * @return 更新结果
     */
    @ApiOperation("更新学习资源")
    @PutMapping("/update")
    public Result updateLearningResource(@RequestBody LearningResource resource) {
        boolean success = learningResourceService.updateLearningResource(resource);

        if (success) {
            return Result.ok().message("更新学习资源成功");
        } else {
            return Result.fail().message("更新学习资源失败");
        }
    }

    /**
     * 删除学习资源
     * @param id 资源ID
     * @return 删除结果
     */
    @ApiOperation("删除学习资源")
    @DeleteMapping("/delete/{id}")
    public Result deleteLearningResource(@PathVariable String id) {
        boolean success = learningResourceService.deleteLearningResource(id);

        if (success) {
            return Result.ok().message("删除学习资源成功");
        } else {
            return Result.fail().message("删除学习资源失败");
        }
    }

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
     * 添加资源知识点关联
     * @param resourceKnowledge 关联信息
     * @return 添加结果
     */
    @ApiOperation("添加资源知识点关联")
    @PostMapping("/knowledge/add")
    public Result addResourceKnowledge(@RequestBody ResourceKnowledge resourceKnowledge) {
        boolean success = learningResourceService.addResourceKnowledge(resourceKnowledge);

        if (success) {
            return Result.ok().message("添加资源知识点关联成功");
        } else {
            return Result.fail().message("添加资源知识点关联失败");
        }
    }

    /**
     * 删除资源知识点关联
     * @param id 关联ID
     * @return 删除结果
     */
    @ApiOperation("删除资源知识点关联")
    @DeleteMapping("/knowledge/delete/{id}")
    public Result deleteResourceKnowledge(@PathVariable String id) {
        boolean success = learningResourceService.deleteResourceKnowledge(id);

        if (success) {
            return Result.ok().message("删除资源知识点关联成功");
        } else {
            return Result.fail().message("删除资源知识点关联失败");
        }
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
     * 获取知识点关联的资源
     * @param knowledgeId 知识点ID
     * @return 资源列表
     */
    @ApiOperation("获取知识点关联的资源")
    @GetMapping("/knowledge/resources/{knowledgeId}")
    public Result getKnowledgeResources(@PathVariable String knowledgeId) {
        List<LearningResource> resources = learningResourceService.getKnowledgeResources(knowledgeId);

        return Result.ok(resources).message("获取知识点关联的资源成功");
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
     * 获取资源的学习统计数据
     * @param resourceId 资源ID
     * @return 统计数据
     */
    @ApiOperation("获取资源的学习统计数据")
    @GetMapping("/statistics/{resourceId}")
    public Result getResourceStatistics(@PathVariable String resourceId) {
        Map<String, Object> statistics = learningResourceService.getResourceStatistics(resourceId);

        return Result.ok(statistics).message("获取资源的学习统计数据成功");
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
