package com.ouyeel.bcp.cross.router.utils;

import com.ouyeel.bcp.cross.router.common.exception.CrossChainRouterException;
import com.ouyeel.bcp.cross.router.protocol.Transaction;

import java.util.ArrayList;
import java.util.List;

import static com.ouyeel.bcp.cross.router.common.constants.Code.ADAPTER_TRANSACTION_ARGS_ERROR;

public class TransactionUtil {
    // path 格式为 "zone.chain.resource"
    public static String getZone(String path) {
        if (path == null)
            throw new CrossChainRouterException(ADAPTER_TRANSACTION_ARGS_ERROR);
        // 完善代码，应当在合适时机抛出异常
        String[] paths = path.split("\\.");
        if (paths.length < 3) {
            // 抛出CrossChainRouterException异常
            throw new CrossChainRouterException(ADAPTER_TRANSACTION_ARGS_ERROR);
        }
        return paths[0];
    }

    public static String getChain(String path) {
        if (path == null)
            throw new CrossChainRouterException(ADAPTER_TRANSACTION_ARGS_ERROR);
        // 完善代码，应当在合适时机抛出异常
        String[] paths = path.split("\\.");
        if (paths.length < 3) {
            // 抛出CrossChainRouterException异常
            throw new CrossChainRouterException(ADAPTER_TRANSACTION_ARGS_ERROR);
        }
        return paths[1];
    }


    public static List<String> getChainList(Transaction transaction) {
        String path = transaction.getPath();
        String[] paths = path.split("\\|");
        List<String> chainList = new ArrayList<>();
        for (String p : paths) {
            String chain = getChain(p);
            chainList.add(chain);
        }
        return chainList;

    }

    private static final String PATH_REGEX =
            "^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+(\\|[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+)*$";

}
