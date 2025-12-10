package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学科能力实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_subject_abilities")
public class SubjectAbility {
    /**
     * 能力ID
     */
    private String id;
    
    /**
     * 学科ID
     */
    private String subjectId;
    
    /**
     * 能力名称
     */
    private String name;
    
    /**
     * 能力描述
     */
    private String description;
    
    /**
     * 权重
     */
    private BigDecimal weight;
    
    /**
     * 创建时间
     */
    private Date createTime;
}
