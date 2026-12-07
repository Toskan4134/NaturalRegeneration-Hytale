package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.builtin.beds.BedsPlugin;
import com.hypixel.hytale.builtin.beds.sleep.components.PlayerSleep;
import com.hypixel.hytale.builtin.beds.sleep.components.PlayerSomnolence;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatValue;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.Config;

import javax.annotation.Nonnull;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Passively regenerates player health once enough time has passed since the last damage.
 */
public class RegenerationTickSystem extends EntityTickingSystem<EntityStore> {

    private final Config<RegenConfig> config;
    // Weak keys drop players that leave; synchronized because each world ticks on its own thread
    private final Map<Ref<EntityStore>, Float> timeAccumulators = Collections.synchronizedMap(new WeakHashMap<>());
    // Hytale:Beds is optional: without it nobody is ever considered asleep
    private final Optional<ComponentType<EntityStore, PlayerSomnolence>> somnolenceType = findSomnolenceType();

    public RegenerationTickSystem(Config<RegenConfig> config) {
        this.config = config;
    }

    @Nonnull
    @Override
    public Query<EntityStore> getQuery() {
        return Query.and(PlayerRef.getComponentType(), EntityStatMap.getComponentType());
    }

    @Override
    public boolean isParallel(int archetypeChunkSize, int taskCount) {
        return false;
    }

    @Override
    public void tick(float dt,
                     int entityIndex,
                     @Nonnull ArchetypeChunk<EntityStore> chunk,
                     @Nonnull Store<EntityStore> store,
                     @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        RegenConfig cfg = config.get();
        Ref<EntityStore> entity = chunk.getReferenceTo(entityIndex);
        if (!cfg.isEnabled() || !intervalElapsed(entity, dt, cfg.getIntervalSeconds())) {
            return;
        }
        boolean sleeping = isSleeping(chunk, entityIndex);
        UUID player = chunk.getComponent(entityIndex, PlayerRef.getComponentType()).getUuid();
        boolean skipDelay = sleeping && cfg.isSleepSkipsDelay();
        if (!skipDelay && !DamageTracker.canRegenerate(player, System.currentTimeMillis(), cfg.getDelayMs())) {
            return;
        }

        // Negative until the Health stat asset is resolved
        int healthIndex = DefaultEntityStatTypes.getHealth();
        if (healthIndex < 0) {
            return;
        }
        EntityStatMap statMap = chunk.getComponent(entityIndex, EntityStatMap.getComponentType());
        EntityStatValue health = statMap.get(healthIndex);
        if (health == null) {
            return;
        }

        float amount = cfg.getEffectiveAmount(health.getMax()) * (sleeping ? cfg.getSleepMultiplier() : 1f);
        float heal = healAmount(health.get(), health.getMax(), amount, cfg);
        if (heal > 0) {
            statMap.addStatValue(healthIndex, heal);
        }
    }

    static float healAmount(float current, float max, float amount, RegenConfig cfg) {
        if (current < cfg.getEffectiveHealthCapMin(max)) {
            return 0;
        }
        return Math.max(0, Math.min(amount, cfg.getEffectiveHealthCapMax(max) - current));
    }

    private boolean intervalElapsed(Ref<EntityStore> entity, float dt, float interval) {
        float accumulated = timeAccumulators.getOrDefault(entity, 0f) + dt;
        boolean elapsed = accumulated >= interval;
        // Keep the excess so ticks do not drift
        timeAccumulators.put(entity, elapsed ? accumulated - interval : accumulated);
        return elapsed;
    }

    public boolean supportsSleep() {
        return somnolenceType.isPresent();
    }

    private boolean isSleeping(ArchetypeChunk<EntityStore> chunk, int entityIndex) {
        return somnolenceType
                .map(type -> chunk.getComponent(entityIndex, type))
                .map(somnolence -> !(somnolence.getSleepState() instanceof PlayerSleep.FullyAwake))
                .orElse(false);
    }

    // BedsPlugin.get() is null when the plugin is missing; the type is null when it never set up
    private static Optional<ComponentType<EntityStore, PlayerSomnolence>> findSomnolenceType() {
        return Optional.ofNullable(BedsPlugin.get()).map(BedsPlugin::getPlayerSomnolenceComponentType);
    }
}
