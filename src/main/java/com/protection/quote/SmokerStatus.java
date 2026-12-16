package com.protection.quote;

/** "Not stated" is valid input and is priced as a smoker (SPEC 6.3). */
public enum SmokerStatus {
    SMOKER,
    NON_SMOKER,
    NOT_STATED;

    public boolean pricedAsSmoker() {
        return this != NON_SMOKER;
    }
}
