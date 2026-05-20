package com.wardrobe.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 衣物实体类
 */
@Data
@TableName("clothing")
public class Clothing implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 衣物ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所属用户ID
     */
    private Long userId;

    /**
     * 衣物名称
     */
    private String name;

    /**
     * 衣物类型（上衣、裤子、裙子、外套、鞋子、配饰）
     */
    private String type;

    /**
     * 衣物图片URL
     */
    private String imageUrl;

    /**
     * 颜色
     */
    private String color;

    /**
     * 适合季节
     */
    private String season;

    /**
     * 品牌
     */
    private String brand;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 标签（JSON格式）
     */
    private String tags;

    /**
     * 描述
     */
    private String description;

    /**
     * AI识别结果（JSON格式）
     */
    private String aiRecognition;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记
     */
    @TableLogic
    private Integer deleted;
}
