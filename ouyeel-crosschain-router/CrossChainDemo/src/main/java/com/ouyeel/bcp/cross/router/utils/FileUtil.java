package com.ouyeel.bcp.cross.router.utils;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class FileUtil {
    /**
     * 加载所有链的配置文件
     * @param directoryPath 链的配置文件路径
     * @return 返回 Map<链名, 链配置文件路径>，便于后续处理
     * @throws IOException
     */
//    public static Map<String, String> findYmlFiles(String directoryPath) throws IOException {
//        Map<String, String> ymlFilesMap = new HashMap<>();
//        URL resource = FileUtil.class.getClassLoader().getResource(directoryPath);
//        if (resource == null) {
//            throw new IOException("Resource directory 'chains' not found.");
//        }
//        try {
//            directoryPath = String.valueOf(Paths.get(resource.toURI()));
//        } catch (URISyntaxException e) {
//            throw new RuntimeException(e);
//        }
//        // 使用 Files.walk 来遍历指定目录
//        Files.walkFileTree(Paths.get(directoryPath), new SimpleFileVisitor<Path>() {
//            @Override
//            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
//                // 如果是 .yml 文件，则将其文件名与文件路径添加到 Map 中
//                if (file.toString().endsWith(".yml")) {
//                    // 使用 getFileName 方法获取文件名，并去掉 .yml 扩展名
//                    String fileName = file.getFileName().toString();
//                    if (fileName.endsWith(".yml")) {
//                        fileName = fileName.substring(0, fileName.length() - 4);  // 去掉 .yml 扩展名
//                    }
//                    ymlFilesMap.put(fileName, file.toString());
//                }
//                return FileVisitResult.CONTINUE;
//            }
//        });
//
//        return ymlFilesMap;
//    }

    public static Map<String, Resource> findYmlFiles(String locationPattern) throws IOException {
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
