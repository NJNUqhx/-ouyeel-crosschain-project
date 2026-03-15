package com.ouyeel.bcp.cross.router.utils;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class ResourceFileUtil {

    public Map<String, Resource> findYmlFiles(String locationPattern) throws IOException {
        Map<String, Resource> ymlResources = new HashMap<>();
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources(locationPattern);

        for (Resource resource : resources) {
            if (resource.exists() && resource.isReadable()) {
                String filename = resource.getFilename();
                if (filename != null && filename.toLowerCase().endsWith(".yml")) {
                    ymlResources.put(filename, resource);
                }
            }
        }
        return ymlResources;
    }
}