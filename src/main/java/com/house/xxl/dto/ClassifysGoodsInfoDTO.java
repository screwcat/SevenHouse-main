package com.house.xxl.dto;

import com.house.xxl.model.Alcohols;
import lombok.Data;

import java.util.List;

@Data
public class ClassifysGoodsInfoDTO {

    private Integer id;

    private String name;

    List<Alcohols> goods;

}
