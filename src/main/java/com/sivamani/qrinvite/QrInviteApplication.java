package com.sivamani.qrinvite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class QrInviteApplication {
    public static void main(String[] args) {
        SpringApplication.run(QrInviteApplication.class, args);
    }
}
