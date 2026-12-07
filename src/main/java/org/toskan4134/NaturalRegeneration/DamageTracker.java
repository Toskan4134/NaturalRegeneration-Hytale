package org.toskan4134.NaturalRegeneration;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks when each player last received damage.
 * Keyed by player UUID because entity refs change when a player switches worlds.
 */
public final class DamageTracker {

    private static final Map<UUID, Long> lastDamageTime = new ConcurrentHashMap<>();
    private static final long MAX_RECORD_AGE_MS = 600_000L;
    private static final long CLEANUP_INTERVAL_MS = 60_000L;
    private static volatile long lastCleanupTime = 0L;

    private DamageTracker() {
    }

    public static void onDamageReceived(UUID player) {
        long now = System.currentTimeMillis();
        lastDamageTime.put(player, now);
        cleanupIfNeeded(now);
    }

    public static boolean canRegenerate(UUID player, long currentTimeMs, long delayMs) {
        Long lastDamage = lastDamageTime.get(player);
        return lastDamage == null || currentTimeMs - lastDamage >= delayMs;
    }

    public static void clearAll() {
        lastDamageTime.clear();
    }

    // Entries older than any sane delay are useless, dropping them keeps the map small
    private static void cleanupIfNeeded(long now) {
        if (now - lastCleanupTime < CLEANUP_INTERVAL_MS) {
            return;
        }
        lastCleanupTime = now;
        lastDamageTime.values().removeIf(time -> now - time > MAX_RECORD_AGE_MS);
    }
}
