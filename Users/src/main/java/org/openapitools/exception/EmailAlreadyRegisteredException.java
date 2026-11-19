package org.openapitools.exception;

/**
 * Description: Email ya existente
 */
public class EmailAlreadyRegisteredException extends BusinessException{
    public EmailAlreadyRegisteredException (String message) {
        super(message);
    }
}
