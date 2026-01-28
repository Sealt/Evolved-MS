package com.benin.evolved.mapper;

import com.benin.evolved.model.dto.HotItem;
import com.benin.evolved.model.entity.File;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface FileMapper extends BaseMapper<File> {
    @Select("select id,(gainCount*2000) as value from file where file.uploadTime >= #{dateTime} order by value desc")
    @ResultMap("auto.mybatis-plus_HotItem")
    List<HotItem> getHotItem(String dateTime);
}
