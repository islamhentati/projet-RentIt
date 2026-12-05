package com.rentit;

import com.rentit.modele.dto.RentalDtos.*;
import com.rentit.metier.RentalService;
import com.rentit.metier.ReviewService;
import com.rentit.service.soap.client.RentItSoapClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class RentItIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RentItSoapClient soapClient;

    @Autowired
    private RentalService rentalService;

    @Autowired
    private ReviewService reviewService;

    @Test
    void allFiveWsdlContractsShouldBePublished() {
        String[] wsdls = {"availability", "validation", "pricing", "deposit", "lateReturn"};
        for (String w : wsdls) {
            var res = restTemplate.getForEntity("http://localhost:8080/ws/" + w + ".wsdl", String.class);
            assertEquals(HttpStatus.OK, res.getStatusCode(), "WSDL manquant: " + w);
            assertNotNull(res.getBody());
            assertTrue(res.getBody().contains("wsdl:definitions"));
        }
    }

    @Test
    void soapClientShouldInvokeAllFiveSoapServices() {
        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = LocalDate.now().plusDays(12);

        var avail = soapClient.checkAvailability(1L, start.toString(), end.toString());
        assertTrue(avail.isAvailable());

        var valid = soapClient.validateRental(1L, 3L, start.toString(), end.toString());
        assertTrue(valid.isValid());

        var selfRent = soapClient.validateRental(1L, 2L, start.toString(), end.toString());
        assertFalse(selfRent.isValid());

        var pricing = soapClient.calculatePricing(1L, start.toString(), end.toString());
        assertEquals(3, pricing.getDays());
        assertTrue(pricing.getTotalPrice() > 0);

        var deposit = soapClient.evaluateDeposit(1L, 7, "HOLD");
        assertEquals("HELD", deposit.getDepositStatus());
        assertTrue(deposit.getDepositAmount() > 450.0);

        var late = soapClient.calculateLateReturn(1L, "2026-10-15");
        assertFalse(late.isOnTime());
        assertEquals(2, late.getLateDays());
        assertTrue(late.getPenaltyAmount() > 0);
    }

    @Test
    void fullRentalScenarioWithSoapOrchestration() {
        LocalDate start = LocalDate.now().plusDays(30);
        LocalDate end = LocalDate.now().plusDays(32);

        RentalPreviewResponse preview = rentalService.previewRental(4L, "karim@rentit.fr", start, end);
        assertTrue(preview.available());
        assertTrue(preview.valid());
        assertEquals(3, preview.days());

        RentalDto created = rentalService.createRental(new CreateRentalRequest(4L, start, end), "karim@rentit.fr");
        assertEquals("PENDING", created.status());
        assertEquals("HELD", created.depositStatus());
        assertNotNull(created.soapSummary());

        RentalDto accepted = rentalService.acceptRental(created.id(), "claire@rentit.fr");
        assertEquals("ACCEPTED", accepted.status());

        // Retour avec 2 jours de retard -> LateReturn SOAP Service calcule la pénalité
        RentalDto completed = rentalService.completeReturn(created.id(), end.plusDays(2), "claire@rentit.fr");
        assertEquals("COMPLETED", completed.status());
        assertTrue(completed.latePenalty() > 0);
        assertEquals("RETAINED", completed.depositStatus());

        ReviewDto review = reviewService.createReview(
                new CreateReviewRequest(created.id(), 5, "Super tente gonflable !"),
                "karim@rentit.fr"
        );
        assertEquals(5, review.rating());
    }
}
