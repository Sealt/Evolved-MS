package com.benin.evolved.message.model.vo.notify;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.benin.evolved.message.model.dto.notify.NotifyItem;
import com.benin.evolved.message.model.entity.NotifyComment;
import lombok.Data;

import java.util.List;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/26 18:47
 */
@Data
public class NotifyAllVO {
    private int likes;
    private int gains;
    private int follow;
    private int chat;
    private List<NotifyItem> items;
    private Page<NotifyComment> comments;
}
