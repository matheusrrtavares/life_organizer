package com.lifeorganizer.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Long resourceId) {
        super(resourceName + " with id " + resourceId + " not found");
    }
}
