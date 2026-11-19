package org.openapitools.exception;

/**
 * Description: Errores de negocio. Organizar
 */
public abstract class BusinessException extends RuntimeException{
    protected BusinessException(String message) {
        super(message);
    }
}
