package com.house.xxl.web;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.house.xxl.common.Result;
import com.house.xxl.dto.ClassifysGoodsInfoDTO;
import com.house.xxl.model.Alcohols;
import com.house.xxl.model.AlcoholsSku;
import com.house.xxl.model.Category;
import com.house.xxl.service.AlcoholsService;
import com.house.xxl.service.AlcoholsSkuService;
import com.house.xxl.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author auther: xxl
 * @since 2022-10-02
 */
@Api(value = "酒类接口", tags = "酒相关的接口")
@RestController
@RequestMapping("/alcohols")
public class AlcoholsController {

    @Resource
    private AlcoholsService alcoholsService;

    @Resource
    private AlcoholsSkuService alcoholsSkuService;

    @Resource
    private CategoryService categoryService;

    @ApiOperation(value = "管理员新增酒", notes = "管理员新增酒")
    @PostMapping("addAlcohols")
    @Transactional(rollbackFor = Exception.class)
    public Result addAlcoholsAndSku(@RequestBody Alcohols alcohols) {
        if (StringUtils.isBlank(alcohols.getAlcoType()) ||
                StringUtils.isBlank(alcohols.getName())) {
            return Result.error("参数缺失");
        }
        long alcId = System.currentTimeMillis() / 10 / 1000;//生成十位酒的id

        alcohols.setAlcoId(alcId);
        alcohols.setTime(LocalDateTime.now());
        alcohols.setUpdateTime(LocalDateTime.now());
        alcohols.setAlcoStatus("0");
        //酒对应多种规格
//        List<AlcoholsSku> alcoholsSkus = alcohols.getAlcoholsSku();
//        alcoholsSkus.stream().forEach(item -> {
//            item.setAlcoId(alcId);
//            item.setCreateTime(LocalDateTime.now());
//            item.setUpdateTime(LocalDateTime.now());
//            item.setId(alcIdSku);
//            alcoholsSkuService.save(item);
//        });
        boolean save = alcoholsService.save(alcohols);

        if (save) {
            return Result.success();
        }
        return Result.error();
    }

    @ApiOperation(value = "管理员修改酒和酒的规格", notes = "管理员修改酒和酒的规格")
    @PostMapping("updateAlcoholsAndSku")
    @Transactional(rollbackFor = Exception.class)
    public Result updateAlcoholsAndSku(@RequestBody Alcohols alcohols) {
        alcohols.setUpdateTime(LocalDateTime.now());
        alcohols.setAlcoStatus("0");
        List<AlcoholsSku> alcoholsSkus = alcohols.getAlcoholsSku();
        alcoholsSkus.stream().forEach(item -> {
            item.setUpdateTime(LocalDateTime.now());
            alcoholsSkuService.updateById(item);
        });
        boolean save = alcoholsService.updateById(alcohols);
        if (save) {
            return Result.success();
        }
        return Result.error();
    }


    @ApiOperation(value = "管理员删除或者下架酒和酒的规格", notes = "是删除type传del,下架传sub")
    @GetMapping("delOrSubAlcoholsAndSku")
    @Transactional(rollbackFor = Exception.class)
    public Result delAlcoholsAndSku(@RequestParam("id") String id, @RequestParam("type") String type) {
        if (!type.equals("del") && !type.equals("sub")) {
            return Result.error("参数有误");
        }
        Alcohols serviceById = alcoholsService.getById(id);
        if (type.equals("del")) {
            serviceById.setAlcoStatus("2");
        } else if (type.equals("sub")) {
            if (serviceById.getAlcoStatus().equals("0")) {
                serviceById.setAlcoStatus("1");
            } else {
                serviceById.setAlcoStatus("0");
            }
        }
        boolean update = alcoholsService.updateById(serviceById);
        if (update) {
            return Result.success();
        }
        return Result.error();
    }


    @ApiOperation(value = "获取所有正在销售的酒", notes = "酒的状态,0正常，1下架，2删除 ")
    @GetMapping("getAllAlc")
    @Transactional(rollbackFor = Exception.class)
    public Result getAllAlc(@RequestParam(required = false, defaultValue = "1") Integer pageNum,
                            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                            @RequestParam(name = "name", required = false) String name,
                            @RequestParam(name = "type", required = false) String type
    ) {
        Page<Alcohols> alcoholsList = alcoholsService.page(new Page<Alcohols>(pageNum, pageSize), new QueryWrapper<Alcohols>()
                .eq(StringUtils.isNotBlank(type), "alco_status", type).like(StringUtils.isNotBlank(name), "name", name));
        alcoholsList.getRecords().stream().forEach(item -> {
            Long alcoId = item.getAlcoId();
            List<AlcoholsSku> list = alcoholsSkuService.list(new QueryWrapper<AlcoholsSku>().eq("alco_id", alcoId));
            Category category = categoryService.getById(item.getAlcoType());
            if (category != null) {
                item.setAlcoTypeName(category.getName());
                if (list != null) {
                    item.setAlcoholsSku(list);
                }
            }

        });
        return Result.success(alcoholsList);
    }

    @ApiOperation(value = "模糊查询酒的信息", notes = "模糊查询酒的信息")
    @GetMapping("likeAlc")
    public Result likeAlc(@RequestParam("name") String name) {
        List<Alcohols> alcoholsList = alcoholsService.list(new QueryWrapper<Alcohols>().like("alco_name", name));
        alcoholsList.stream().forEach(item -> {
            Long alcoId = item.getAlcoId();
            List<AlcoholsSku> list = alcoholsSkuService.list(new QueryWrapper<AlcoholsSku>().eq("alco_id", alcoId));
            if (list != null) {
                item.setAlcoholsSku(list);
            }
        });
        return Result.success(alcoholsList);
    }

    @ApiOperation(value = "获取某一个类别正在销售的酒和酒的规格", notes = "获取某一个类别正在销售的酒和酒的规格")
    @GetMapping("getAllAlcAndSku/{id}")
    @Transactional
    public Result getAllAlcAndSku(@PathVariable int id) {
        List<Alcohols> alcoholsTypeList = alcoholsService.list(new QueryWrapper<Alcohols>().eq("alco_status", "0").eq("alco_type", id));
        if (alcoholsTypeList != null) {
            alcoholsTypeList.forEach(item -> {
                List<AlcoholsSku> alcoholsSkus = alcoholsSkuService.list(new QueryWrapper<AlcoholsSku>().eq("alco_id", item.getAlcoId()));
                item.setAlcoholsSkuList(alcoholsSkus);
            });
        }

        return Result.success(alcoholsTypeList);
    }



    @ApiOperation(value = "获取所有商品", notes = "获取所有商品，包括分类，规格")
    @GetMapping("getClassifyGoods")
    @Transactional
    public Result getClassifyGoods() {
        List<ClassifysGoodsInfoDTO> classifyGoodsList = alcoholsService.getClassifyGoods();
        return Result.success(classifyGoodsList);
    }


    @ApiOperation(value = "导入JSON", notes = "将JSON转化成数据保存")
    @PostMapping("importJson")
    public Result importJson(@RequestBody List<Map> request) {
        for(Map item : request){
            Alcohols alcohols = new Alcohols();
            alcohols.setName(item.get("title").toString());
            alcohols.setImgUrl(item.get("image").toString());
            alcohols.setAlcoOrigin("中国");
            alcohols.setAlcoSupplier("味香餐馆");
            alcohols.setAlcoType("9");
            alcohols.setAlcoTypeName("本店热色");
            alcohols.setAlcoDec(item.get("title").toString());
            alcohols.setAlcoProfit("5");
            alcohols.setAlcoCap(500);
            alcohols.setAlcoOriginprice(new BigDecimal(item.get("price").toString()));
            alcohols.setAlcoStatus("0");
            alcohols.setAlcoRemarks(item.get("title").toString());
            alcohols.setTime(LocalDateTime.now());
            alcohols.setUpdateTime(LocalDateTime.now());
            alcoholsService.saveCategory(alcohols);
            Long alcoId = alcohols.getAlcoId();
            AlcoholsSku alcoholsSku = new AlcoholsSku();
            alcoholsSku.setAlcoId(alcoId);
            alcoholsSku.setSkuCap("标配");
            alcoholsSku.setSkuSellprice(new BigDecimal(item.get("price").toString()));
            alcoholsSku.setSkuStock(9999);
            alcoholsSku.setCreateTime(LocalDateTime.now());
            alcoholsSku.setUpdateTime(LocalDateTime.now());
            alcoholsSkuService.save(alcoholsSku);
        }
        return Result.success();
    }

}

