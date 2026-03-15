package com.org.crosschaindemo.sqlcita.cita;

import com.citahub.cita.protocol.CITAj;
import com.citahub.cita.protocol.http.HttpService;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class CITATest {
    // // // @Test
    public void testCITAConnect() throws IOException {
        String url =  "http://172.23.165.215:1337";
        HttpService httpService = new HttpService(url, false);
        CITAj service = CITAj.build(httpService);
        System.out.println(service.appBlockNumber().send().getBlockNumber());

    }
}
