package com.benin.evolved.message.netty.entity;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 21:24
 */
public enum MessageEnums {
    ;
    public enum MsgTp {
        ClientMsgTp(1, "客户端消息"),
        ChatMsgTp(2, "私信消息"),
        NotifyMsgTp(3, "通知消息");

        public final Integer id;
        public final String content;

        MsgTp(Integer id, String content) {
            this.id = id;
            this.content = content;
        }

        public Integer getId() {
            return id;
        }
    }

    public enum ClientMsgTp {
        FORCED_OFFLINE(0, "强制下线");

        public final Integer code;
        public final String content;

        ClientMsgTp(Integer code, String content) {
            this.code = code;
            this.content = content;
        }

        public Integer getCode() {
            return code;
        }
    }

    public enum ChatMsgTp {
        PUSH_MESSAGE_TO_USER(1, "消息转达");

        public final Integer code;
        public final String content;

        ChatMsgTp(Integer code, String content) {
            this.code = code;
            this.content = content;
        }

        public Integer getCode() {
            return code;
        }
    }

    public enum NotifyMsgTp {
        NEW_LIKE(1, "新点赞"),
        NEW_COMMENT(2,"新评论"),
        NEW_FANS(3,"新关注"),
        NEW_NOTIFY(0,"全体通知");

        public final Integer code;
        public final String content;

        NotifyMsgTp(Integer code, String content) {
            this.code = code;
            this.content = content;
        }

        public Integer getCode() {
            return code;
        }
    }
}
