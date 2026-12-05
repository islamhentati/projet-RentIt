package com.rentit.insurance;

import com.rentit.insurance.model.CoverageLevel;
import com.rentit.insurance.model.InsuranceFault;
import com.rentit.insurance.model.InsuranceQuote;
import com.rentit.insurance.model.InsuranceRequest;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * ÉTAPE 1 du cycle de vie : EXPOSITION du service par annotations.
 *
 *  - @WebService  : la classe devient un service web (portType + service dans le WSDL généré)
 *  - @WebMethod   : chaque méthode exposée devient une opération SOAP
 *  - @WebParam    : nom des paramètres dans le message SOAP
 *  - @WebResult   : nom de l'élément de retour
 *  - @SOAPBinding : style document/literal « wrapped » (le style interopérable de référence)
 *
 * Les objets métier (InsuranceRequest, InsuranceQuote, CoverageLevel) sont convertis en XML par JAXB.
 * Les erreurs métier sont levées sous forme d'exception -> SOAP Fault.
 */
@WebService(
        name = "InsuranceService",                       // portType
        serviceName = "InsuranceWebService",             // service
        portName = "InsurancePort",                      // port
        targetNamespace = "http://rentit.com/ws/insurance")
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL,
        parameterStyle = SOAPBinding.ParameterStyle.WRAPPED)
public class InsuranceService {

    static final double MAX_DECLARED_VALUE = 100_000.0;
    static final int MAX_DAYS = 365;

    /** Échange d'objets métier : InsuranceRequest (entrée) -> InsuranceQuote (sortie). */
    @WebMethod(operationName = "calculateQuote")
    @WebResult(name = "quote")
    public InsuranceQuote calculateQuote(
            @WebParam(name = "request") InsuranceRequest request) throws InvalidInsuranceRequestException {

        if (request == null) {
            throw fault("MISSING_REQUEST", "La requête de devis est obligatoire.");
        }
        if (request.getItemId() <= 0) {
            throw fault("INVALID_ITEM_ID", "Identifiant d'objet invalide : " + request.getItemId());
        }
        validateAmounts(request.getDeclaredValue(), request.getDays(), request.getLevel());

        CoverageLevel level = request.getLevel();
        InsuranceQuote quote = new InsuranceQuote();
        quote.setItemId(request.getItemId());
        quote.setLevel(level);
        quote.setDays(request.getDays());
        quote.setPremium(premium(request.getDeclaredValue(), request.getDays(), level));
        quote.setCoverageAmount(round2(request.getDeclaredValue() * level.coverageRatio()));
        quote.setDeductible(round2(request.getDeclaredValue() * level.deductibleRatio()));
        quote.setCurrency("EUR");
        quote.setQuoteDate(LocalDate.now().toString());
        return quote;
    }

    /** Opération à paramètres simples : retourne uniquement la prime. */
    @WebMethod(operationName = "estimatePremium")
    @WebResult(name = "premium")
    public double estimatePremium(
            @WebParam(name = "declaredValue") double declaredValue,
            @WebParam(name = "days") int days,
            @WebParam(name = "level") CoverageLevel level) throws InvalidInsuranceRequestException {

        validateAmounts(declaredValue, days, level);
        return premium(declaredValue, days, level);
    }

    /** Opération sans paramètre : retourne une liste (élément répété dans la réponse XML). */
    @WebMethod(operationName = "listCoverageLevels")
    @WebResult(name = "level")
    public List<CoverageLevel> listCoverageLevels() {
        return Arrays.asList(CoverageLevel.values());
    }

    // ------------------------------------------------------------------ logique interne

    private static void validateAmounts(double declaredValue, int days, CoverageLevel level)
            throws InvalidInsuranceRequestException {
        if (level == null) {
            throw fault("INVALID_LEVEL", "Le niveau de couverture est obligatoire (BASIC, STANDARD ou PREMIUM).");
        }
        if (Double.isNaN(declaredValue) || declaredValue <= 0 || declaredValue > MAX_DECLARED_VALUE) {
            throw fault("INVALID_DECLARED_VALUE",
                    "La valeur déclarée doit être comprise entre 0 (exclu) et " + MAX_DECLARED_VALUE + " EUR : " + declaredValue);
        }
        if (days < 1 || days > MAX_DAYS) {
            throw fault("INVALID_DAYS", "La durée doit être comprise entre 1 et " + MAX_DAYS + " jours : " + days);
        }
    }

    static double premium(double declaredValue, int days, CoverageLevel level) {
        // Prime journalière = valeur déclarée × taux du niveau ; minimum de perception : 1 EUR.
        return Math.max(1.0, round2(declaredValue * level.dailyRate() * days));
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static InvalidInsuranceRequestException fault(String code, String reason) {
        return new InvalidInsuranceRequestException(reason, new InsuranceFault(code, reason));
    }
}
