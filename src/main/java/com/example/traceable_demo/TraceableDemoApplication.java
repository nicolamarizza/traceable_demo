package com.example.traceable_demo;

import com.example.traceable_demo.processors.TraceableBeanProcessor;
import com.example.traceable_demo.service.MessageTerminal;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TraceableDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(TraceableDemoApplication.class, args);
    }

    @Bean
    public TraceableBeanProcessor traceableBeanProcessor() {
        return new TraceableBeanProcessor();
    }

    @Bean
    public ApplicationRunner applicationRunner(MessageTerminal messageTerminal) {
        return args -> {
            messageTerminal.sendMessage("Hello");
            messageTerminal.receiveMessage("Hi yourself");
        };
    }

}
