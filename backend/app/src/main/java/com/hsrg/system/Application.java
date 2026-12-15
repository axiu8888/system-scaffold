package com.hsrg.system;

import com.hsrg.core.Utils;
import com.hsrg.spring.aop.log.EnableHttpLoggingHandler;
import com.hsrg.spring.ctx.EnableSpringCtxInit;
import com.hsrg.spring.ctx.SpringCtxHolder;
import com.hsrg.spring.swagger.EnableSwaggerApi;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.InetAddress;


@Slf4j
@EnableSpringCtxInit
@EnableHttpLoggingHandler
@EnableSwaggerApi
@MapperScan("com.hsrg.system.**.mapper")
@EnableScheduling
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }


    @EventListener(ApplicationReadyEvent.class)
    public void onAppStart() throws Exception {
        String ip = InetAddress.getLocalHost().getHostAddress();
        String port = SpringCtxHolder.getEnvProperty("server.port");
        String path = SpringCtxHolder.getEnvProperty("server.servlet.context-path");
        String swaggerBaseUrl = SpringCtxHolder.getEnvProperty("springfox.documentation.swagger-ui.base-url");
        swaggerBaseUrl = Utils.withs(swaggerBaseUrl, "/", "/");
        String address = ip + ":" + port + path;
        log.info("\n---------------------------------------------------------------------------------" +
                "\n\t[ " + SpringCtxHolder.getAppName() + " ] is running! Access URLs:" +
                "\n\tLocal: \t\t\thttp://localhost:" + port + path + "/" +
                "\n\tExternal: \t\thttp://" + address + "/" +
                "\n\tSwagger文档: \thttp://" + address + swaggerBaseUrl + "swagger-ui/index.html" +
                //"\n\tknife4j文档: \thttp://" + address + "/doc.html" +
                "\n---------------------------------------------------------------------------------");
    }

}
