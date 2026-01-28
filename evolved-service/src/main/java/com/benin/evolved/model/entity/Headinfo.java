package com.benin.evolved.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.time.LocalDateTime;


import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Getter
@Setter

public class Headinfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Long infoId;

    private LocalDateTime createTime;

    private Integer headInfoSource;

    private Long inviteId;

    private Integer isDelete;
}
