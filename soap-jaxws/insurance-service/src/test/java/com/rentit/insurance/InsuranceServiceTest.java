package com.rentit.insurance;

import com.rentit.insurance.model.CoverageLevel;
import com.rentit.insurance.model.InsuranceQuote;
import com.rentit.insurance.model.InsuranceRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests de la logique métier du service (sans réseau). */
class InsuranceServiceTest {

    private final InsuranceService service = new InsuranceService();

    @Test
    void calculateQuote_standard_returnsExpectedAmounts() throws Exception {
        InsuranceQuote q = service.calculateQuote(new InsuranceRequest(1, 450.0, 3, CoverageLevel.STANDARD));

        assertEquals(10.8, q.getPremium(), 0.001);          // 450 × 0,8 % × 3 jours
        assertEquals(360.0, q.getCoverageAmount(), 0.001);  // 80 % de la valeur déclarée
        assertEquals(45.0, q.getDeductible(), 0.001);       // franchise 10 %
        assertEquals("EUR", q.getCurrency());
        assertEquals(CoverageLevel.STANDARD, q.getLevel());
    }

    @Test
    void estimatePremium_premiumHasNoDeductible() throws Exception {
        assertEquals(36.0, service.estimatePremium(1000.0, 3, CoverageLevel.PREMIUM), 0.001);
        InsuranceQuote q = service.calculateQuote(new InsuranceRequest(2, 1000.0, 3, CoverageLevel.PREMIUM));
        assertEquals(0.0, q.getDeductible(), 0.001);
    }

    @Test
    void listCoverageLevels_returnsAllLevels() {
        assertEquals(3, service.listCoverageLevels().size());
    }

    @Test
    void invalidDeclaredValue_throwsFaultWithCode() {
        InvalidInsuranceRequestException ex = assertThrows(InvalidInsuranceRequestException.class,
                () -> service.estimatePremium(-5.0, 3, CoverageLevel.BASIC));
        assertEquals("INVALID_DECLARED_VALUE", ex.getFaultInfo().getCode());
    }

    @Test
    void invalidDays_throwsFaultWithCode() {
        InvalidInsuranceRequestException ex = assertThrows(InvalidInsuranceRequestException.class,
                () -> service.calculateQuote(new InsuranceRequest(1, 100.0, 0, CoverageLevel.BASIC)));
        assertEquals("INVALID_DAYS", ex.getFaultInfo().getCode());
    }

    @Test
    void nullRequest_throwsFault() {
        InvalidInsuranceRequestException ex = assertThrows(InvalidInsuranceRequestException.class,
                () -> service.calculateQuote(null));
        assertEquals("MISSING_REQUEST", ex.getFaultInfo().getCode());
    }
}
