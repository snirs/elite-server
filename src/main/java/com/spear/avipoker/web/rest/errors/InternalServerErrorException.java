package com.spear.avipoker.web.rest.errors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.zalando.problem.AbstractThrowableProblem;
import org.zalando.problem.Status;

/**
 * Simple exception with a message, that returns an Internal Server Error code.
 */
public class InternalServerErrorException extends AbstractThrowableProblem {

    private static final long serialVersionUID = 1L;

    Logger logger = LoggerFactory.getLogger(InternalServerErrorException.class);

    public InternalServerErrorException(String message) {

        super(ErrorConstants.DEFAULT_TYPE, "Something went wrong", Status.INTERNAL_SERVER_ERROR,null, null);
        //Log real exception to console
        logger.error(message);
    }

    public InternalServerErrorException(String message, Exception ex) {

        super(ErrorConstants.DEFAULT_TYPE, "Something went wrong", Status.INTERNAL_SERVER_ERROR,null, null);
        //Log real exception to console
        logger.error(message,ex);
    }
}