package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 学生资源学习记录实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_student_resource_learning")
public class StudentResourceLearning {
    
    /**
     * 记录ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 资源ID
     */
    private String resourceId;
    
    /**
     * 开始学习时间
     */
    private Date startTime;
    
    /**
     * 结束学习时间
     */
    private Date endTime;
    
    /**
     * 学习时长（分钟）
     */
    private Integer duration;
    
    /**
     * 学习进度（百分比）
     */
    private Integer progress;
    
    /**
     * 是否完成
     */
    private Boolean isCompleted;
    
    /**
     * 完成时间
     */
    private Date completionTime;
    
    /**
     * 学习评分（1-5）
     */
    private Integer rating;
    
    /**
     * 学习反馈
     */
    private String feedback;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
