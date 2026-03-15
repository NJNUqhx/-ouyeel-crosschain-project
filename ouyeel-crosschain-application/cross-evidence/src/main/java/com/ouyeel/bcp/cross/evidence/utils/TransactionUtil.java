package com.ouyeel.bcp.cross.evidence.utils;

import com.ouyeel.bcp.cross.evidence.protocol.Transaction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TransactionUtil {
    // path 格式为 "zone.chain.resource"

    public static List<String> getPathList(Transaction transaction) {
        String path = transaction.getPath();
        String[] paths = path.split("\\|");
        return new ArrayList<>(Arrays.asList(paths));
    }

    public static List<String> getMethodList(Transaction transaction) {
        String method = transaction.getMethod();
        String[] methods = method.split("\\|");
        return new ArrayList<>(Arrays.asList(methods));
    }
}
