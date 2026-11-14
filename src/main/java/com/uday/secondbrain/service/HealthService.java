package com.uday.secondbrain.service;

import com.uday.secondbrain.dto.HealthResponse;
import org.springframework.stereotype.Service;

//Earlier controller was doing everything , So the controller had the business logic but now we are seperating.
@Service // annotation
public class HealthService { // heatlhservice becomes a bean
    public HealthResponse getHealth(){

        HealthResponse response = new HealthResponse();

        response.setMessage("Welcome to Second Brain");
        response.setApplication("Personal Knowledge Operating System");
        response.setStatus("RUNNING");
        response.setVersion("1.0.0");

        return response;
        // we are returning object because object contains multiple piece of data and spring boot converts into json
        // using jackson library.


    }
}