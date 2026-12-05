package com.rentit.service.soap.endpoint;

import com.rentit.metier.DepositBusinessService;
import com.rentit.service.soap.model.DepositSoapModels.*;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

/** Couche SERVICE (skeleton SOAP) : délègue à {@link DepositBusinessService}. */
@Endpoint
public class DepositSoapEndpoint {

    private static final String NS = "http://rentit.com/ws/deposit";

    private final DepositBusinessService business;

    public DepositSoapEndpoint(DepositBusinessService business) {
        this.business = business;
    }

    @PayloadRoot(namespace = NS, localPart = "EvaluateDepositRequest")
    @ResponsePayload
    public EvaluateDepositResponse evaluateDeposit(@RequestPayload EvaluateDepositRequest req) {
        var result = business.evaluate(req.getItemId(), req.getDays(), req.getAction());

        EvaluateDepositResponse res = new EvaluateDepositResponse();
        res.setDepositAmount(result.depositAmount());
        res.setDepositStatus(result.depositStatus());
        res.setRuleApplied(result.ruleApplied());
        return res;
    }
}
