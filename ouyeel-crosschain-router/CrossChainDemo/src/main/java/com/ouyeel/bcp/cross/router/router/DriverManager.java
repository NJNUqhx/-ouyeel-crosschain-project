package com.ouyeel.bcp.cross.router.router;



import com.ouyeel.bcp.cross.router.adapter.base.Driver;

import java.util.HashMap;
import java.util.Map;

/**
 * 不同插件类型的 Driver 管理器
 */
public class DriverManager {
    private Map<String, Driver> driverManagerMap;

    public DriverManager(){
        driverManagerMap = new HashMap<>();
    }

    /**
     * 查看是否存在指定链的 Driver
     * @param chainName 链名
     * @return 返回指定链的 Driver
     */
    public boolean hasDriver(String chainName){
        return driverManagerMap.containsKey(chainName);
    }

    /**
     * 获取指定链的 Driver
     * @param chainName 链名
     * @return 指定链的 Driver
     */
    public Driver getDriver(String chainName){
        return driverManagerMap.get(chainName);
    }

    /**
     * 添加指定链的 Driver
     * @param chainName 链名
     * @param driver 链的 Driver
     */
    public void addDriver(String chainName, Driver driver){
        driverManagerMap.put(chainName, driver);
    }

    /**
     * 删除指定链的 Driver
     * @param chainName 链名
     * @return 删除链的 Driver
     */
    public Driver removeDriver(String chainName){
        return driverManagerMap.remove(chainName);
    }
}
