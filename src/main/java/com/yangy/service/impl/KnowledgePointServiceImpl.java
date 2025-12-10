package com.yangy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yangy.entity.KnowledgePoint;
import com.yangy.entity.KnowledgeRelation;
import com.yangy.entity.StudentKnowledgeMastery;
import com.yangy.mapper.KnowledgePointMapper;
import com.yangy.mapper.KnowledgeRelationMapper;
import com.yangy.mapper.StudentKnowledgeMasteryMapper;
import com.yangy.service.KnowledgePointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 知识点服务实现类
 */
@Service
public class KnowledgePointServiceImpl implements KnowledgePointService {

    @Autowired
    private KnowledgePointMapper knowledgePointMapper;

    @Autowired
    private KnowledgeRelationMapper knowledgeRelationMapper;

    @Autowired
    private StudentKnowledgeMasteryMapper studentKnowledgeMasteryMapper;

    /**
     * 添加知识点
     * @param knowledgePoint 知识点信息
     * @return 是否添加成功
     */
    @Override
    @Transactional
    public boolean addKnowledgePoint(KnowledgePoint knowledgePoint) {
        // 设置ID和创建时间
        knowledgePoint.setId(UUID.randomUUID().toString().replace("-", ""));
        knowledgePoint.setCreateTime(new Date());
        knowledgePoint.setUpdateTime(new Date());

        // 如果没有设置排序号，则设置为0
        if (knowledgePoint.getOrderNum() == null) {
            knowledgePoint.setOrderNum(0);
        }

        // 如果没有设置难度级别，则设置为1
        if (knowledgePoint.getLevel() == null) {
            knowledgePoint.setLevel(1);
        }

        return knowledgePointMapper.insert(knowledgePoint) > 0;
    }

    /**
     * 更新知识点
     * @param knowledgePoint 知识点信息
     * @return 是否更新成功
     */
    @Override
    @Transactional
    public boolean updateKnowledgePoint(KnowledgePoint knowledgePoint) {
        // 设置更新时间
        knowledgePoint.setUpdateTime(new Date());

        return knowledgePointMapper.updateById(knowledgePoint) > 0;
    }

    /**
     * 删除知识点
     * @param id 知识点ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    public boolean deleteKnowledgePoint(String id) {
        // 检查是否有子知识点
        QueryWrapper<KnowledgePoint> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("parent_id", id);
        Long childCount = knowledgePointMapper.selectCount(queryWrapper);
        int childCountInt = childCount != null ? childCount.intValue() : 0;

        if (childCountInt > 0) {
            // 有子知识点，不能删除
            return false;
        }

        // 删除知识点关联
        QueryWrapper<KnowledgeRelation> relationQueryWrapper = new QueryWrapper<>();
        relationQueryWrapper.eq("source_id", id).or().eq("target_id", id);
        knowledgeRelationMapper.delete(relationQueryWrapper);

        // 删除学生知识点掌握度记录
        QueryWrapper<StudentKnowledgeMastery> masteryQueryWrapper = new QueryWrapper<>();
        masteryQueryWrapper.eq("knowledge_id", id);
        studentKnowledgeMasteryMapper.delete(masteryQueryWrapper);

        // 删除知识点
        return knowledgePointMapper.deleteById(id) > 0;
    }

    /**
     * 根据ID获取知识点
     * @param id 知识点ID
     * @return 知识点信息
     */
    @Override
    public KnowledgePoint getKnowledgePointById(String id) {
        return knowledgePointMapper.selectById(id);
    }

    /**
     * 根据学科ID获取知识点列表
     * @param subjectId 学科ID
     * @return 知识点列表
     */
    @Override
    public List<KnowledgePoint> getKnowledgePointsBySubjectId(String subjectId) {
        return knowledgePointMapper.findBySubjectId(subjectId);
    }

    /**
     * 根据父知识点ID获取子知识点列表
     * @param parentId 父知识点ID
     * @return 子知识点列表
     */
    @Override
    public List<KnowledgePoint> getKnowledgePointsByParentId(String parentId) {
        return knowledgePointMapper.findByParentId(parentId);
    }

    /**
     * 获取知识点树结构
     * @param subjectId 学科ID
     * @return 知识点树结构
     */
    @Override
    public List<Map<String, Object>> getKnowledgePointTree(String subjectId) {
        // 获取根知识点
        List<KnowledgePoint> rootPoints = knowledgePointMapper.findRootKnowledgePoints(subjectId);

        // 构建树结构
        List<Map<String, Object>> tree = new ArrayList<>();
        for (KnowledgePoint rootPoint : rootPoints) {
            Map<String, Object> node = buildKnowledgePointTreeNode(rootPoint);
            tree.add(node);
        }

        return tree;
    }

    /**
     * 构建知识点树节点
     * @param knowledgePoint 知识点
     * @return 树节点
     */
    private Map<String, Object> buildKnowledgePointTreeNode(KnowledgePoint knowledgePoint) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", knowledgePoint.getId());
        node.put("name", knowledgePoint.getName());
        node.put("description", knowledgePoint.getDescription());
        node.put("level", knowledgePoint.getLevel());

        // 获取子知识点
        List<KnowledgePoint> children = knowledgePointMapper.findByParentId(knowledgePoint.getId());

        if (!children.isEmpty()) {
            List<Map<String, Object>> childNodes = new ArrayList<>();
            for (KnowledgePoint child : children) {
                Map<String, Object> childNode = buildKnowledgePointTreeNode(child);
                childNodes.add(childNode);
            }
            node.put("children", childNodes);
        }

        return node;
    }

    /**
     * 添加知识点关联
     * @param relation 知识点关联信息
     * @return 是否添加成功
     */
    @Override
    @Transactional
    public boolean addKnowledgeRelation(KnowledgeRelation relation) {
        // 设置ID和创建时间
        relation.setId(UUID.randomUUID().toString().replace("-", ""));
        relation.setCreateTime(new Date());

        // 如果没有设置权重，则设置为1
        if (relation.getWeight() == null) {
            relation.setWeight(BigDecimal.ONE);
        }

        return knowledgeRelationMapper.insert(relation) > 0;
    }

    /**
     * 删除知识点关联
     * @param id 关联ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    public boolean deleteKnowledgeRelation(String id) {
        return knowledgeRelationMapper.deleteById(id) > 0;
    }

    /**
     * 获取知识点关联列表
     * @param knowledgeId 知识点ID
     * @return 关联列表
     */
    @Override
    public List<KnowledgeRelation> getKnowledgeRelations(String knowledgeId) {
        QueryWrapper<KnowledgeRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("source_id", knowledgeId).or().eq("target_id", knowledgeId);

        return knowledgeRelationMapper.selectList(queryWrapper);
    }

    /**
     * 获取知识点关联图数据
     * @param subjectId 学科ID
     * @return 关联图数据
     */
    @Override
    public Map<String, Object> getKnowledgeRelationGraph(String subjectId) {
        // 获取学科下的所有知识点
        List<KnowledgePoint> knowledgePoints = knowledgePointMapper.findBySubjectId(subjectId);

        // 准备节点和边的数据
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> edges = new ArrayList<>();

        // 添加节点
        for (KnowledgePoint point : knowledgePoints) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", point.getId());
            node.put("name", point.getName());
            node.put("level", point.getLevel());
            nodes.add(node);
        }

        // 获取所有知识点ID
        List<String> knowledgeIds = new ArrayList<>();
        for (KnowledgePoint point : knowledgePoints) {
            knowledgeIds.add(point.getId());
        }

        // 获取所有关联
        QueryWrapper<KnowledgeRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("source_id", knowledgeIds).and(wrapper -> wrapper.in("target_id", knowledgeIds));
        List<KnowledgeRelation> relations = knowledgeRelationMapper.selectList(queryWrapper);

        // 添加边
        for (KnowledgeRelation relation : relations) {
            Map<String, Object> edge = new HashMap<>();
            edge.put("source", relation.getSourceId());
            edge.put("target", relation.getTargetId());
            edge.put("type", relation.getRelationType());
            edge.put("weight", relation.getWeight());
            edges.add(edge);
        }

        // 返回图数据
        Map<String, Object> graphData = new HashMap<>();
        graphData.put("nodes", nodes);
        graphData.put("edges", edges);

        return graphData;
    }

    /**
     * 更新学生知识点掌握度
     * @param studentId 学生ID
     * @param knowledgeId 知识点ID
     * @param isCorrect 是否回答正确
     * @return 是否更新成功
     */
    @Override
    @Transactional
    public boolean updateStudentKnowledgeMastery(String studentId, String knowledgeId, boolean isCorrect) {
        // 查询学生知识点掌握度记录
        QueryWrapper<StudentKnowledgeMastery> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId).eq("knowledge_id", knowledgeId);
        StudentKnowledgeMastery mastery = studentKnowledgeMasteryMapper.selectOne(queryWrapper);

        if (mastery == null) {
            // 如果不存在，则创建新记录
            mastery = new StudentKnowledgeMastery();
            mastery.setId(UUID.randomUUID().toString().replace("-", ""));
            mastery.setStudentId(studentId);
            mastery.setKnowledgeId(knowledgeId);
            mastery.setMasteryLevel(BigDecimal.ZERO);
            mastery.setPracticeCount(0);
            mastery.setCorrectCount(0);
            mastery.setLastPracticeTime(new Date());
            mastery.setUpdateTime(new Date());
        }

        // 更新练习次数和正确次数
        mastery.setPracticeCount(mastery.getPracticeCount() + 1);
        if (isCorrect) {
            mastery.setCorrectCount(mastery.getCorrectCount() + 1);
        }

        // 更新掌握程度
        double correctRate = (double) mastery.getCorrectCount() / mastery.getPracticeCount();
        // 掌握程度计算公式：正确率 * 100，并考虑练习次数的影响
        double masteryLevel = correctRate * 100;
        // 练习次数越多，掌握程度越稳定
        if (mastery.getPracticeCount() < 5) {
            masteryLevel = masteryLevel * (0.5 + 0.1 * mastery.getPracticeCount());
        }

        mastery.setMasteryLevel(new BigDecimal(masteryLevel).setScale(2, RoundingMode.HALF_UP));
        mastery.setLastPracticeTime(new Date());
        mastery.setUpdateTime(new Date());

        if (mastery.getId() == null) {
            // 新记录，插入
            return studentKnowledgeMasteryMapper.insert(mastery) > 0;
        } else {
            // 已有记录，更新
            return studentKnowledgeMasteryMapper.updateById(mastery) > 0;
        }
    }

    /**
     * 获取学生知识点掌握度
     * @param studentId 学生ID
     * @param knowledgeId 知识点ID
     * @return 掌握度信息
     */
    @Override
    public StudentKnowledgeMastery getStudentKnowledgeMastery(String studentId, String knowledgeId) {
        QueryWrapper<StudentKnowledgeMastery> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId).eq("knowledge_id", knowledgeId);

        return studentKnowledgeMasteryMapper.selectOne(queryWrapper);
    }

    /**
     * 获取学生知识点掌握度列表
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 掌握度列表
     */
    @Override
    public List<StudentKnowledgeMastery> getStudentKnowledgeMasteryList(String studentId, String subjectId) {
        return studentKnowledgeMasteryMapper.findByStudentIdAndSubjectId(studentId, subjectId);
    }

    /**
     * 获取学生薄弱知识点
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param threshold 阈值，低于该值的视为薄弱知识点
     * @return 薄弱知识点列表
     */
    @Override
    public List<Map<String, Object>> getStudentWeakKnowledgePoints(String studentId, String subjectId, double threshold) {
        // 获取学生知识点掌握度列表
        List<StudentKnowledgeMastery> masteryList = studentKnowledgeMasteryMapper.findByStudentIdAndSubjectId(studentId, subjectId);

        // 筛选出薄弱知识点
        List<Map<String, Object>> weakPoints = new ArrayList<>();
        for (StudentKnowledgeMastery mastery : masteryList) {
            if (mastery.getMasteryLevel().doubleValue() < threshold) {
                // 获取知识点信息
                KnowledgePoint knowledgePoint = knowledgePointMapper.selectById(mastery.getKnowledgeId());

                if (knowledgePoint != null) {
                    Map<String, Object> weakPoint = new HashMap<>();
                    weakPoint.put("knowledgeId", knowledgePoint.getId());
                    weakPoint.put("knowledgeName", knowledgePoint.getName());
                    weakPoint.put("description", knowledgePoint.getDescription());
                    weakPoint.put("level", knowledgePoint.getLevel());
                    weakPoint.put("masteryLevel", mastery.getMasteryLevel());
                    weakPoint.put("practiceCount", mastery.getPracticeCount());
                    weakPoint.put("correctCount", mastery.getCorrectCount());

                    weakPoints.add(weakPoint);
                }
            }
        }

        // 按掌握程度升序排序
        weakPoints.sort((p1, p2) -> {
            BigDecimal level1 = (BigDecimal) p1.get("masteryLevel");
            BigDecimal level2 = (BigDecimal) p2.get("masteryLevel");
            return level1.compareTo(level2);
        });

        return weakPoints;
    }

    /**
     * 获取知识点掌握度雷达图数据
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 雷达图数据
     */
    @Override
    public Map<String, Object> getKnowledgeMasteryRadarData(String studentId, String subjectId) {
        // 获取学科下的所有知识点
        List<KnowledgePoint> knowledgePoints = knowledgePointMapper.findBySubjectId(subjectId);

        // 获取学生知识点掌握度列表
        List<StudentKnowledgeMastery> masteryList = studentKnowledgeMasteryMapper.findByStudentIdAndSubjectId(studentId, subjectId);

        // 将掌握度列表转换为Map，方便查询
        Map<String, StudentKnowledgeMastery> masteryMap = new HashMap<>();
        for (StudentKnowledgeMastery mastery : masteryList) {
            masteryMap.put(mastery.getKnowledgeId(), mastery);
        }

        // 准备雷达图数据
        List<String> indicators = new ArrayList<>(); // 指标名称
        List<Double> values = new ArrayList<>(); // 指标值

        for (KnowledgePoint point : knowledgePoints) {
            indicators.add(point.getName());

            // 获取掌握度
            StudentKnowledgeMastery mastery = masteryMap.get(point.getId());
            double masteryLevel = mastery != null ? mastery.getMasteryLevel().doubleValue() : 0;

            values.add(masteryLevel);
        }

        // 返回雷达图数据
        Map<String, Object> radarData = new HashMap<>();
        radarData.put("indicators", indicators);
        radarData.put("values", values);

        return radarData;
    }
}
