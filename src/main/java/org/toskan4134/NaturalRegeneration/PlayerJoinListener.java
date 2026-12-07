package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.event.EventRegistration;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;

import javax.annotation.Nonnull;

/**
 * Tells operators about an available plugin update when they join.
 */
public class PlayerJoinListener {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private final VersionChecker versionChecker;
    private EventRegistration<?, ?> registration;

    public PlayerJoinListener(@Nonnull VersionChecker versionChecker) {
        this.versionChecker = versionChecker;
    }

    public void register(@Nonnull JavaPlugin plugin) {
        // Global because PlayerReadyEvent is keyed by String and we want every player
        registration = plugin.getEventRegistry().registerGlobal(
                PlayerReadyEvent.class,
                this::onPlayerReady
        );
        LOGGER.atInfo().log("Registered player join listener for update notifications");
    }

    public void unregister() {
        if (registration != null) {
            registration.unregister();
            registration = null;
        }
    }

    private void onPlayerReady(@Nonnull PlayerReadyEvent event) {
        Ref<EntityStore> entity = event.getPlayerRef();
        PlayerRef player = entity.getStore().getComponent(entity, PlayerRef.getComponentType());

        // Operators have the wildcard permission
        if (player == null || !player.hasPermission("*")) {
            return;
        }

        if (!versionChecker.isUpdateAvailable()) {
            return;
        }

        String message = versionChecker.getPlayerMessage();
        if (message != null) {
            player.sendMessage(Message.raw(message));
            LOGGER.atInfo().log("Notified operator " + player.getUsername() + " about available update");
        }
    }
}
