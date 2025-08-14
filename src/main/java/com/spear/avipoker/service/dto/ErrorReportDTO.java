package com.spear.avipoker.service.dto;

/**
 * Created by Igor on 15/01/2021.
 */
public class ErrorReportDTO {


    private String message;

    private String stackTrace;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStackTrace() {
        return stackTrace;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }
}
