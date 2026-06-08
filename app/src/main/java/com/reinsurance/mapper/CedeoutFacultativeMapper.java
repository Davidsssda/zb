package com.reinsurance.mapper;

import com.reinsurance.domain.CedeoutFacultativeEntity;
import com.reinsurance.query.CedeoutFacultativeQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * 临分数据Mapper接口
 *
 * @author admin
 * @date 2024-05-31
 */
public interface CedeoutFacultativeMapper {
    /**
     * 查询临分数据
     *
     * @param id 临分数据主键
     * @return 临分数据
     */
     CedeoutFacultativeEntity selectCedeoutFacultativeById(Long id);

    /**
     * 查询临分数据列表
     *
     * @param cedeoutFacultativeQuery 临分数据
     * @return 临分数据集合
     */
    List<CedeoutFacultativeEntity> selectCedeoutFacultativeList(CedeoutFacultativeQuery cedeoutFacultativeQuery);

    /**
     * 新增临分数据
     *
     * @param cedeoutFacultativeEntity 临分数据
     * @return 结果
     */
    int insertCedeoutFacultative(CedeoutFacultativeEntity cedeoutFacultativeEntity);

    /**
     * 修改临分数据
     *
     * @param cedeoutFacultativeEntity 临分数据
     * @return 结果
     */
    int updateCedeoutFacultative(CedeoutFacultativeEntity cedeoutFacultativeEntity);

    /**
     * 删除临分数据
     *
     * @param id 临分数据主键
     * @return 结果
     */
    int deleteCedeoutFacultativeById(Long id);

    /**
     * 批量删除临分数据
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteCedeoutFacultativeByIds(Long[] ids);

    /**
     * 批量查询
     * @param ids
     * @return
     */
    List<CedeoutFacultativeEntity> selectCedeoutFacultativeByIds(@Param("ids") List<Long> ids);

}
