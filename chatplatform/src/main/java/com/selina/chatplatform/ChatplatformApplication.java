package com.selina.chatplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class ChatplatformApplication  extends SpringBootServletInitializer {

	public static void main(String[] args) {
		SpringApplication.run(ChatplatformApplication.class, args);
	}


}
