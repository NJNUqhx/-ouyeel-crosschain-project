package com.ouyeel.bcp.cross.evidence.utils;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashMap;
import java.util.Map;

public class FileUtil {
    /**
     * 加载所有链的配置文件
     * @param directoryPath 链的配置文件路径
     * @return 返回 Map<链名, 链配置文件路径>，便于后续处理
     * @throws IOException
     */
    public static Map<String, String> findYmlFiles(String directoryPath) throws IOException {
        Map<String, String> ymlFilesMap = new HashMap<>();
        URL resource = FileUtil.class.getClassLoader().getResource(directoryPath);
        if (resource == null) {
            throw new IOException("Resource directory 'chains' not found.");
        }
        try {
            directoryPath = String.valueOf(Paths.get(resource.toURI()));
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        // 使用 Files.walk 来遍历指定目录
        Files.walkFileTree(Paths.get(directoryPath), new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                // 如果是 .yml 文件，则将其文件名与文件路径添加到 Map 中
                if (file.toString().endsWith(".yml")) {
                    // 使用 getFileName 方法获取文件名，并去掉 .yml 扩展名
                    String fileName = file.getFileName().toString();
                    if (fileName.endsWith(".yml")) {
                        fileName = fileName.substring(0, fileName.length() - 4);  // 去掉 .yml 扩展名
                    }
                    ymlFilesMap.put(fileName, file.toString());
                }
                return FileVisitResult.CONTINUE;
            }
        });

        return ymlFilesMap;
    }

//    public static void main(String[] args) {
//        try {
//            // 指定查找的目录路径
//            String directoryPath = "src/main/resources/chains";
//            Map<String, String> ymlFilesMap = findYmlFiles(directoryPath);
//
//            // 输出所有找到的 .yml 文件
//            if (ymlFilesMap.isEmpty()) {
//                System.out.println("No .yml files found.");
//            } else {
//                ymlFilesMap.forEach((fileName, filePath) -> {
//                    System.out.println("File Name: " + fileName + ", File Path: " + filePath);
//                });
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
}
