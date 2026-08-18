package com.house.xxl.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.house.xxl.dto.ClassifysGoodsInfoDTO;
import com.house.xxl.model.Alcohols;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author auther: xxl
 * @since 2022-10-02
 */
public interface AlcoholsService extends IService<Alcohols> {

    int saveCategory(Alcohols alcohols);

    List<ClassifysGoodsInfoDTO>  getClassifyGoods();
}
