package com.benin.evolved.esdao;

import com.benin.evolved.model.dto.es.NodeEsDTO;
import com.benin.evolved.model.dto.es.ResEsDTO;
import com.benin.evolved.model.entity.Node;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/2 17:10
 */
public interface NodeEsDao extends ElasticsearchRepository<NodeEsDTO, Long> {
    Page<NodeEsDTO> findByContentOrTitle(String content,String title, Pageable pageable);
}