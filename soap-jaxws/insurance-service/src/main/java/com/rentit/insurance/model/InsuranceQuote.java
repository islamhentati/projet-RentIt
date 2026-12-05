package com.rentit.insurance.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/** Objet métier renvoyé par le service (devis d'assurance), sérialisé en XML par JAXB. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "InsuranceQuote", namespace = "http://rentit.com/ws/insurance",
        propOrder = {"itemId", "level", "days", "premium", "coverageAmount", "deductible", "currency", "quoteDate"})
public class InsuranceQuote {

    private long itemId;
    private CoverageLevel level;
    private int days;
    private double premium;
    private double coverageAmount;
    private double deductible;
    private String currency;
    private String quoteDate;

    public InsuranceQuote() {}

    public long getItemId() { return itemId; }
    public void setItemId(long itemId) { this.itemId = itemId; }
    public CoverageLevel getLevel() { return level; }
    public void setLevel(CoverageLevel level) { this.level = level; }
    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }
    public double getPremium() { return premium; }
    public void setPremium(double premium) { this.premium = premium; }
    public double getCoverageAmount() { return coverageAmount; }
    public void setCoverageAmount(double coverageAmount) { this.coverageAmount = coverageAmount; }
    public double getDeductible() { return deductible; }
    public void setDeductible(double deductible) { this.deductible = deductible; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getQuoteDate() { return quoteDate; }
    public void setQuoteDate(String quoteDate) { this.quoteDate = quoteDate; }
}
