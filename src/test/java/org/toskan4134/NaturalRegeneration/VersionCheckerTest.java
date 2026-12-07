package org.toskan4134.NaturalRegeneration;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VersionCheckerTest {

    @Test
    void comparesVersionsNumerically() {
        assertTrue(VersionChecker.isNewerVersion("1.2.1", "1.2.0"));
        assertTrue(VersionChecker.isNewerVersion("1.10.0", "1.9.9"));
        assertTrue(VersionChecker.isNewerVersion("v2.0", "1.9.9"));
        assertFalse(VersionChecker.isNewerVersion("1.2.0", "1.2.0"));
        assertFalse(VersionChecker.isNewerVersion("1.1.1", "1.2.0"));
        assertFalse(VersionChecker.isNewerVersion("", "1.2.0"));
    }

    @Test
    void extractsVersionFromApiResponses() {
        Pattern tag = Pattern.compile("\"tag_name\"\\s*:\\s*\"v?([^\"]+)\"");
        assertEquals(Optional.of("1.2.1"), VersionChecker.findVersion("{\"tag_name\": \"v1.2.1\"}", tag));
        Pattern fileName = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");
        assertEquals(Optional.of("1.2.1"), VersionChecker.findVersion("{\"name\": \"NaturalRegeneration-1.2.1.jar\"}", fileName));
        assertEquals(Optional.empty(), VersionChecker.findVersion("{}", tag));
    }
}
