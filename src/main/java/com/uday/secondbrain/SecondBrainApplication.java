package com.uday.secondbrain;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication       // annotation.-> provides extra data , like a sticky note->"This is the main configuration class. Start the application from here."
public class SecondBrainApplication {

    public static void main(String[] args) {
        //Starts the Spring Boot application.
        SpringApplication.run(SecondBrainApplication.class, args);

    }

}