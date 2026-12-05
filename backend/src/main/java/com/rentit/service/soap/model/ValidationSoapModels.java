package com.rentit.service.soap.model;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

public class ValidationSoapModels {

    @XmlRootElement(name = "ValidateRentalRequest", namespace = "http://rentit.com/ws/validation")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"itemId", "renterId", "startDate", "endDate"})
    public static class ValidateRentalRequest {
        @XmlElement(namespace = "http://rentit.com/ws/validation")
        private Long itemId;
        @XmlElement(namespace = "http://rentit.com/ws/validation")
        private Long renterId;
        @XmlElement(namespace = "http://rentit.com/ws/validation")
        private String startDate;
        @XmlElement(namespace = "http://rentit.com/ws/validation")
        private String endDate;

        public ValidateRentalRequest() {}
        public ValidateRentalRequest(Long itemId, Long renterId, String startDate, String endDate) {
            this.itemId = itemId;
            this.renterId = renterId;
            this.startDate = startDate;
            this.endDate = endDate;
        }
        public Long getItemId() { return itemId; }
        public void setItemId(Long itemId) { this.itemId = itemId; }
        public Long getRenterId() { return renterId; }
        public void setRenterId(Long renterId) { this.renterId = renterId; }
        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }
        public String getEndDate() { return endDate; }
        public void setEndDate(String endDate) { this.endDate = endDate; }
    }

    @XmlRootElement(name = "ValidateRentalResponse", namespace = "http://rentit.com/ws/validation")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"valid", "message", "violations"})
    public static class ValidateRentalResponse {
        @XmlElement(namespace = "http://rentit.com/ws/validation")
        private boolean valid;
        @XmlElement(namespace = "http://rentit.com/ws/validation")
        private String message;
        @XmlElement(namespace = "http://rentit.com/ws/validation")
        private List<String> violations = new ArrayList<>();

        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public List<String> getViolations() { return violations; }
        public void setViolations(List<String> violations) { this.violations = violations; }
    }
}
