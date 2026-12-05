package com.rentit.service.soap.model;

import jakarta.xml.bind.annotation.*;

public class DepositSoapModels {

    @XmlRootElement(name = "EvaluateDepositRequest", namespace = "http://rentit.com/ws/deposit")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"itemId", "days", "action"})
    public static class EvaluateDepositRequest {
        @XmlElement(namespace = "http://rentit.com/ws/deposit")
        private Long itemId;
        @XmlElement(namespace = "http://rentit.com/ws/deposit")
        private long days;
        @XmlElement(namespace = "http://rentit.com/ws/deposit")
        private String action; // COMPUTE, HOLD, RELEASE, RETAIN

        public EvaluateDepositRequest() {}
        public EvaluateDepositRequest(Long itemId, long days, String action) {
            this.itemId = itemId;
            this.days = days;
            this.action = action;
        }
        public Long getItemId() { return itemId; }
        public void setItemId(Long itemId) { this.itemId = itemId; }
        public long getDays() { return days; }
        public void setDays(long days) { this.days = days; }
        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
    }

    @XmlRootElement(name = "EvaluateDepositResponse", namespace = "http://rentit.com/ws/deposit")
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(propOrder = {"depositAmount", "depositStatus", "ruleApplied"})
    public static class EvaluateDepositResponse {
        @XmlElement(namespace = "http://rentit.com/ws/deposit")
        private double depositAmount;
        @XmlElement(namespace = "http://rentit.com/ws/deposit")
        private String depositStatus;
        @XmlElement(namespace = "http://rentit.com/ws/deposit")
        private String ruleApplied;

        public double getDepositAmount() { return depositAmount; }
        public void setDepositAmount(double depositAmount) { this.depositAmount = depositAmount; }
        public String getDepositStatus() { return depositStatus; }
        public void setDepositStatus(String depositStatus) { this.depositStatus = depositStatus; }
        public String getRuleApplied() { return ruleApplied; }
        public void setRuleApplied(String ruleApplied) { this.ruleApplied = ruleApplied; }
    }
}
