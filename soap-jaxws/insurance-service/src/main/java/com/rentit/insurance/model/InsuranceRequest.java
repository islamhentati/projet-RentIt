package com.rentit.insurance.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/** Objet métier reçu par le service : JAXB le convertit en XML (et inversement). */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "InsuranceRequest", namespace = "http://rentit.com/ws/insurance",
        propOrder = {"itemId", "declaredValue", "days", "level"})
public class InsuranceRequest {

    private long itemId;
    private double declaredValue;
    private int days;
    private CoverageLevel level;

    public InsuranceRequest() {}

    public InsuranceRequest(long itemId, double declaredValue, int days, CoverageLevel level) {
        this.itemId = itemId;
        this.declaredValue = declaredValue;
        this.days = days;
        this.level = level;
    }

    public long getItemId() { return itemId; }
    public void setItemId(long itemId) { this.itemId = itemId; }
    public double getDeclaredValue() { return declaredValue; }
    public void setDeclaredValue(double declaredValue) { this.declaredValue = declaredValue; }
    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }
    public CoverageLevel getLevel() { return level; }
    public void setLevel(CoverageLevel level) { this.level = level; }
}
