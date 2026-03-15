package com.ouyeel.bcp.cross.router.router;

import com.ouyeel.bcp.cross.router.adapter.base.PluginBuilder;
import com.ouyeel.bcp.cross.router.adapter.auditserver.plugin.AuditServerPluginBuilder;
import com.ouyeel.bcp.cross.router.adapter.sqlcita.plugin.SQLCITAPluginBuilder;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 插件管理器
 */
@Getter
@Data
@Slf4j
public class PluginManager {
    /**
     * -- GETTER --
     *  获取插件管理的字典
     *
     * @return 插件管理的字典
     */
    private Map<String, PluginBuilder> pluginBuilderMap;

    public PluginManager(){
        log.info("正在加载链的插件...");
        pluginBuilderMap = new HashMap<>();
        loadPluginBuilderMap();
        log.info("链的插件加载完成！");
    }
    /**
     * 加载读取所有种类的链的插件
     */
    public void loadPluginBuilderMap(){
        PluginBuilder citaPluginBuilder = new SQLCITAPluginBuilder();
        log.info("正在加载 SQLCITA 的插件...");
        PluginBuilder chainMakerPluginBuilder = new AuditServerPluginBuilder();
        log.info("正在加载 AuditServer 的插件...");
        pluginBuilderMap.put("SQLCITA", citaPluginBuilder);
        pluginBuilderMap.put("CHAINMAKER", chainMakerPluginBuilder);
    }

    /**
     * 获取链类型对应的插件
     * @param chainType 链类型
     * @return 指定链类型的插件
     */
    public PluginBuilder getPluginBuilder(String chainType){
        return pluginBuilderMap.get(chainType);
    }

    /**
     * 查看是否存在指定链类型的插件
     * @param chainType 链类型
     * @return 是否存在
     */
    public boolean hasBuilder(String chainType){
        return pluginBuilderMap.containsKey(chainType);
    }

    /**
     * 添加指定链类型的插件
     * @param chainType 链类型
     * @param builder 链插件
     */
    public void addPluginBuilder(String chainType, PluginBuilder builder){
        pluginBuilderMap.put(chainType, builder);
    }

    /**
     * 移除指定链类型的插件
     * @param chainType 链类型
     * @return 指定链类型的插件
     */
    public PluginBuilder removePluginBuilder(String chainType){
        return pluginBuilderMap.remove(chainType);
    }

}
