package com.ouyeel.bcp.cross.router.adapter.sqlcita.plugin;

import com.ouyeel.bcp.cross.router.adapter.base.Connection;
import com.ouyeel.bcp.cross.router.adapter.base.Driver;
import com.ouyeel.bcp.cross.router.adapter.base.PluginBuilder;

import java.util.Map;

public class SQLCITAPluginBuilder extends PluginBuilder {
    @Override
    public Connection newConnection(Map<String, Object> properties) {
        return new SQLCITAConnection(properties);
    }

    @Override
    public Driver newDriver(Map<String, Object> properties) {
        return new SQLCITADriver(properties);
    }
}
