package com.protection.quote.underwriting;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DecisionTest {

    @Test
    void declineBeatsReferBeatsAccept() {
        assertThat(Decision.ACCEPT.mostSevere(Decision.REFER)).isEqualTo(Decision.REFER);
        assertThat(Decision.REFER.mostSevere(Decision.ACCEPT)).isEqualTo(Decision.REFER);
        assertThat(Decision.DECLINE.mostSevere(Decision.REFER)).isEqualTo(Decision.DECLINE);
        assertThat(Decision.REFER.mostSevere(Decision.DECLINE)).isEqualTo(Decision.DECLINE);
    }
}
