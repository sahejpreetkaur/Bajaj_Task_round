package com.example.bfh;

import com.example.bfh.service.QualifierService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BfhQualifierApplication {

    public static void main(String[] args) {
        SpringApplication.run(BfhQualifierApplication.class, args);
    }

    @Bean
    ApplicationRunner runner(QualifierService service) {
        return args -> service.runFlow();
    }
}
