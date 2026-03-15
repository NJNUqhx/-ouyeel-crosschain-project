package com.ouyeel.bcp.cross.router.adapter.base;

import java.util.Map;

public abstract class PluginBuilder {
    public abstract Connection newConnection(Map<String, Object> properties);
    public abstract Driver newDriver(Map<String, Object> properties);
}
