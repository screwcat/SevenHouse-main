package com.house.xxl.service.impl;

import com.house.xxl.dao.CategoryMapper;
import com.house.xxl.dto.ClassifysGoodsInfoDTO;
import com.house.xxl.model.Alcohols;
import com.house.xxl.dao.AlcoholsMapper;
import com.house.xxl.model.Category;
import com.house.xxl.service.AlcoholsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author auther: xxl
 * @since 2022-10-02
 */
@Service
public class AlcoholsServiceImpl extends ServiceImpl<AlcoholsMapper, Alcohols> implements AlcoholsService {


    @Resource
    AlcoholsMapper alcoholsMapper;

    @Override
    public int saveCategory(Alcohols alcohols) {
        return alcoholsMapper.insert(alcohols);
    }

    @Override
    public List<ClassifysGoodsInfoDTO> getClassifyGoods() {
        return alcoholsMapper.getClassifyGoods();
    }
}
