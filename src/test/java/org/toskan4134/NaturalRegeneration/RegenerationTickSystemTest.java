package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.codec.ExtraInfo;
import org.bson.BsonDocument;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegenerationTickSystemTest {

    private static RegenConfig config(String cap, String min) {
        RegenConfig cfg = new RegenConfig();
        cfg.setHealthCap(cap);
        cfg.setMinHealth(min);
        return cfg;
    }

    @Test
    void healsFullAmountWithoutLimits() {
        assertEquals(2f, RegenerationTickSystem.healAmount(50, 100, 2, config("", "")));
    }

    @Test
    void neverHealsAboveMaxHealth() {
        assertEquals(1f, RegenerationTickSystem.healAmount(99, 100, 5, config("", "")));
    }

    @Test
    void stopsAtPercentageCap() {
        assertEquals(0.5f, RegenerationTickSystem.healAmount(79.5f, 100, 2, config("80%", "")));
        assertEquals(0f, RegenerationTickSystem.healAmount(85, 100, 2, config("80%", "")));
    }

    @Test
    void absoluteCapAboveMaxIsClampedToMax() {
        assertEquals(1f, RegenerationTickSystem.healAmount(149, 150, 2, config("200", "")));
    }

    @Test
    void doesNotHealBelowMinimumHealth() {
        assertEquals(0f, RegenerationTickSystem.healAmount(29, 100, 2, config("", "30%")));
        assertEquals(2f, RegenerationTickSystem.healAmount(30, 100, 2, config("", "30%")));
        assertEquals(0f, RegenerationTickSystem.healAmount(9, 200, 2, config("", "10")));
    }

    @Test
    void disablingKeywordsClearTheValue() {
        assertEquals("", config("none", "off").getHealthCap());
        assertEquals("", config("0", "").getHealthCap());
    }

    @Test
    void anyZeroDisablesTheValue() {
        assertEquals("", config("0%", "0.0").getHealthCap());
        assertEquals("", config("", "0.0").getMinHealth());
    }

    @Test
    void rejectsInvalidHealthValues() {
        for (String bad : new String[]{"abc", "-5%", "NaN", "Infinity", "1e3", "0x10", "80f", "%"}) {
            assertThrows(IllegalArgumentException.class, () -> new RegenConfig().setHealthCap(bad), bad);
        }
    }

    @Test
    void detectsMinAboveMaxOnlyForSameUnit() {
        assertTrue(RegenConfig.isMinAboveMax("80%", "50%"));
        assertTrue(RegenConfig.isMinAboveMax("80", "50"));
        assertFalse(RegenConfig.isMinAboveMax("30%", "80%"));
        assertFalse(RegenConfig.isMinAboveMax("80", "50%"));
        assertFalse(RegenConfig.isMinAboveMax("", "50%"));
    }

    @Test
    void invalidConfigValuesFallBackToDefaults() {
        RegenConfig cfg = RegenConfig.CODEC.decode(
                BsonDocument.parse("{\"Amount\": \"0\", \"HealthCap\": \"abc\", \"MinHealth\": \"NaN\"}"), new ExtraInfo());
        assertEquals("1", cfg.getAmount());
        assertEquals("", cfg.getHealthCap());
        assertEquals("", cfg.getMinHealth());
    }

    @Test
    void amountAcceptsHpOrPercentage() {
        RegenConfig cfg = new RegenConfig();
        assertEquals(1f, cfg.getEffectiveAmount(200));
        cfg.setAmount("2%");
        assertEquals(4f, cfg.getEffectiveAmount(200));
        assertThrows(IllegalArgumentException.class, () -> cfg.setAmount("none"));
    }

    @Test
    void migratesLegacyNumericAmount() {
        RegenConfig cfg = RegenConfig.CODEC.decode(BsonDocument.parse("{\"AmountHP\": 2.5}"), new ExtraInfo());
        assertEquals(2.5f, cfg.getEffectiveAmount(100));
        BsonDocument saved = RegenConfig.CODEC.encode(cfg, new ExtraInfo());
        assertEquals("2.5", saved.getString("Amount").getValue());
        assertFalse(saved.containsKey("AmountHP"));
    }
}
