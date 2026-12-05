package com.rentit.service.soap.model;

import jakarta.xml.bind.annotation.*;

public class LateReturnSoapModels {

    @XmlRootElement(name = "CalculateLateReturnRequest", namespace = "http://rentit.com/ws/lateReturn")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"rentalId", "actualReturnDate"})
    public static class CalculateLateReturnRequest {
        @XmlElement(namespace = "http://rentit.com/ws/lateReturn")
        private Long rentalId;
        @XmlElement(namespace = "http://rentit.com/ws/lateReturn")
        private String actualReturnDate;

        public CalculateLateReturnRequest() {}
        public CalculateLateReturnRequest(Long rentalId, String actualReturnDate) {
            this.rentalId = rentalId;
            this.actualReturnDate = actualReturnDate;
        }
        public Long getRentalId() { return rentalId; }
        public void setRentalId(Long rentalId) { this.rentalId = rentalId; }
        public String getActualReturnDate() { return actualReturnDate; }
        public void setActualReturnDate(String actualReturnDate) { this.actualReturnDate = actualReturnDate; }
    }

    @XmlRootElement(name = "CalculateLateReturnResponse", namespace = "http://rentit.com/ws/lateReturn")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"lateDays", "dailyPenaltyRate", "penaltyAmount", "onTime", "message"})
    public static class CalculateLateReturnResponse {
        @XmlElement(namespace = "http://rentit.com/ws/lateReturn")
        private long lateDays;
        @XmlElement(namespace = "http://rentit.com/ws/lateReturn")
        private double dailyPenaltyRate;
        @XmlElement(namespace = "http://rentit.com/ws/lateReturn")
        private double penaltyAmount;
        @XmlElement(namespace = "http://rentit.com/ws/lateReturn")
        private boolean onTime;
        @XmlElement(namespace = "http://rentit.com/ws/lateReturn")
        private String message;

        public long getLateDays() { return lateDays; }
        public void setLateDays(long lateDays) { this.lateDays = lateDays; }
        public double getDailyPenaltyRate() { return dailyPenaltyRate; }
        public void setDailyPenaltyRate(double dailyPenaltyRate) { this.dailyPenaltyRate = dailyPenaltyRate; }
        public double getPenaltyAmount() { return penaltyAmount; }
        public void setPenaltyAmount(double penaltyAmount) { this.penaltyAmount = penaltyAmount; }
        public boolean isOnTime() { return onTime; }
        public void setOnTime(boolean onTime) { this.onTime = onTime; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
