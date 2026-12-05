package com.rentit.exception;

import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

/**
 * Règle métier violée / requête incorrecte. REST : 400. SOAP : SOAP Fault de code « Client ».
 */
@SoapFault(faultCode = FaultCode.CLIENT)
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
