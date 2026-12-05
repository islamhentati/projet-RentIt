package com.rentit.exception;

import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

/**
 * Ressource absente. REST : 404 (GlobalExceptionHandler). SOAP : SOAP Fault de code « Client ».
 */
@SoapFault(faultCode = FaultCode.CLIENT)
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
