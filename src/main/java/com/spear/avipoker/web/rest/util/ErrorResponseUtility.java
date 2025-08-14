package com.spear.avipoker.web.rest.util;

import com.spear.avipoker.web.rest.errors.BadRequestException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

/**
 * Created by Igor on 19/12/2020.
 */
public class ErrorResponseUtility {

    public static ResponseEntity createBadRequest(Exception ex) {
        String message = "Something wen't wrong";
        if (ex instanceof BadRequestException) {
            message = ex.getMessage();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add("X-elitePokerApp-error", message);

        return ResponseEntity.badRequest().headers(headers).body(message);


    }
}
