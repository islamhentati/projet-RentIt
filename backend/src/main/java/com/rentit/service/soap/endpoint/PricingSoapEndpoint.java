package com.rentit.service.soap.endpoint;

import com.rentit.metier.PricingBusinessService;
import com.rentit.service.soap.model.PricingSoapModels.*;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

/** Couche SERVICE (skeleton SOAP) : délègue à {@link PricingBusinessService}. */
@Endpoint
public class PricingSoapEndpoint {

    private static final String NS = "http://rentit.com/ws/pricing";

    private final PricingBusinessService business;

    public PricingSoapEndpoint(PricingBusinessService business) {
        this.business = business;
    }

    @PayloadRoot(namespace = NS, localPart = "CalculatePricingRequest")
    @ResponsePayload
    public CalculatePricingResponse calculatePricing(@RequestPayload CalculatePricingRequest req) {
        var result = business.calculate(
                req.getItemId(),
                SoapDates.parse("startDate", req.getStartDate()),
                SoapDates.parse("endDate", req.getEndDate()));

        CalculatePricingResponse res = new CalculatePricingResponse();
        res.setDays(result.days());
        res.setDailyPrice(result.dailyPrice());
        res.setSubtotal(result.subtotal());
        res.setServiceFee(result.serviceFee());
        res.setTotalPrice(result.totalPrice());
        res.setBreakdown(result.breakdown());
        return res;
    }
}
