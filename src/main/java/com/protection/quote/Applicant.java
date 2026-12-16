package com.protection.quote;

import java.time.LocalDate;
import java.util.Objects;

/**
 * The person asking for cover, as entered by the adviser. Advisers often go back and edit a field
 * (sum assured, term, smoker status) and quote again.
 */
public class Applicant {

    private String name;
    private LocalDate dateOfBirth;
    private int heightCm;
    private double weightKg;
    private Boolean smoker; // null when the applicant has not said
    private String occupation;
    private double sumAssured;
    private int termYears;

    public Applicant(String name, LocalDate dateOfBirth, int heightCm, double weightKg, Boolean smoker,
                     String occupation, double sumAssured, int termYears) {
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.smoker = smoker;
        this.occupation = occupation;
        this.sumAssured = sumAssured;
        this.termYears = termYears;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public int getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(int heightCm) {
        this.heightCm = heightCm;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = weightKg;
    }

    public Boolean getSmoker() {
        return smoker;
    }

    public void setSmoker(Boolean smoker) {
        this.smoker = smoker;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public double getSumAssured() {
        return sumAssured;
    }

    public void setSumAssured(double sumAssured) {
        this.sumAssured = sumAssured;
    }

    public int getTermYears() {
        return termYears;
    }

    public void setTermYears(int termYears) {
        this.termYears = termYears;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Applicant)) return false;
        Applicant that = (Applicant) o;
        return heightCm == that.heightCm
                && Double.compare(weightKg, that.weightKg) == 0
                && Double.compare(sumAssured, that.sumAssured) == 0
                && termYears == that.termYears
                && Objects.equals(name, that.name)
                && Objects.equals(dateOfBirth, that.dateOfBirth)
                && Objects.equals(smoker, that.smoker)
                && Objects.equals(occupation, that.occupation);
    }

    @Override
    public String toString() {
        return "Applicant{name='" + name + "', dateOfBirth=" + dateOfBirth + ", heightCm=" + heightCm
                + ", weightKg=" + weightKg + ", smoker=" + smoker + ", occupation='" + occupation
                + "', sumAssured=" + sumAssured + ", termYears=" + termYears + '}';
    }
}
