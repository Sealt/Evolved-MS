package com.benin.evolved.model.dto.es;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/2 17:11
 */

import com.benin.evolved.model.entity.Node;
import com.benin.evolved.model.entity.Resource;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.io.Serializable;

@Document(indexName = "evolve_node")
@Data
public class NodeEsDTO implements Serializable {

    @Id
    private Long id;
    private String content;
    private String title;

    private static final long serialVersionUID = 1L;

    public static NodeEsDTO objToDto(Node node) {
        if (node == null) {
            return null;
        }
        NodeEsDTO nodeEsDTO = new NodeEsDTO();
        BeanUtils.copyProperties(node, nodeEsDTO);
        return nodeEsDTO;
    }

    public static Node dtoToObj(NodeEsDTO nodeEsDTO) {
        if (nodeEsDTO == null) {
            return null;
        }
        Node node = new Node();
        BeanUtils.copyProperties(nodeEsDTO, node);
        return node;
    }
}
