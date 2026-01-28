package com.benin.evolved.message.websocket;

import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.benin.evolved.message.netty.entity.WsDataContent;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.net.ssl.SSLException;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

/**
 * @Author Benin
 * @Description
 * @Since 2024/4/18 20:24
 */
@Component
@Slf4j
public class WebSocketServer {

    /**
     * 主线程组 负责接收请求
     */
    private EventLoopGroup mainGroup;
    /**
     * 从线程组 负责处理请求 这里的主从线程组就是典型的多路复用思想
     */
    private EventLoopGroup subGroup;
    /**
     * 启动器
     */
    private ServerBootstrap server;
    /**
     * 某个操作完成时（无论是否成功）future将得到通知。
     */
    private ChannelFuture future;

    /**
     * 单例WbSocketServer
     */
    private static class SingletonWsServer {
        static final WebSocketServer instance = SpringUtil.getBean(WebSocketServer.class);
    }

    public SslContext sslContext;// netty 配置ssl证书、WSS地址访问。备注：netty 仅仅使用pkcs8的证书，需要使用openssl转

    public static WebSocketServer getInstance() {
        return SingletonWsServer.instance;
    }

    public String active;

    public WebSocketServer(@Value("${spring.profiles.active}") String active) {
        this.active = active;
        mainGroup = new NioEventLoopGroup();
        subGroup = new NioEventLoopGroup();
        server = new ServerBootstrap();
        server.group(mainGroup, subGroup)
                .channel(NioServerSocketChannel.class)
                .childHandler(new WebSocketServerInitialize());// 自定义的初始化类，注册管道内的处理器
    }

    public void start() throws InterruptedException, FileNotFoundException, SSLException {
        if ("prod".equals(active)) {
            // ssl证书配置--放到外部
            InputStream pemInputStream = new FileInputStream("/your-url.pem"); /// 证书存放地址
            InputStream keyInputStream = new FileInputStream("/your-url.key"); /// 证书存放地址
            this.sslContext = SslContextBuilder.forServer(pemInputStream, keyInputStream).build();
        }
        this.future = server.bind(8182).sync();
        log.info("Netty WebSocket Server 启动完毕，监听地址：{}", this.future.channel().localAddress());
        future.channel().closeFuture().sync();
        mainGroup.shutdownGracefully();
        subGroup.shutdownGracefully();
    }

    public void sendMessage(Integer action, String msgId, Object data, Channel channel) {
        WsDataContent wsDataContent = new WsDataContent();
        wsDataContent.setAction(action);
        wsDataContent.setMsgId(msgId);
        wsDataContent.setData(JSONUtil.toJsonStr(data));
        log.info("进入到了sendMessage");
        log.info(channel.toString());
        channel.writeAndFlush(new TextWebSocketFrame(JSONUtil.toJsonStr(wsDataContent)));
    }
}
