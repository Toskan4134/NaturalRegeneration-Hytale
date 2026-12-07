package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.codec.ExtraInfo;
import org.bson.BsonDocument;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegenConfigTest {

    private static RegenConfig load(String json) {
        return RegenConfig.CODEC.decode(BsonDocument.parse(json), new ExtraInfo());
    }

    private static BsonDocument save(RegenConfig cfg) {
        return RegenConfig.CODEC.encode(cfg, new ExtraInfo());
    }

    @Test
    void disablingKeywordsClearTheValue() {
        RegenConfig cfg = new RegenConfig();
        for (String off : new String[]{"none", "off", "0", "0%", "0.0", ""}) {
            cfg.setHealthCapMax(off);
            assertEquals("", cfg.getHealthCapMax(), off);
        }
    }

    @Test
    void rejectsInvalidHealthValues() {
        for (String bad : new String[]{"abc", "-5%", "NaN", "Infinity", "1e3", "0x10", "80f", "%"}) {
            assertThrows(IllegalArgumentException.class, () -> new RegenConfig().setHealthCapMax(bad), bad);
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
    void amountAcceptsHpOrPercentage() {
        RegenConfig cfg = new RegenConfig();
        assertEquals(1f, cfg.getEffectiveAmount(200));
        cfg.setAmount("2%");
        assertEquals(4f, cfg.getEffectiveAmount(200));
        assertThrows(IllegalArgumentException.class, () -> cfg.setAmount("none"));
    }

    @Test
    void invalidConfigValuesFallBackToDefaults() {
        RegenConfig cfg = load("{\"Amount\": \"0\", \"HealthCap\": \"abc\", \"MinHealth\": \"NaN\"}");
        assertEquals("1", cfg.getAmount());
        assertEquals("", cfg.getHealthCapMax());
        assertEquals("", cfg.getHealthCapMin());
    }

    @Test
    void readsNestedHealthCap() {
        RegenConfig cfg = load("{\"HealthCap\": {\"Min\": \"30%\", \"Max\": 90}}");
        assertEquals("30%", cfg.getHealthCapMin());
        assertEquals("90", cfg.getHealthCapMax());
    }

    @Test
    void invalidNestedValueKeepsTheOtherOne() {
        RegenConfig cfg = load("{\"HealthCap\": {\"Min\": \"abc\", \"Max\": \"80%\"}}");
        assertEquals("", cfg.getHealthCapMin());
        assertEquals("80%", cfg.getHealthCapMax());
    }

    @Test
    void migratesLegacyNumericAmount() {
        BsonDocument saved = save(load("{\"AmountHP\": 2.5}"));
        assertEquals("2.5", saved.getString("Amount").getValue());
        assertFalse(saved.containsKey("AmountHP"));
    }

    @Test
    void migratesTextHealthCapFrom1_1() {
        RegenConfig cfg = load("{\"HealthCap\": \"80%\"}");
        assertEquals("", cfg.getHealthCapMin());
        assertEquals("80%", cfg.getHealthCapMax());
    }

    @Test
    void migratesMinHealthFrom1_2_0AndWritesNestedCap() {
        BsonDocument saved = save(load("{\"HealthCap\": \"80%\", \"MinHealth\": \"30%\"}"));
        assertEquals(BsonDocument.parse("{\"Min\": \"30%\", \"Max\": \"80%\"}"), saved.getDocument("HealthCap"));
        assertFalse(saved.containsKey("MinHealth"));
    }
}
