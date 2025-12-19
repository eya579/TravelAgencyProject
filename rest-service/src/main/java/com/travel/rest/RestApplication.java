package com.travel.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class RestApplication {

    public static void main(String[] args) {
        // Cette ligne lance le serveur (Tomcat)
        SpringApplication.run(RestApplication.class, args);
    }
}