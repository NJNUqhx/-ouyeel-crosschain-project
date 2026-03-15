package com.ouyeel.bcp.cross.router.protocol;

import java.util.Arrays;
import java.util.Map;

public class Resource {
    private String path;
    private String type;
    private String[] methods;
    private Map<String, Object> properties;

    public Resource() {
    }

    public String getPath() {
        return this.path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getType() {
        return this.type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String[] getMethods() {
        return this.methods;
    }

    public void setMethods(String[] methods) {
        this.methods = methods;
    }

    public Map<String, Object> getProperties() {
        return this.properties;
    }

    public void setProperties(Map<String, Object> properties) {
        this.properties = properties;
    }

    public String toString() {
        return "Resource{path='" + this.path + '\'' + ", type='" + this.type + '\'' + ", methods=" + Arrays.toString(this.methods) + ", properties=" + this.properties + '}';
    }
}
