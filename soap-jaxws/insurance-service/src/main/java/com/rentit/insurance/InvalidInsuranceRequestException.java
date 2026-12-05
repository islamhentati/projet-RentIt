package com.rentit.insurance;

import com.rentit.insurance.model.InsuranceFault;
import jakarta.xml.ws.WebFault;

/**
 * Exception métier convertie par JAX-WS en SOAP Fault : le WSDL déclare un élément
 * &lt;InvalidInsuranceRequestFault&gt; que le client peut intercepter via un try/catch Java classique.
 */
@WebFault(name = "InvalidInsuranceRequestFault",
        targetNamespace = "http://rentit.com/ws/insurance",
        faultBean = "com.rentit.insurance.model.InsuranceFault")
public class InvalidInsuranceRequestException extends Exception {

    private final InsuranceFault faultInfo;

    public InvalidInsuranceRequestException(String message, InsuranceFault faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public InvalidInsuranceRequestException(String message, InsuranceFault faultInfo, Throwable cause) {
        super(message, cause);
        this.faultInfo = faultInfo;
    }

    /** Requis par JAX-WS : retourne le bean de détail de la faute. */
    public InsuranceFault getFaultInfo() {
        return faultInfo;
    }
}
