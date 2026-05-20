package com.wardrobe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wardrobe.entity.Outfit;
import org.apache.ibatis.annotations.Mapper;

/**
 * 穿搭方案数据访问层
 */
@Mapper
public interface OutfitMapper extends BaseMapper<Outfit> {
}
