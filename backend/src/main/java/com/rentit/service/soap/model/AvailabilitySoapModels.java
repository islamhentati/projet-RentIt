package com.rentit.service.soap.model;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

public class AvailabilitySoapModels {

    @XmlRootElement(name = "CheckAvailabilityRequest", namespace = "http://rentit.com/ws/availability")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"itemId", "startDate", "endDate"})
    public static class CheckAvailabilityRequest {
        @XmlElement(namespace = "http://rentit.com/ws/availability")
        private Long itemId;
        @XmlElement(namespace = "http://rentit.com/ws/availability")
        private String startDate;
        @XmlElement(namespace = "http://rentit.com/ws/availability")
        private String endDate;

        public CheckAvailabilityRequest() {}
        public CheckAvailabilityRequest(Long itemId, String startDate, String endDate) {
            this.itemId = itemId;
            this.startDate = startDate;
            this.endDate = endDate;
        }
        public Long getItemId() { return itemId; }
        public void setItemId(Long itemId) { this.itemId = itemId; }
        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }
        public String getEndDate() { return endDate; }
        public void setEndDate(String endDate) { this.endDate = endDate; }
    }

    @XmlRootElement(name = "CheckAvailabilityResponse", namespace = "http://rentit.com/ws/availability")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"available", "message", "conflictingPeriods"})
    public static class CheckAvailabilityResponse {
        @XmlElement(namespace = "http://rentit.com/ws/availability")
        private boolean available;
        @XmlElement(namespace = "http://rentit.com/ws/availability")
        private String message;
        @XmlElement(namespace = "http://rentit.com/ws/availability")
        private List<String> conflictingPeriods = new ArrayList<>();

        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public List<String> getConflictingPeriods() { return conflictingPeriods; }
        public void setConflictingPeriods(List<String> conflictingPeriods) { this.conflictingPeriods = conflictingPeriods; }
    }
}
