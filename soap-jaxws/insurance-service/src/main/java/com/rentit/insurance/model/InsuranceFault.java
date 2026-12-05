package com.rentit.insurance.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/** Détail de la SOAP Fault (« faultBean ») : code machine + raison lisible. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "InsuranceFault", namespace = "http://rentit.com/ws/insurance",
        propOrder = {"code", "reason"})
public class InsuranceFault {

    private String code;
    private String reason;

    public InsuranceFault() {}

    public InsuranceFault(String code, String reason) {
        this.code = code;
        this.reason = reason;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
