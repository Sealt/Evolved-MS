package com.benin.evolved.utils;

import cn.hutool.extra.spring.SpringUtil;
import co.elastic.clients.elasticsearch.nodes.Http;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.InetAddress;
import java.util.concurrent.TimeUnit;

/**
 * @Author Benin
 * @Description
 * @Since 2024/2/23 17:58
 */
public class NetUtils {

    public static String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
            if (ip.equals("127.0.0.1")) {
                // 根据网卡取本机配置的 IP
                InetAddress inet = null;
                try {
                    inet = InetAddress.getLocalHost();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (inet != null) {
                    ip = inet.getHostAddress();
                }
            }
        }
        // 多个代理的情况，第一个IP为客户端真实IP,多个IP按照','分割
        if (ip != null && ip.length() > 15) {
            if (ip.indexOf(",") > 0) {
                ip = ip.substring(0, ip.indexOf(","));
            }
        }
        if (ip == null) {
            return "127.0.0.1";
        }
        return ip;
    }

    public static String searchIP(String ip) {
        String region = null;
        try {
            region = SpringUtil.getBean(IpSearcher.class).search(ip);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return region;
    }

    public static String getIPText(String ipRegion) {
        if (ipRegion == null || ipRegion.isEmpty()) {
            return "未知";
        }
        var ipregionArray = ipRegion.split("\\|");
        if (!ipregionArray[3].equals("0")){
            return ipregionArray[3];
        }
        if (!ipregionArray[2].equals("0")){
            return ipregionArray[2];
        }
        if (!ipregionArray[0].equals("0")){
            return ipregionArray[0];
        }
        return "未知"; // 0 国家 1 ？ 2 一级 3 二级 4 运营商

    }
}