package com.ouyeel.bcp.cross.router.router;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * 读取链配置信息
 */
@Data
@Slf4j
public class Chain {
    String name;
    String type;
    String url;
    Map<String, Object> properties;

    // 从 YAML 文件加载配置并解析到 Chain 对象中
    public static Chain loadFromYml(Resource resource) {
        Yaml yaml = new Yaml();
        try (InputStream inputStream = resource.getInputStream()) {
            // 使用 Yaml 加载 YAML 内容为 Map
            Map<String, Object> data = yaml.load(inputStream);

            // 创建 Chain 实例并填充数据
            Chain chain = new Chain();
            chain.setName((String) data.get("name"));
            chain.setType((String) data.get("type"));
            chain.setUrl((String) data.get("url"));
            chain.setProperties((Map<String, Object>) data.get("properties"));

            // 确保每个参数不为空（可根据需要添加更多校验）
            if (chain.getName() == null || chain.getType() == null || chain.getUrl() == null) {
                throw new IllegalArgumentException("YAML 配置缺少必要的字段");
            }

            // 记录加载成功的日志
            log.info("加载链 {} 成功!\n配置参数: {}", chain.getName(), chain);
            return chain;
        } catch (IOException e) {
            // 记录加载失败的日志
            log.error("加载链失败，请检查路径: {}", resource.getFilename());
        }
        return null;
    }


}
