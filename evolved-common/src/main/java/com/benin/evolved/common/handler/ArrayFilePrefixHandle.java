package com.benin.evolved.common.handler;

import com.benin.evolved.common.constant.FileConstant;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/11 23:09
 */
@MappedJdbcTypes(JdbcType.VARCHAR)
@MappedTypes(ArrayList.class)
public class ArrayFilePrefixHandle extends BaseTypeHandler {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Object parameter, JdbcType jdbcType) throws SQLException {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String jsonStr = objectMapper.writeValueAsString(parameter);
            ps.setString(i, jsonStr);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public Object getNullableResult(ResultSet rs, String columnName) throws SQLException {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            var imgList = objectMapper.readValue(rs.getString(columnName), ArrayList.class);
            var fileList = new ArrayList<String>();
            for (Object item : imgList) {
                fileList.add(FileConstant.getFileHost() + item);
            }
            return fileList;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Object getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            var imgList = objectMapper.readValue(rs.getString(columnIndex), ArrayList.class);
            var fileList = new ArrayList<String>();
            for (Object item : imgList) {
                fileList.add(FileConstant.getFileHost() + item);
            }
            return fileList;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Object getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            var imgList = objectMapper.readValue(cs.getString(columnIndex), ArrayList.class);
            var fileList = new ArrayList<String>();
            for (Object item : imgList) {
                fileList.add(FileConstant.getFileHost() + item);
            }
            return fileList;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
