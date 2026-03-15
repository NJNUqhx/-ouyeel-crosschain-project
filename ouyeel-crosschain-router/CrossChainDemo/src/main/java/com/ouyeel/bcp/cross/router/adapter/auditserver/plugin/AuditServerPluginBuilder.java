package com.ouyeel.bcp.cross.router.adapter.auditserver.plugin;

import com.ouyeel.bcp.cross.router.adapter.base.Connection;
import com.ouyeel.bcp.cross.router.adapter.base.Driver;
import com.ouyeel.bcp.cross.router.adapter.base.PluginBuilder;

import java.util.Map;

public class AuditServerPluginBuilder extends PluginBuilder {
    @Override
    public Connection newConnection(Map<String, Object> properties) {
        return new AuditServerConnection(properties);
    }

    @Override
    public Driver newDriver(Map<String, Object> properties) {
        return new AuditServerDriver(properties);
    }

}
