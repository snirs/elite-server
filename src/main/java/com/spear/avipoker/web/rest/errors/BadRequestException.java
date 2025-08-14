package com.spear.avipoker.web.rest.errors;

import org.zalando.problem.AbstractThrowableProblem;
import org.zalando.problem.Status;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by Igor on 5/8/19.
 */
public class BadRequestException extends AbstractThrowableProblem {

    private static final long serialVersionUID = 1L;
    private static final String messagePrefix = "-brex-";


    public BadRequestException(String message) {
        super(ErrorConstants.BAD_REQUEST_TYPE, messagePrefix + message, Status.BAD_REQUEST);

    }

}

