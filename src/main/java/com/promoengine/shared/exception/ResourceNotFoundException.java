package com.promoengine.shared.exception;

public class ResourceNotFoundException extends BusinessException {
    
    public ResourceNotFoundException(String resource, String identifier) {
        super("RESOURCE_NOT_FOUND", String.format("%s with identifier '%s' not found.", resource, identifier));
    }
}
