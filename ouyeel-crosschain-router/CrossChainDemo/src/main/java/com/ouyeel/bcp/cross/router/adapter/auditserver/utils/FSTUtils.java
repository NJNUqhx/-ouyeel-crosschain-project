package com.ouyeel.bcp.cross.router.adapter.auditserver.utils;

import org.nustaq.serialization.FSTConfiguration;

public class FSTUtils {
    private static final FSTConfiguration conf = FSTConfiguration.createDefaultConfiguration();

    public static byte[] serialize(Object obj) {
        return conf.asByteArray(obj);
    }

    public static Object deserialize(byte[] bytes) {
        return conf.asObject(bytes);
    }
}