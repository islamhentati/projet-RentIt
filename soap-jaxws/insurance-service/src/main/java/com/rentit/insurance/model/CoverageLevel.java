package com.rentit.insurance.model;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlType;

/** Niveaux de couverture proposés. Exposé dans le WSDL comme type simple énuméré (xs:string + enumeration). */
@XmlType(name = "CoverageLevel", namespace = "http://rentit.com/ws/insurance")
@XmlEnum
public enum CoverageLevel {
    /** Couverture de base : prime faible, franchise élevée. */
    BASIC(0.005, 0.50, 0.20),
    /** Couverture standard. */
    STANDARD(0.008, 0.80, 0.10),
    /** Couverture premium : valeur déclarée couverte à 100 %, sans franchise. */
    PREMIUM(0.012, 1.00, 0.00);

    private final double dailyRate;       // part de la valeur déclarée facturée par jour
    private final double coverageRatio;   // part de la valeur déclarée remboursée en cas de sinistre
    private final double deductibleRatio; // franchise (part de la valeur déclarée)

    CoverageLevel(double dailyRate, double coverageRatio, double deductibleRatio) {
        this.dailyRate = dailyRate;
        this.coverageRatio = coverageRatio;
        this.deductibleRatio = deductibleRatio;
    }

    public double dailyRate() { return dailyRate; }
    public double coverageRatio() { return coverageRatio; }
    public double deductibleRatio() { return deductibleRatio; }
}
