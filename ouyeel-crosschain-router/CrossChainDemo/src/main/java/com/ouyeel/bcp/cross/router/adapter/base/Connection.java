package com.ouyeel.bcp.cross.router.adapter.base;

import java.util.Map;

public interface Connection {
    /**
     * 根据链的配置参数构造Connection
     *
     * @param properties 链的配置参数
     * @return
     */
    boolean init(Map<String, Object> properties);

    void start() throws RuntimeException;

    void stop() throws RuntimeException;

    void asyncSend(String var1, int var2, byte[] var3, Callback var4);

    void subscribe(int var1, byte[] var2, Callback var3);

    public interface Callback {
        void onResponse(int var1, String var2, byte[] var3);
    }
}
