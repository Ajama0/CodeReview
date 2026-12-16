package com.protection.quote.underwriting;

/** Declared from least to most severe, so "most severe wins" is a comparison, not a chain of ifs. */
public enum Decision {
    ACCEPT,
    REFER,
    DECLINE;

    public Decision mostSevere(Decision other) {
        return compareTo(other) >= 0 ? this : other;
    }
}
