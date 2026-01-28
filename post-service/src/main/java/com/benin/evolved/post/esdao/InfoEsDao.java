//package com.benin.evolved.post.esdao;
//
//import com.benin.evolved.post.model.dto.es.InfoEsDTO;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
//
///**
// * @Author Benin
// * @Description
// * @Since 2024/5/2 17:10
// */
//public interface InfoEsDao extends ElasticsearchRepository<InfoEsDTO, Long> {
//    Page<InfoEsDTO> findByContentAndTypedIs(String content, int typed,Pageable pageable);
//}