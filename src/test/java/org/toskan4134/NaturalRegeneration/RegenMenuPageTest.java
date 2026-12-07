package org.toskan4134.NaturalRegeneration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegenMenuPageTest {

    @Test
    void formatsFormNumbersAsConfigValues() {
        assertEquals("2", RegenMenuPage.toHealthValue(2.0, "HP"));
        assertEquals("2.5%", RegenMenuPage.toHealthValue(2.5, "%"));
        assertEquals("30%", RegenMenuPage.toHealthValue(30.00, "%"));
    }

    @Test
    void acceptsAValidForm() {
        assertDoesNotThrow(() -> RegenMenuPage.validate("1", "30%", "80%"));
        assertDoesNotThrow(() -> RegenMenuPage.validate("2%", "", ""));
    }

    @Test
    void rejectsInvalidForms() {
        assertEquals("Heal amount must be above 0",
                assertThrows(IllegalArgumentException.class, () -> RegenMenuPage.validate("0", "", "")).getMessage());
        assertEquals("Values cannot be negative",
                assertThrows(IllegalArgumentException.class, () -> RegenMenuPage.validate("1", "-5", "")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> RegenMenuPage.validate("1", "80%", "50%"));
    }
}
