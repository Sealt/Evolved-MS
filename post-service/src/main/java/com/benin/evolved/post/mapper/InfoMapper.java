package com.benin.evolved.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.benin.evolved.post.model.dto.ActionData;
import com.benin.evolved.post.model.dto.HotItem;
import com.benin.evolved.post.model.entity.Info;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface InfoMapper extends BaseMapper<Info> {
//    @Select("select a.userId,a.targetId,(a.likeC*2+IFNULL(b.CommentC,0)*4) as value from\n" +
//            "(select liked.userId,liked.targetId,count(*) as likeC from liked where typed IN (0,1) GROUP BY liked.userId,liked.targetId) as a\n" +
//            "left join\n" +
//            "(select comment.userId,comment.targetId,count(*) as CommentC from comment where targetType IN (0,1) GROUP BY comment.userId,comment.targetId) as b\n" +
//            "ON a.userId = b.userId AND a.targetId = b.targetId")
//    @ResultMap("auto.mybatis-plus_ActionData")
//    List<ActionData> listInfoActionData(); TODO 改到action

    @Select("select id,(starCount*2000+likeCount*3000+commentCount*3000+viewCount*2000) as value from info where typed = #{typed} and publishTime >= #{dateTime} order by value desc")
    @ResultMap("auto.mybatis-plus_HotItem")
    List<HotItem> getHotItem(String dateTime,Integer typed);

    @Select("select eventId as id,sum(commentCount) as discuss,count(*) as count,(sum(commentCount)*100+count(*)*1000) as value from info where eventId is not null and publishTime >= #{dateTime} group by eventId")
    @ResultMap("auto.mybatis-plus_HotItem")
    List<HotItem> getEventHot(String dateTime);
}
