package com.rentit.service.soap.endpoint;

import com.rentit.metier.RentalValidationBusinessService;
import com.rentit.service.soap.model.ValidationSoapModels.*;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

/** Couche SERVICE (skeleton SOAP) : délègue à {@link RentalValidationBusinessService}. */
@Endpoint
public class ValidationSoapEndpoint {

    private static final String NS = "http://rentit.com/ws/validation";

    private final RentalValidationBusinessService business;

    public ValidationSoapEndpoint(RentalValidationBusinessService business) {
        this.business = business;
    }

    @PayloadRoot(namespace = NS, localPart = "ValidateRentalRequest")
    @ResponsePayload
    public ValidateRentalResponse validateRental(@RequestPayload ValidateRentalRequest req) {
        var result = business.validate(
                req.getItemId(),
                req.getRenterId(),
                SoapDates.parse("startDate", req.getStartDate()),
                SoapDates.parse("endDate", req.getEndDate()));

        ValidateRentalResponse res = new ValidateRentalResponse();
        res.setValid(result.valid());
        res.setMessage(result.message());
        res.getViolations().addAll(result.violations());
        return res;
    }
}
