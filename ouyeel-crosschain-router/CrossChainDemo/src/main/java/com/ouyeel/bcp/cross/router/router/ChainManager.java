package com.ouyeel.bcp.cross.router.router;

import com.ouyeel.bcp.cross.router.protocol.Path;
import com.ouyeel.bcp.cross.router.utils.FileUtil;
import com.ouyeel.bcp.cross.router.utils.TransactionUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 链配置信息管理
 */
@Getter
@Slf4j
public class ChainManager {
    /**
     * -- GETTER --
     * 获取链管理的字典
     *
     * @return 链管理的字典
     */
    private Map<String, Chain> chainManagerMap;

    private static final String CHAIN_CONFIG_PATH = "chains/*.yml";

    public ChainManager() {
        chainManagerMap = new HashMap<>();
        loadChainManagerMap(CHAIN_CONFIG_PATH);
    }

    /**
     * 加载读取所有链的配置文件
     *
     * @param chainPath 链配置路径
     */
    public void loadChainManagerMap(String chainPath) {
        log.info("正在从 " + chainPath + " 路径加载所有链的配置文件...");
        try {
            log.info("正在从 " + chainPath + " 路径加载所有链的配置文件...");
            Map<String, org.springframework.core.io.Resource> ymlResources = FileUtil.findYmlFiles(chainPath);

            if (ymlResources.isEmpty()) {
                log.warn("未找到任何链的配置文件。");
            } else {
                for (Map.Entry<String, Resource> entry : ymlResources.entrySet()) {
                    String chainName = entry.getKey();
                    Resource resource = entry.getValue();
                    Chain chain = Chain.loadFromYml(resource);
                    log.info("正在加载 chainName: {} 配置文件: {}...", chainName, resource.getFilename());
                    if (chain != null) {
                        chainManagerMap.put(chain.getName(), chain);
                    }
                }
            }
            log.info("链的配置文件加载完成! 共加载 {} 条链配置。", chainManagerMap.size());
        } catch (IOException ioException) {
            log.error("链的配置文件加载失败! 请检查路径: {}", chainPath, ioException);
        }
    }

    /**
     * 获取指定链的配置
     *
     * @param chainName 链名
     * @return 链的配置
     */
    public Chain getChain(String chainName) {
        return chainManagerMap.get(chainName);
    }

    /**
     * 获取资源路径中链的配置
     *
     * @param path 资源路径
     * @return 链的配置
     */
    public Chain getChain(Path path) {
        if (path != null) {
            String chainName = TransactionUtil.getChain(path.getResource());
            return getChain(chainName);
        }
        return null;
    }

    /**
     * 查看是否存在指定链的配置
     *
     * @param chainName 链名
     * @return 是否存在
     */
    public boolean hasChain(String chainName) {
        return chainManagerMap.containsKey(chainName);
    }

    /**
     * 添加一条链的配置
     *
     * @param chainName 链名
     * @param chain     链配置
     */
    public void addChain(String chainName, Chain chain) {
        chainManagerMap.put(chainName, chain);
    }

    /**
     * 移除一条链的配置
     *
     * @param chainName 链名
     * @return 移除的链配置
     */
    public Chain removeChain(String chainName) {
        return chainManagerMap.remove(chainName);
    }

}
