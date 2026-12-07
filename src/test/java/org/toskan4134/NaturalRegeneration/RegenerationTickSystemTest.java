package org.toskan4134.NaturalRegeneration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RegenerationTickSystemTest {

    private static RegenConfig capped(String min, String max) {
        RegenConfig cfg = new RegenConfig();
        cfg.setHealthCapMin(min);
        cfg.setHealthCapMax(max);
        return cfg;
    }

    @Test
    void healsFullAmountWithoutLimits() {
        assertEquals(2f, RegenerationTickSystem.healAmount(50, 100, 2, capped("", "")));
    }

    @Test
    void neverHealsAboveMaxHealth() {
        assertEquals(1f, RegenerationTickSystem.healAmount(99, 100, 5, capped("", "")));
    }

    @Test
    void stopsAtPercentageCap() {
        assertEquals(0.5f, RegenerationTickSystem.healAmount(79.5f, 100, 2, capped("", "80%")));
        assertEquals(0f, RegenerationTickSystem.healAmount(85, 100, 2, capped("", "80%")));
    }

    @Test
    void absoluteCapAboveMaxIsClampedToMax() {
        assertEquals(1f, RegenerationTickSystem.healAmount(149, 150, 2, capped("", "200")));
    }

    @Test
    void doesNotHealBelowMinimumHealth() {
        assertEquals(0f, RegenerationTickSystem.healAmount(29, 100, 2, capped("30%", "")));
        assertEquals(2f, RegenerationTickSystem.healAmount(30, 100, 2, capped("30%", "")));
        assertEquals(0f, RegenerationTickSystem.healAmount(9, 200, 2, capped("10", "")));
    }
}
