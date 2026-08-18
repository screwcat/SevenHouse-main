package com.house.xxl.dao;

import com.house.xxl.dto.ClassifysGoodsInfoDTO;
import com.house.xxl.model.Alcohols;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author auther: xxl
 * @since 2022-10-02
 */
public interface AlcoholsMapper extends BaseMapper<Alcohols> {

    List<ClassifysGoodsInfoDTO> getClassifyGoods();

}
