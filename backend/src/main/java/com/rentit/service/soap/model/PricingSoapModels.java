package com.rentit.service.soap.model;

import jakarta.xml.bind.annotation.*;

public class PricingSoapModels {

    @XmlRootElement(name = "CalculatePricingRequest", namespace = "http://rentit.com/ws/pricing")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"itemId", "startDate", "endDate"})
    public static class CalculatePricingRequest {
        @XmlElement(namespace = "http://rentit.com/ws/pricing")
        private Long itemId;
        @XmlElement(namespace = "http://rentit.com/ws/pricing")
        private String startDate;
        @XmlElement(namespace = "http://rentit.com/ws/pricing")
        private String endDate;

        public CalculatePricingRequest() {}
        public CalculatePricingRequest(Long itemId, String startDate, String endDate) {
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

    @XmlRootElement(name = "CalculatePricingResponse", namespace = "http://rentit.com/ws/pricing")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"days", "dailyPrice", "subtotal", "serviceFee", "totalPrice", "breakdown"})
    public static class CalculatePricingResponse {
        @XmlElement(namespace = "http://rentit.com/ws/pricing")
        private long days;
        @XmlElement(namespace = "http://rentit.com/ws/pricing")
        private double dailyPrice;
        @XmlElement(namespace = "http://rentit.com/ws/pricing")
        private double subtotal;
        @XmlElement(namespace = "http://rentit.com/ws/pricing")
        private double serviceFee;
        @XmlElement(namespace = "http://rentit.com/ws/pricing")
        private double totalPrice;
        @XmlElement(namespace = "http://rentit.com/ws/pricing")
        private String breakdown;

        public long getDays() { return days; }
        public void setDays(long days) { this.days = days; }
        public double getDailyPrice() { return dailyPrice; }
        public void setDailyPrice(double dailyPrice) { this.dailyPrice = dailyPrice; }
        public double getSubtotal() { return subtotal; }
        public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
        public double getServiceFee() { return serviceFee; }
        public void setServiceFee(double serviceFee) { this.serviceFee = serviceFee; }
        public double getTotalPrice() { return totalPrice; }
        public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
        public String getBreakdown() { return breakdown; }
        public void setBreakdown(String breakdown) { this.breakdown = breakdown; }
    }
}
