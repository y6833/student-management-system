package com.yangy.service;

import com.yangy.entity.KnowledgePoint;
import com.yangy.entity.KnowledgeRelation;
import com.yangy.entity.StudentKnowledgeMastery;

import java.util.List;
import java.util.Map;

/**
 * 知识点服务接口
 */
public interface KnowledgePointService {
    
    /**
     * 添加知识点
     * @param knowledgePoint 知识点信息
     * @return 是否添加成功
     */
    boolean addKnowledgePoint(KnowledgePoint knowledgePoint);
    
    /**
     * 更新知识点
     * @param knowledgePoint 知识点信息
     * @return 是否更新成功
     */
    boolean updateKnowledgePoint(KnowledgePoint knowledgePoint);
    
    /**
     * 删除知识点
     * @param id 知识点ID
     * @return 是否删除成功
     */
    boolean deleteKnowledgePoint(String id);
    
    /**
     * 根据ID获取知识点
     * @param id 知识点ID
     * @return 知识点信息
     */
    KnowledgePoint getKnowledgePointById(String id);
    
    /**
     * 根据学科ID获取知识点列表
     * @param subjectId 学科ID
     * @return 知识点列表
     */
    List<KnowledgePoint> getKnowledgePointsBySubjectId(String subjectId);
    
    /**
     * 根据父知识点ID获取子知识点列表
     * @param parentId 父知识点ID
     * @return 子知识点列表
     */
    List<KnowledgePoint> getKnowledgePointsByParentId(String parentId);
    
    /**
     * 获取知识点树结构
     * @param subjectId 学科ID
     * @return 知识点树结构
     */
    List<Map<String, Object>> getKnowledgePointTree(String subjectId);
    
    /**
     * 添加知识点关联
     * @param relation 知识点关联信息
     * @return 是否添加成功
     */
    boolean addKnowledgeRelation(KnowledgeRelation relation);
    
    /**
     * 删除知识点关联
     * @param id 关联ID
     * @return 是否删除成功
     */
    boolean deleteKnowledgeRelation(String id);
    
    /**
     * 获取知识点关联列表
     * @param knowledgeId 知识点ID
     * @return 关联列表
     */
    List<KnowledgeRelation> getKnowledgeRelations(String knowledgeId);
    
    /**
     * 获取知识点关联图数据
     * @param subjectId 学科ID
     * @return 关联图数据
     */
    Map<String, Object> getKnowledgeRelationGraph(String subjectId);
    
    /**
     * 更新学生知识点掌握度
     * @param studentId 学生ID
     * @param knowledgeId 知识点ID
     * @param isCorrect 是否回答正确
     * @return 是否更新成功
     */
    boolean updateStudentKnowledgeMastery(String studentId, String knowledgeId, boolean isCorrect);
    
    /**
     * 获取学生知识点掌握度
     * @param studentId 学生ID
     * @param knowledgeId 知识点ID
     * @return 掌握度信息
     */
    StudentKnowledgeMastery getStudentKnowledgeMastery(String studentId, String knowledgeId);
    
    /**
     * 获取学生知识点掌握度列表
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 掌握度列表
     */
    List<StudentKnowledgeMastery> getStudentKnowledgeMasteryList(String studentId, String subjectId);
    
    /**
     * 获取学生薄弱知识点
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @param threshold 阈值，低于该值的视为薄弱知识点
     * @return 薄弱知识点列表
     */
    List<Map<String, Object>> getStudentWeakKnowledgePoints(String studentId, String subjectId, double threshold);
    
    /**
     * 获取知识点掌握度雷达图数据
     * @param studentId 学生ID
     * @param subjectId 学科ID
     * @return 雷达图数据
     */
    Map<String, Object> getKnowledgeMasteryRadarData(String studentId, String subjectId);
}
