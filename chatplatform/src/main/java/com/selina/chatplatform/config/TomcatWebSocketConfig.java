package com.selina.chatplatform.config;

import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TomcatWebSocketConfig implements WebServerFactoryCustomizer<TomcatServletWebServerFactory> {

    @Override
    public void customize(TomcatServletWebServerFactory factory) {
        factory.addConnectorCustomizers(connector -> {
            //  WebSocket 的文本消息缓冲区大小
            connector.setProperty("org.apache.tomcat.websocket.textBufferSize", "524288");
            // 512KB
        });
    }
}