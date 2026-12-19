
package com.queuewise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class QueueWiseProApplication {

    public static void main(String[] args) {
        SpringApplication.run(QueueWiseProApplication.class, args);
    }
}
