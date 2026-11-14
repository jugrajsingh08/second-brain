package com.uday.secondbrain.dto; // FQN
//DTO (Data Transfer Object) is a simple Java object used to transfer data between the server and the client.
public class HealthResponse {
  // private->To achieve Encapsulation.
    private String message;
    private String application;
    private String status;
    private String version;

    public void setVersion(String version) {
        this.version = version;
    }
    public String getVersion() {
        return version;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public String getStatus() {
        return status;
    }

    public void setApplication(String application) {
        this.application = application;
    }
    public String getApplication() {
        return application;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

}