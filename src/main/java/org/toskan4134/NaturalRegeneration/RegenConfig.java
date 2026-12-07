package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.logger.HytaleLogger;

import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Plugin configuration, serialized to JSON with Hytale's codec system.
 */
public class RegenConfig {

    // Plain decimals only, so values like "NaN", "1e3" or "0x10" are rejected
    private static final Pattern HEALTH_VALUE = Pattern.compile("(\\d+(?:\\.\\d+)?)(%?)");

    public static final BuilderCodec<RegenConfig> CODEC = BuilderCodec.builder(RegenConfig.class, RegenConfig::new)
            .append(new KeyedCodec<>("Enabled", Codec.BOOLEAN),
                    (config, value, info) -> config.enabled = value,
                    (config, info) -> config.enabled)
            .add()
            .append(new KeyedCodec<>("DelaySeconds", Codec.FLOAT),
                    (config, value, info) -> config.setDelaySeconds(value),
                    (config, info) -> config.delaySeconds)
            .add()
            // Legacy numeric key from 1.1.x: read once, never written back (null getter omits it)
            .append(new KeyedCodec<>("AmountHP", Codec.FLOAT),
                    (config, value, info) -> config.amount = String.valueOf(Math.max(0.1f, value)),
                    (config, info) -> null)
            .add()
            .append(new KeyedCodec<>("Amount", Codec.STRING),
                    (config, value, info) -> loadOrKeepDefault("Amount", value, config::setAmount),
                    (config, info) -> config.amount)
            .add()
            .append(new KeyedCodec<>("IntervalSeconds", Codec.FLOAT),
                    (config, value, info) -> config.setIntervalSeconds(value),
                    (config, info) -> config.intervalSeconds)
            .add()
            .append(new KeyedCodec<>("HealthCap", Codec.STRING),
                    (config, value, info) -> loadOrKeepDefault("HealthCap", value, config::setHealthCap),
                    (config, info) -> config.healthCap)
            .add()
            .append(new KeyedCodec<>("MinHealth", Codec.STRING),
                    (config, value, info) -> loadOrKeepDefault("MinHealth", value, config::setMinHealth),
                    (config, info) -> config.minHealth)
            .add()
            .append(new KeyedCodec<>("SleepMultiplier", Codec.FLOAT),
                    (config, value, info) -> config.setSleepMultiplier(value),
                    (config, info) -> config.sleepMultiplier)
            .add()
            .append(new KeyedCodec<>("SleepSkipsDelay", Codec.BOOLEAN),
                    (config, value, info) -> config.sleepSkipsDelay = value,
                    (config, info) -> config.sleepSkipsDelay)
            .add()
            .append(new KeyedCodec<>("CheckForUpdates", Codec.BOOLEAN),
                    (config, value, info) -> config.checkForUpdates = value,
                    (config, info) -> config.checkForUpdates)
            .add()
            .build();

    private boolean enabled = true;
    private float delaySeconds = 10.0f;
    private float intervalSeconds = 1.0f;
    // Health values are "80" (absolute HP) or "80%" (percentage of max health); "" means off
    private String amount = "1";
    private String healthCap = "";
    private String minHealth = "";
    private float sleepMultiplier = 2.0f;
    private boolean sleepSkipsDelay = true;
    private boolean checkForUpdates = true;

    public boolean isEnabled() {
        return enabled;
    }

    public float getDelaySeconds() {
        return delaySeconds;
    }

    public long getDelayMs() {
        return (long) (delaySeconds * 1000);
    }

    public float getIntervalSeconds() {
        return intervalSeconds;
    }

    public String getAmount() {
        return amount;
    }

    public String getHealthCap() {
        return healthCap;
    }

    public String getMinHealth() {
        return minHealth;
    }

    public float getSleepMultiplier() {
        return sleepMultiplier;
    }

    public boolean isSleepSkipsDelay() {
        return sleepSkipsDelay;
    }

    public boolean isCheckForUpdates() {
        return checkForUpdates;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setDelaySeconds(float delaySeconds) {
        this.delaySeconds = Math.max(0, delaySeconds);
    }

    public void setIntervalSeconds(float intervalSeconds) {
        this.intervalSeconds = Math.max(0.1f, intervalSeconds);
    }

    public void setAmount(String amount) {
        String normalized = normalizeHealthValue(amount);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Amount must be positive: " + amount);
        }
        this.amount = normalized;
    }

    public void setHealthCap(String healthCap) {
        this.healthCap = normalizeHealthValue(healthCap);
    }

    public void setMinHealth(String minHealth) {
        this.minHealth = normalizeHealthValue(minHealth);
    }

    public void setSleepMultiplier(float sleepMultiplier) {
        this.sleepMultiplier = Math.max(0, sleepMultiplier);
    }

    public void setSleepSkipsDelay(boolean sleepSkipsDelay) {
        this.sleepSkipsDelay = sleepSkipsDelay;
    }

    public void setCheckForUpdates(boolean checkForUpdates) {
        this.checkForUpdates = checkForUpdates;
    }

    public void toggle() {
        this.enabled = !this.enabled;
    }

    public float getEffectiveAmount(float maxHealth) {
        return resolveHealthValue(amount, maxHealth, 0);
    }

    public float getEffectiveHealthCap(float maxHealth) {
        return Math.min(resolveHealthValue(healthCap, maxHealth, maxHealth), maxHealth);
    }

    public float getEffectiveMinHealth(float maxHealth) {
        return resolveHealthValue(minHealth, maxHealth, 0);
    }

    /** "", "none", "off" and any zero disable the value; throws IllegalArgumentException if invalid. */
    public static String normalizeHealthValue(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty() || trimmed.equalsIgnoreCase("none") || trimmed.equalsIgnoreCase("off")) {
            return "";
        }
        return parseNumber(trimmed) == 0 ? "" : trimmed;
    }

    // Mixed units (HP vs %) depend on each player's max health, so only like-for-like is comparable
    public static boolean isMinAboveMax(String min, String max) {
        boolean sameUnit = min.endsWith("%") == max.endsWith("%");
        return !min.isEmpty() && !max.isEmpty() && sameUnit && parseNumber(min) > parseNumber(max);
    }

    static float resolveHealthValue(String value, float maxHealth, float whenUnset) {
        if (value.isEmpty()) {
            return whenUnset;
        }
        float number = parseNumber(value);
        return value.endsWith("%") ? number * maxHealth / 100f : number;
    }

    static float parseNumber(String value) {
        Matcher matcher = HEALTH_VALUE.matcher(value);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid health value: " + value);
        }
        return Float.parseFloat(matcher.group(1));
    }

    // A bad hand-edited value must not stop the whole plugin from loading
    private static void loadOrKeepDefault(String key, String value, Consumer<String> setter) {
        try {
            setter.accept(value);
        } catch (IllegalArgumentException e) {
            HytaleLogger.forEnclosingClass().atWarning().log("Invalid " + key + " '" + value + "' in config, using default");
        }
    }
}
