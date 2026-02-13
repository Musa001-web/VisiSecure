package com.visisecure;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class VisiSecureApplication {

    public static void main(String[] args) {
        SpringApplication.run(VisiSecureApplication.class, args);
    }

}
