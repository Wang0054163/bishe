package com.wardrobe.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 意见反馈实体类
 */
@Data
@TableName("feedback")
public class Feedback implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 提交用户ID */
    private Long userId;

    /** 反馈类型：suggestion-建议, bug-问题, other-其他 */
    private String type;

    /** 反馈内容 */
    private String content;

    /** 联系方式（选填） */
    private String contact;

    /** 状态：0-未处理, 1-已处理 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
