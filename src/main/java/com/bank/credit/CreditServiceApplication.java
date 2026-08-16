package com.bank.credit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the credit microservice.
 */
@SpringBootApplication
public class CreditServiceApplication {

    /**
     * Boots the credit service application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(CreditServiceApplication.class, args);
    }
}
