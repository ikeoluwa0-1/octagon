package com.coralpay.jcard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

//@SpringBootApplication(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
//public class JcardApplication {
//
//    public static void main(String[] args) {
//        SpringApplication.run(JcardApplication.class, args);
//    }
//
//}
@SpringBootApplication(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class }, scanBasePackages = "com.coralpay.jcard")
public class JcardApplication {
    public static void main(String[] args) {
        SpringApplication.run(JcardApplication.class, args);
    }
}
