package com.benin.evolved.post.model.dto.es;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/2 17:11
 */


import com.benin.evolved.post.model.entity.Info;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.io.Serializable;
@Document(indexName = "evolve_info")
@Data
public class InfoEsDTO implements Serializable {

    @Id
    private Long id;
    private String content;
    private Integer typed;

    private static final long serialVersionUID = 1L;

    /**
     * 对象转包装类
     *
     * @param info
     * @return
     */
    public static InfoEsDTO objToDto(Info info) {
        if (info == null) {
            return null;
        }
        InfoEsDTO postEsDTO = new InfoEsDTO();
        BeanUtils.copyProperties(info, postEsDTO);
        return postEsDTO;
    }

    /**
     * 包装类转对象
     *
     * @param infoEsDTO
     * @return
     */
    public static Info dtoToObj(InfoEsDTO infoEsDTO) {
        if (infoEsDTO == null) {
            return null;
        }
        Info post = new Info();
        BeanUtils.copyProperties(infoEsDTO, post);
        return post;
    }
}
