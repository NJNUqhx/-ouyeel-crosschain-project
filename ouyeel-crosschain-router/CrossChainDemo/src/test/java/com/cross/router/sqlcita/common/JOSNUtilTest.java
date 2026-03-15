package com.cross.router.sqlcita.common;

import org.junit.jupiter.api.Test;

public class JOSNUtilTest {
    @Test
    public void testJSON() {
        String json = "{\"name\":\"zhangsan\",\"age\":18}";
        String wrapped_json = "{\"BUSINESS_DATA\":" + json + "}";
        System.out.println(wrapped_json);

    }
}
