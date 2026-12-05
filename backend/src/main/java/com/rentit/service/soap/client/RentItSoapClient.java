package com.rentit.service.soap.client;

import com.rentit.exception.BusinessRuleException;
import com.rentit.exception.SoapServiceException;
import com.rentit.service.soap.model.AvailabilitySoapModels.*;
import com.rentit.service.soap.model.DepositSoapModels.*;
import com.rentit.service.soap.model.LateReturnSoapModels.*;
import com.rentit.service.soap.model.PricingSoapModels.*;
import com.rentit.service.soap.model.ValidationSoapModels.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.WebServiceIOException;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.client.SoapFaultClientException;

/**
 * Proxy (stub) SOAP côté client : Spring-WS WebServiceTemplate + JAXB2.
 * Il sérialise les objets Java en XML, envoie l'enveloppe SOAP et désérialise la réponse.
 *
 * L'URL du service est configurable (rentit.soap.endpoint-uri) : par défaut le même serveur,
 * mais les 5 services pourraient être déployés sur une autre machine sans changer le code.
 *
 * Les SOAP Faults sont traduits :
 *  - faute « Client » (requête invalide) -> BusinessRuleException (HTTP 400 côté REST)
 *  - autre faute / service injoignable   -> SoapServiceException (HTTP 502 côté REST)
 */
@Component
public class RentItSoapClient {

    @Value("${rentit.soap.endpoint-uri:http://localhost:${server.port:8080}/ws}")
    private String endpointUri;

    private volatile WebServiceTemplate template;

    private WebServiceTemplate getTemplate() {
        if (template == null) {
            synchronized (this) {
                if (template == null) {
                    Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
                    marshaller.setClassesToBeBound(
                            CheckAvailabilityRequest.class, CheckAvailabilityResponse.class,
                            ValidateRentalRequest.class, ValidateRentalResponse.class,
                            CalculatePricingRequest.class, CalculatePricingResponse.class,
                            EvaluateDepositRequest.class, EvaluateDepositResponse.class,
                            CalculateLateReturnRequest.class, CalculateLateReturnResponse.class
                    );
                    try {
                        marshaller.afterPropertiesSet();
                    } catch (Exception e) {
                        throw new IllegalStateException("Erreur initialisation Jaxb2Marshaller", e);
                    }
                    WebServiceTemplate ws = new WebServiceTemplate(marshaller, marshaller);
                    ws.setDefaultUri(endpointUri);
                    template = ws;
                }
            }
        }
        return template;
    }

    private Object send(Object request) {
        try {
            return getTemplate().marshalSendAndReceive(request);
        } catch (SoapFaultClientException fault) {
            String code = fault.getSoapFault().getFaultCode() != null
                    ? fault.getSoapFault().getFaultCode().getLocalPart() : "";
            String reason = fault.getFaultStringOrReason();
            if ("Client".equals(code) || "Sender".equals(code)) {
                throw new BusinessRuleException("Requête refusée par le service SOAP : " + reason);
            }
            throw new SoapServiceException("Erreur interne du service SOAP : " + reason, fault);
        } catch (WebServiceIOException io) {
            throw new SoapServiceException("Service SOAP injoignable (" + endpointUri + ")", io);
        }
    }

    public CheckAvailabilityResponse checkAvailability(Long itemId, String startDate, String endDate) {
        return (CheckAvailabilityResponse) send(new CheckAvailabilityRequest(itemId, startDate, endDate));
    }

    public ValidateRentalResponse validateRental(Long itemId, Long renterId, String startDate, String endDate) {
        return (ValidateRentalResponse) send(new ValidateRentalRequest(itemId, renterId, startDate, endDate));
    }

    public CalculatePricingResponse calculatePricing(Long itemId, String startDate, String endDate) {
        return (CalculatePricingResponse) send(new CalculatePricingRequest(itemId, startDate, endDate));
    }

    public EvaluateDepositResponse evaluateDeposit(Long itemId, long days, String action) {
        return (EvaluateDepositResponse) send(new EvaluateDepositRequest(itemId, days, action));
    }

    public CalculateLateReturnResponse calculateLateReturn(Long rentalId, String actualReturnDate) {
        return (CalculateLateReturnResponse) send(new CalculateLateReturnRequest(rentalId, actualReturnDate));
    }
}
