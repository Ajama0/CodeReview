package com.protection.quote;

public class Quote {

    private final String insurerName;
    private final double monthlyPremium;
    private final int rating;

    public Quote(String insurerName, double monthlyPremium, int rating) {
        this.insurerName = insurerName;
        this.monthlyPremium = monthlyPremium;
        this.rating = rating;
    }

    public String getInsurerName() {
        return insurerName;
    }

    public double getMonthlyPremium() {
        return monthlyPremium;
    }

    public int getRating() {
        return rating;
    }

    @Override
    public String toString() {
        return insurerName + " £" + monthlyPremium;
    }
}
