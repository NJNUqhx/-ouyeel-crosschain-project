package com.ouyeel.bcp.cross.evidence.application.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;

@Service
public class SerializationUtil {
    private final ObjectMapper objectMapper;

    public SerializationUtil(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // 序列化为JSON字符串（用于存储到数据库）
    public String serializeToString(Object obj) {
        return JSON.toJSONString(obj, JSONWriter.Feature.WriteMapNullValue);
    }

    // 从JSON字符串反序列化
    public <T> T deserializeFromJson(String jsonStr, Class<T> clazz) {
        return JSON.parseObject(jsonStr, clazz);
    }
    public  byte[] serialize(Object obj) {
        try {
            return objectMapper.writeValueAsBytes(obj);
        } catch (IOException e) {
            throw new RuntimeException("Serialization failed", e);
        }
    }

    public  <T> T deserialize(byte[] data, Class<T> clazz) {
        try {
            return objectMapper.readValue(data, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Deserialization failed", e);
        }
    }
}