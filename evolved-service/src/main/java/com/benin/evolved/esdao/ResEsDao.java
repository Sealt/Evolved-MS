package com.benin.evolved.esdao;

import com.benin.evolved.model.dto.es.InfoEsDTO;
import com.benin.evolved.model.dto.es.ResEsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/2 17:10
 */
public interface ResEsDao extends ElasticsearchRepository<ResEsDTO, Long> {
    Page<ResEsDTO> findByContent(String keyword, Pageable pageable);
}