package com.protection.quote;

public class Insurer {

    private final String name;
    private final int rating;
    private final double ratePerThousand;
    private final double maxSumAssured;
    private final int maxAge;

    public Insurer(String name, int rating, double ratePerThousand, double maxSumAssured, int maxAge) {
        this.name = name;
        this.rating = rating;
        this.ratePerThousand = ratePerThousand;
        this.maxSumAssured = maxSumAssured;
        this.maxAge = maxAge;
    }

    public String getName() {
        return name;
    }

    public int getRating() {
        return rating;
    }

    public double getRatePerThousand() {
        return ratePerThousand;
    }

    public double getMaxSumAssured() {
        return maxSumAssured;
    }

    public int getMaxAge() {
        return maxAge;
    }
}
