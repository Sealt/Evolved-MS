package com.benin.evolved.model.dto;

import com.benin.evolved.model.vo.flow.InfoVO;
import com.benin.evolved.model.vo.flow.ResVO;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/6 18:07
 */
@Data
public class PostItem {
    private Long targetId;
    private Integer typed;
    private InfoVO info;
    private ResVO res;
    private LocalDateTime publishTime;
}
