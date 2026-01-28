package com.benin.evolved.post.model.dto.es;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/2 17:11
 */

import com.benin.evolved.post.model.entity.EvolveResource;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.io.Serializable;

@Document(indexName = "evolve_resource")
@Data
public class ResEsDTO implements Serializable {

    /**
     * id
     */
    @Id
    private Long id;

    /**
     * 内容
     */
    private String content;

    private static final long serialVersionUID = 1L;

    public static ResEsDTO objToDto(EvolveResource res) {
        if (res == null) {
            return null;
        }
        ResEsDTO resEsDTO = new ResEsDTO();
        BeanUtils.copyProperties(res, resEsDTO);
        return resEsDTO;
    }

    public static EvolveResource dtoToObj(ResEsDTO resEsDTO) {
        if (resEsDTO == null) {
            return null;
        }
        EvolveResource res = new EvolveResource();
        BeanUtils.copyProperties(resEsDTO, res);
        return res;
    }
}
