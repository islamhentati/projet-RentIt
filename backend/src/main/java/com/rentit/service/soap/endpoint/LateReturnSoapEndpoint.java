package com.rentit.service.soap.endpoint;

import com.rentit.metier.LateReturnBusinessService;
import com.rentit.service.soap.model.LateReturnSoapModels.*;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

/** Couche SERVICE (skeleton SOAP) : délègue à {@link LateReturnBusinessService}. */
@Endpoint
public class LateReturnSoapEndpoint {

    private static final String NS = "http://rentit.com/ws/lateReturn";

    private final LateReturnBusinessService business;

    public LateReturnSoapEndpoint(LateReturnBusinessService business) {
        this.business = business;
    }

    @PayloadRoot(namespace = NS, localPart = "CalculateLateReturnRequest")
    @ResponsePayload
    public CalculateLateReturnResponse calculateLateReturn(@RequestPayload CalculateLateReturnRequest req) {
        var result = business.calculate(
                req.getRentalId(),
                SoapDates.parse("actualReturnDate", req.getActualReturnDate()));

        CalculateLateReturnResponse res = new CalculateLateReturnResponse();
        res.setLateDays(result.lateDays());
        res.setDailyPenaltyRate(result.dailyPenaltyRate());
        res.setPenaltyAmount(result.penaltyAmount());
        res.setOnTime(result.onTime());
        res.setMessage(result.message());
        return res;
    }
}
