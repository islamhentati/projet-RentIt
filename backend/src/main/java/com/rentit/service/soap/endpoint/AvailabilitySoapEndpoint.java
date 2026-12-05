package com.rentit.service.soap.endpoint;

import com.rentit.metier.AvailabilityBusinessService;
import com.rentit.service.soap.model.AvailabilitySoapModels.*;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

/**
 * Couche SERVICE (skeleton SOAP) : ne contient aucune logique métier.
 * Rôle : désérialiser (JAXB) -> déléguer à la couche métier -> sérialiser la réponse.
 */
@Endpoint
public class AvailabilitySoapEndpoint {

    private static final String NS = "http://rentit.com/ws/availability";

    private final AvailabilityBusinessService business;

    public AvailabilitySoapEndpoint(AvailabilityBusinessService business) {
        this.business = business;
    }

    @PayloadRoot(namespace = NS, localPart = "CheckAvailabilityRequest")
    @ResponsePayload
    public CheckAvailabilityResponse checkAvailability(@RequestPayload CheckAvailabilityRequest req) {
        var result = business.check(
                req.getItemId(),
                SoapDates.parse("startDate", req.getStartDate()),
                SoapDates.parse("endDate", req.getEndDate()));

        CheckAvailabilityResponse res = new CheckAvailabilityResponse();
        res.setAvailable(result.available());
        res.setMessage(result.message());
        res.getConflictingPeriods().addAll(result.conflictingPeriods());
        return res;
    }
}
