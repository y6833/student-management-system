package com.yangy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 学生能力水平实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("tb_student_ability_level")
public class StudentAbilityLevel {
    /**
     * 记录ID
     */
    private String id;
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 能力ID
     */
    private String abilityId;
    
    /**
     * 能力水平：0-100
     */
    private BigDecimal level;
    
    /**
     * 更新时间
     */
    private Date updateTime;
}
