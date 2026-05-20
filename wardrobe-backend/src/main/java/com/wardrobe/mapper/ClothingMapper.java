package com.wardrobe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wardrobe.entity.Clothing;
import org.apache.ibatis.annotations.Mapper;

/**
 * 衣物数据访问层
 */
@Mapper
public interface ClothingMapper extends BaseMapper<Clothing> {
}
