package com.ouyeel.bcp.cross.evidence.application.config;

import com.ouyeel.bcp.cross.evidence.sdk.AccountSDK;
import com.ouyeel.bcp.cross.evidence.sdk.RouterSDK;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

@Configuration
@Slf4j
public class CrossChainApplicationConfig {
    private final String baseUrl;
    private final String serverPort;

    // 通过 @Value 注入配置
    public CrossChainApplicationConfig(@Value("${router.network.url:http://localhost:8099}") String baseUrl, @Value("${server.port:8080}") String serverPort) {
        this.baseUrl = baseUrl;
        this.serverPort = serverPort;
    }

    /**
     * 获取本机主机名
     */
    private String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown-host";
        }
    }

    /**
     * 获取本机非回环 IPv4 地址（Java 8 安全兼容）
     */
    private String getLocalIpAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) {
                return "127.0.0.1"; // 防止 null
            }
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof java.net.Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            log.error("获取本机 IP 地址失败：{}", e.getMessage());
        }
        return "127.0.0.1"; // fallback
    }

    /**
     * 创建 applicationName: IP + port
     */
    @Bean
    public String applicationID() {
        String hostname = getHostname();
        String ip = getLocalIpAddress();
        log.info("applicationID: {}", hostname + ip + serverPort + "_");
        return hostname + "|" + ip + "|" + serverPort + "_";
    }

    @Bean
    public RouterSDK routerSDK() {
        return new RouterSDK(baseUrl);
    }

    @Bean
    public AccountSDK accountSDK() {
        return new AccountSDK(baseUrl);
    }

}