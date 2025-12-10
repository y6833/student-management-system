package com.yangy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yangy.entity.SubjectAbility;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学科能力Mapper接口
 */
@Mapper
public interface SubjectAbilityMapper extends BaseMapper<SubjectAbility> {
    
    /**
     * 根据学科ID获取能力列表
     * @param subjectId 学科ID
     * @return 能力列表
     */
    @Select("SELECT * FROM tb_subject_abilities WHERE subject_id = #{subjectId}")
    List<SubjectAbility> findBySubjectId(@Param("subjectId") String subjectId);
    
    /**
     * 根据能力类型获取能力列表
     * @param abilityType 能力类型
     * @return 能力列表
     */
    @Select("SELECT * FROM tb_subject_abilities WHERE ability_type = #{abilityType}")
    List<SubjectAbility> findByAbilityType(@Param("abilityType") String abilityType);
}
