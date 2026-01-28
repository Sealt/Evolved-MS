package com.benin.evolved.model.dto.notify;

import com.benin.evolved.constant.FileConstant;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author Benin
 * @Description
 * @Since 2024/3/26 18:48
 */
@Data
public class NotifyItem {
    public NotifyItem() {

    }

    public NotifyItem(String type){
        if (type.equals("systemNotify")){
            this.icon = "more";
            this.iconClass= "text-vant";
            this.userName = "消息助手";
            this.content = "暂无您关注的节点和资源更新";
        }
    }
    private Long notifyCommentId;
    private String avatar;
    private String icon;
    private String iconClass;
    private String userName;
    private String content;
    private int count;
    private LocalDateTime notifyTime;
    private Long commentId;
}
