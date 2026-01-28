-- 创建库
create database if not exists evolve;

-- 切换库
use evolve;

-- 用户表 逻辑删除
CREATE TABLE IF NOT EXISTS user
(
    id               BIGINT,
    userName         VARCHAR(256)                        NOT NULL,
    userPassword     VARCHAR(512),
    bio              TEXT,
    gender           TINYINT                             NOT NULL,
    userRole         JSON                                NOT NULL,
    userStatus       TINYINT                             NOT NULL,
    coin             INT       DEFAULT 0                 NOT NULL,
    score            INT       DEFAULT 0                 NOT NULL,
    mobile           VARCHAR(256),
    email            VARCHAR(256),
    avatar           VARCHAR(1024)                       NOT NULL,
    bgImg            VARCHAR(1024)                       NOT NULL,
    university       INT,
    wxUnionId        VARCHAR(256),
    wxOpenId         JSON,
    thirdParty       JSON,
    userComment      VARCHAR(256),
    realAuth         JSON,
    registerTime     TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updateTime       TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    lastLoginTime    TIMESTAMP,
    lastLoginIp      VARCHAR(256),
    lastEditNameTime TIMESTAMP,
    isDelete         TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_wxUnionId (wxUnionId)
);

-- 大学表 硬删除
CREATE TABLE IF NOT EXISTS university
(
    id         INT                                 NOT NULL AUTO_INCREMENT,
    uniName    VARCHAR(256)                        NOT NULL,
    uniAbbr    VARCHAR(256)                        NOT NULL,
    userId     BIGINT                              NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);
-- 验证码表 不需要删除
CREATE TABLE IF NOT EXISTS verify_code
(
    id          BIGINT                              NOT NULL,
    mobile      VARCHAR(256),
    email       VARCHAR(256),
    verifyCode  VARCHAR(256)                        NOT NULL,
    scene       VARCHAR(256)                        NOT NULL,
    state       TINYINT                             NOT NULL,
    createTime  TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    expiredTime TIMESTAMP                           NOT NULL,
    PRIMARY KEY (id)
);
-- 角色表 硬删
CREATE TABLE IF NOT EXISTS role
(
    id          INT                                 NOT NULL AUTO_INCREMENT,
    roleId      VARCHAR(256)                        NOT NULL,
    roleName    VARCHAR(256),
    permission  JSON                                NOT NULL,
    roleComment VARCHAR(256),
    createTime  TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY (roleId)
);
-- 权限表 硬删
CREATE TABLE IF NOT EXISTS permission
(
    id                INT                                 NOT NULL AUTO_INCREMENT,
    permissionId      VARCHAR(256)                        NOT NULL,
    permissionName    VARCHAR(256),
    permissionComment VARCHAR(256),
    createTime        TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY (permissionId)
);
-- 金币表 不需要删
CREATE TABLE IF NOT EXISTS coin
(
    id          BIGINT                              NOT NULL,
    userId      BIGINT                              NOT NULL,
    coin        INT                                 NOT NULL,
    typed       TINYINT                             NOT NULL,
    balance     INT                                 NOT NULL,
    CoinComment VARCHAR(256)                        NOT NULL,
    createTime  TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);
-- 积分表 不需要删
CREATE TABLE IF NOT EXISTS score
(
    id           BIGINT                              NOT NULL,
    userId       BIGINT                              NOT NULL,
    score        INT                                 NOT NULL,
    typed        TINYINT                             NOT NULL,
    balance      INT                                 NOT NULL,
    scoreComment VARCHAR(256)                        NOT NULL,
    createTime   TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);
-- 关注表 硬删除
CREATE TABLE IF NOT EXISTS user_follow
(
    id         BIGINT                              NOT NULL,
    friendUid  BIGINT                              NOT NULL,
    followUid  BIGINT                              NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);
-- 关注表 硬删除
CREATE TABLE IF NOT EXISTS user_event
(
    id         BIGINT                              NOT NULL,
    eventId    BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);
-- 关注表 硬删除
CREATE TABLE IF NOT EXISTS user_project
(
    id         BIGINT                              NOT NULL AUTO_INCREMENT,
    projecteId BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);
-- 收藏表 硬删除
CREATE TABLE IF NOT EXISTS star
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    targetId   BIGINT                              NOT NULL,
    typed      TINYINT                             NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);
-- 预览表 硬删除
CREATE TABLE IF NOT EXISTS view
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    targetId   BIGINT                                 NOT NULL,
    typed      TINYINT                             NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    viewSource VARCHAR(256)                        NOT NULL,
    PRIMARY KEY (id)
);
-- 点赞表 硬删除
CREATE TABLE IF NOT EXISTS liked
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    targetId   BIGINT                                 NOT NULL,
    typed      TINYINT                             NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);
-- 下载表 硬删除
CREATE TABLE IF NOT EXISTS gain
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    resourceId INT                                 NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);
-- 评论表 逻辑删除
CREATE TABLE IF NOT EXISTS comment
(
    id             BIGINT                              NOT NULL AUTO_INCREMENT,
    targetId       BIGINT                              NOT NULL,
    userId         BIGINT                              NOT NULL,
    content        TEXT                                NOT NULL,
    likeCount      INT       DEFAULT 0                 NOT NULL,
    replyCount     INT       DEFAULT 0                 NOT NULL,
    targetType     TINYINT                             NOT NULL,
    replyUserId    BIGINT,
    replyCommentId BIGINT,
    commentTime    TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    commentIp      VARCHAR(256),
    isDelete       TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);
-- 订单表 逻辑删除
CREATE TABLE IF NOT EXISTS ordered
(
    id            BIGINT                                                          NOT NULL,
    productId     BIGINT                                                          NOT NULL,
    typed         TINYINT                                                         NOT NULL,
    payType       VARCHAR(256)                                                    NOT NULL,
    totalFee      INT                                                             NOT NULL,
    userId        BIGINT                                                          NOT NULL,
    platform      VARCHAR(256),
    orderStatus   TINYINT                                                         NOT NULL,
    isRefund      TINYINT                                                         NOT NULL,
    refundAmount  INT,
    refundCount   INT,
    createTime    TIMESTAMP DEFAULT CURRENT_TIMESTAMP                             NOT NULL,
    updateTime    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
    paidTime      TIMESTAMP,
    refundTime    TIMESTAMP,
    refundDesc    VARCHAR(256),
    transactionId VARCHAR(256)                                                    NOT NULL,
    info          JSON,
    isDelete      TINYINT   DEFAULT 0                                             NOT NULL,
    PRIMARY KEY (id)
);
-- 支付订单表 逻辑删除
CREATE TABLE IF NOT EXISTS pay_order
(
    id               BIGINT                              NOT NULL,
    provider         VARCHAR(256)                        NOT NULL,
    providerPayType  VARCHAR(256),
    platform         VARCHAR(256)                        NOT NULL,
    payStatus        TINYINT                             NOT NULL,
    typed            TINYINT                             NOT NULL,
    orderId          BIGINT                              NOT NULL,
    transactionId    VARCHAR(256)                        NOT NULL,
    userId           BIGINT                              NOT NULL,
    clientIp         VARCHAR(256),
    openid           VARCHAR(256),
    payDescription   VARCHAR(256),
    errMsg           VARCHAR(256),
    totalFee         INT                                 NOT NULL,
    refundFee        INT,
    refundCount      INT,
    providerAppid    VARCHAR(256),
    userOrderSuccess TINYINT                             NOT NULL,
    custom           JSON,
    originalData     JSON,
    createTime       TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    payTime          TIMESTAMP,
    notifyTime       TIMESTAMP,
    cancelTime       TIMESTAMP,
    isDelete         TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);
-- banner 不删除
CREATE TABLE IF NOT EXISTS banner
(
    id           INT          NOT NULL AUTO_INCREMENT,
    bannerFile   VARCHAR(256) NOT NULL,
    openUrl      VARCHAR(256) NOT NULL,
    title        VARCHAR(256),
    sort         INT,
    categoryId   INT,
    bannerStatus TINYINT      NOT NULL,
    bannerDesc   VARCHAR(256),
    PRIMARY KEY (id)
);
-- 头版节点 逻辑删除 select 没删除的
CREATE TABLE IF NOT EXISTS headnode
(
    id         INT                                 NOT NULL AUTO_INCREMENT,
    nodeId     BIGINT                              NOT NULL,
    title      VARCHAR(256)                        NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    sort       INT,
    isDelete   TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);
-- 头条信息 逻辑删除
CREATE TABLE IF NOT EXISTS headinfo
(
    id           INT                                 NOT NULL AUTO_INCREMENT,
    targetId     BIGINT                              NOT NULL,
    typed        TINYINT                             NOT NULL,
    createTime   TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    inviteSource INT                                 NOT NULL,
    inviteId     BIGINT                              NOT NULL,
    isDelete     TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);
-- 热榜事件 逻辑删除
CREATE TABLE IF NOT EXISTS hot_point
(
    id        INT               NOT NULL AUTO_INCREMENT,
    targetId  BIGINT            NOT NULL,
    typed     TINYINT           NOT NULL,
    batchTime TIMESTAMP         NOT NULL,
    sort      INT,
    isDelete  TINYINT DEFAULT 0 NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS hot_post
(
    id        INT               NOT NULL AUTO_INCREMENT,
    targetId  BIGINT            NOT NULL,
    typed     TINYINT           NOT NULL,
    batchTime TIMESTAMP         NOT NULL,
    sort      INT,
    isDelete  TINYINT DEFAULT 0 NOT NULL,
    PRIMARY KEY (id)
);

-- 信息表
CREATE TABLE IF NOT EXISTS info
(
    id            BIGINT                              NOT NULL,
    userId        BIGINT                              NOT NULL,
    eventId       BIGINT,
    typed         TINYINT                             NOT NULL,
    infoSource    VARCHAR(256),
    scopeDetail   VARCHAR(256),
    content       TEXT                                NOT NULL,
    infoStatus    TINYINT                             NOT NULL,
    viewCount     INT       DEFAULT 0                 NOT NULL,
    likeCount     INT       DEFAULT 0                 NOT NULL,
    starCount     INT       DEFAULT 0                 NOT NULL,
    commentStatus TINYINT   DEFAULT 0                 NOT NULL,
    commentCount  INT       DEFAULT 0                 NOT NULL,
    hotCommentId  BIGINT,
    imageList     JSON,
    publishTime   TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    publishIp     VARCHAR(256),
    isDelete      TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);

-- 图片表
CREATE TABLE IF NOT EXISTS image
(
    id         BIGINT                              NOT NULL,
    targetId   BIGINT,
    fileUrl    VARCHAR(256)                        NOT NULL,
    uploadTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- 大类表
CREATE TABLE IF NOT EXISTS project_large
(
    id         INT                                 NOT NULL AUTO_INCREMENT,
    largeName  VARCHAR(256)                        NOT NULL,
    largeDesc  VARCHAR(256),
    icon       VARCHAR(256),
    sort       INT,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- 小类表
CREATE TABLE IF NOT EXISTS project_sub
(
    id         INT                                 NOT NULL AUTO_INCREMENT,
    subName    VARCHAR(256)                        NOT NULL,
    subDesc    VARCHAR(256),
    icon       VARCHAR(256),
    sort       INT,
    projectId  BIGINT,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- 项目表
CREATE TABLE IF NOT EXISTS project
(
    id            BIGINT                              NOT NULL,
    userId        BIGINT                              NOT NULL,
    projectName   VARCHAR(256)                        NOT NULL,
    projectDesc   VARCHAR(256),
    icon          VARCHAR(256),
    sort          INT,
    largeId       INT,
    hotIndex      INT       DEFAULT 0                 NOT NULL,
    resourceCount INT       DEFAULT 0                 NOT NULL,
    createTime    TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    isDelete      TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);

-- 资源表
CREATE TABLE IF NOT EXISTS resource
(
    id             BIGINT                              NOT NULL,
    userId         BIGINT                              NOT NULL,
    projectId      BIGINT,
    eventId        BIGINT,
    fileList       JSON,
    content        TEXT                                NOT NULL,
    resourceStatus TINYINT                             NOT NULL,
    viewCount      INT       DEFAULT 0                 NOT NULL,
    likeCount      INT       DEFAULT 0                 NOT NULL,
    gainCount      INT       DEFAULT 0                 NOT NULL,
    starCount      INT       DEFAULT 0                 NOT NULL,
    commentStatus  TINYINT                             NOT NULL,
    commentCount   INT       DEFAULT 0                 NOT NULL,
    imageList      JSON,
    publishTime    TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    publishIp      VARCHAR(256),
    isDelete       TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);

-- 文件表
CREATE TABLE IF NOT EXISTS file
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    resId      BIGINT                              NOT NULL,
    fileName   VARCHAR(256)                        NOT NULL,
    url        VARCHAR(256),
    gold       INT       DEFAULT 0                 NOT NULL,
    size       INT                                 NOT NULL,
    type       VARCHAR(256)                        NOT NULL,
    point      INT       DEFAULT 0                 NOT NULL,
    source     VARCHAR(256)                        NOT NULL,
    uploadType VARCHAR(24)                         NOT NULL,
    subId      BIGINT,
    gainCount  INT       DEFAULT 0                 NOT NULL,
    uploadTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- 分类表
CREATE TABLE IF NOT EXISTS event_large
(
    id         INT                                 NOT NULL AUTO_INCREMENT,
    largeName  VARCHAR(256)                        NOT NULL,
    largeDesc  VARCHAR(256),
    icon       VARCHAR(256),
    sort       INT,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- 事件表
CREATE TABLE IF NOT EXISTS event
(
    id           BIGINT                                                          NOT NULL,
    eventName    VARCHAR(256)                                                    NOT NULL,
    eventDesc    VARCHAR(256),
    icon         VARCHAR(256),
    sort         INT,
    createTime   TIMESTAMP DEFAULT CURRENT_TIMESTAMP                             NOT NULL,
    updateTime   TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
    hotIndex     INT       DEFAULT 0                                             NOT NULL,
    discussCount INT       DEFAULT 0                                             NOT NULL,
    userId       BIGINT                                                          NOT NULL,
    largeId      INT                                                             NOT NULL,
    isDelete     TINYINT   DEFAULT 0                                             NOT NULL,
    PRIMARY KEY (id)
);

-- 节点表
CREATE TABLE IF NOT EXISTS node
(
    id            BIGINT            NOT NULL,
    eventId       BIGINT            NOT NULL,
    targetIds     JSON,
    userId        BIGINT            NOT NULL,
    title         VARCHAR(256)      NOT NULL,
    content       TEXT              NOT NULL,
    startTime     TIMESTAMP,
    endTime       TIMESTAMP,
    publishTime   TIMESTAMP         NOT NULL,
    publishIp     VARCHAR(256),
    viewCount     INT     DEFAULT 0 NOT NULL,
    likeCount     INT     DEFAULT 0 NOT NULL,
    starCount     INT     DEFAULT 0 NOT NULL,
    commentStatus TINYINT DEFAULT 0 NOT NULL,
    commentCount  INT     DEFAULT 0 NOT NULL,
    isDelete      TINYINT DEFAULT 0 NOT NULL,
    PRIMARY KEY (id)
);

-- 对话表
CREATE TABLE IF NOT EXISTS chat
(
    id          BIGINT                                                          NOT NULL,
    toUid       BIGINT                                                          NOT NULL,
    fromUid     BIGINT                                                          NOT NULL,
    unreadCount INT       DEFAULT 0                                             NOT NULL,
    lastMsgNote VARCHAR(256),
    updateTime  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
    isDelete    TINYINT   DEFAULT 0                                             NOT NULL,
    PRIMARY KEY (id)
);

-- 消息表
CREATE TABLE IF NOT EXISTS message
(
    id         BIGINT                              NOT NULL,
    chatId     BIGINT                              NOT NULl,
    fromUid    BIGINT                              NOT NULL,
    toUid      BIGINT                              NOT NULL,
    body       JSON                                NOT NULL,
    isRead     TINYINT                             NOT NULL,
    typed      VARCHAR(256)                        NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    isDelete   TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);

-- 被回复通知表
CREATE TABLE IF NOT EXISTS notify_comment
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    fromId     BIGINT                              NOT NULL,
    targetId   BIGINT                              NOT NULL,
    typed      TINYINT   DEFAULT 0                 NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    isRead     TINYINT                             NOT NULL,
    PRIMARY KEY (id)
);

-- 被关注通知表
CREATE TABLE IF NOT EXISTS notify_follow
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    fromId     BIGINT                              NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    isRead     TINYINT                             NOT NULL,
    PRIMARY KEY (id)
);

-- 被赞通知表
CREATE TABLE IF NOT EXISTS notify_like
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    targetId   BIGINT                              NOT NULL,
    typed      TINYINT                             NOT NULL,
    fromId     BIGINT                              NOT NULL,
    isRead     TINYINT   DEFAULT 0                 NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- 被下载通知表
CREATE TABLE IF NOT EXISTS notify_gain
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    resourceId BIGINT                              NOT NULL,
    fromId     BIGINT                              NOT NULL,
    isRead     TINYINT                             NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- 事件更新通知表
CREATE TABLE IF NOT EXISTS notify_event
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    eventId    BIGINT                              NOT NULL,
    nodeId     BIGINT                              NOT NULL,
    isRead     TINYINT                             NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- 资源更新通知表
CREATE TABLE IF NOT EXISTS notify_resource
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    projectId  BIGINT                              NOT NULL,
    resourceId BIGINT                              NOT NULL,
    isRead     TINYINT                             NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- 历史搜索表
CREATE TABLE IF NOT EXISTS search_history
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    content    VARCHAR(256)                        NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    isDelete   TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);

-- 可询表
CREATE TABLE IF NOT EXISTS answerer
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    eventIds   JSON,
    authList   JSON,
    answerDesc TEXT,
    price      INT                                 NOT NULL,
    joinTime   TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    modifyTime TIMESTAMP                           NOT NULL,
    isDelete   TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);

-- 对话表
CREATE TABLE IF NOT EXISTS ask_chat
(
    id          BIGINT                                                          NOT NULL,
    userId      BIGINT                                                          NOT NULL,
    friendId    BIGINT                                                          NOT NULL,
    unreadCount INT                                                             NOT NULL,
    lastMsgNote VARCHAR(256)                                                    NOT NULL,
    updateTime  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
    viewCount   INT                                                             NOT NULL,
    isDelete    TINYINT   DEFAULT 0                                             NOT NULL,
    PRIMARY KEY (id)
);

-- 消息表
CREATE TABLE IF NOT EXISTS ask_message
(
    id         BIGINT                              NOT NULL,
    fromUid    BIGINT                              NOT NULL,
    toUid      BIGINT                              NOT NULL,
    body       JSON                                NOT NULL,
    isRead     TINYINT                             NOT NULL,
    typed      VARCHAR(256)                        NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    isDelete   TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);

-- 日程表
CREATE TABLE IF NOT EXISTS schedule
(
    id         BIGINT                              NOT NULL,
    nodeId     BIGINT                              NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    isDelete   TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);

-- 状态系统：状态类目表
CREATE TABLE IF NOT EXISTS state_class
(
    id         INT                                 NOT NULL AUTO_INCREMENT,
    title      VARCHAR(256)                        NOT NULL,
    classDesc  VARCHAR(256),
    typed      JSON                                NOT NULL,
    userId     BIGINT                              NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- 状态系统：状态表
CREATE TABLE IF NOT EXISTS state
(
    id         BIGINT                              NOT NULL,
    userId     BIGINT                              NOT NULL,
    classId    INT                                 NOT NULL,
    content    VARCHAR(256)                        NOT NULL,
    typed      VARCHAR(256)                        NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    useful     INT                                 NOT NULL,
    useless    INT                                 NOT NULL,
    isDelete   TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);

-- 状态系统：状态评价表
CREATE TABLE IF NOT EXISTS state_use
(
    id         BIGINT                              NOT NULL,
    stateId    BIGINT                              NOT NULL,
    typed      TINYINT                             NOT NULL,
    userId     BIGINT                              NOT NULL,
    createTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    isDelete   TINYINT   DEFAULT 0                 NOT NULL,
    PRIMARY KEY (id)
);

-- 实况系统：课程表
CREATE TABLE IF NOT EXISTS course_table
(
    id   INT          NOT NULL AUTO_INCREMENT,
    room VARCHAR(256) NOT NULL,
    mon  JSON,
    tue  JSON,
    wed  JSON,
    thu  JSON,
    fri  JSON,
    sat  JSON,
    sun  JSON,
    PRIMARY KEY (id)
);
