package com.ouyeel.bcp.cross.router.adapter.auditserver.utils;

public class StringUtils {

    public static String[] parseString(String input) {
        // 使用 . 分割字符串
        String[] parts = input.split("\\.");

        // 检查输入是否符合预期格式
        if (parts.length != 3) {
            throw new IllegalArgumentException("Input string must be in the format 'zone.chainId.contractName'");
        }

        // 返回解析后的结果
        return new String[]{parts[0], parts[1], parts[2]};
    }
}
