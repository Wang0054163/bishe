package com.wardrobe.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 穿搭方案实体类
 */
@Data
@TableName("outfit")
public class Outfit implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 穿搭方案ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所属用户ID
     */
    private Long userId;

    /**
     * 穿搭方案名称
     */
    private String name;

    /**
     * 穿搭描述
     */
    private String description;

    /**
     * 适用场合
     */
    private String occasion;

    /**
     * 风格
     */
    private String style;

    /**
     * 穿搭方案（衣物ID列表，JSON格式）
     */
    private String items;

    /**
     * AI推荐理由
     */
    private String reason;

    /**
     * 是否收藏（0-否，1-是）
     */
    private Integer favorite;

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
