package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

/**
 * Tells operators about an available plugin update when they join.
 */
public class PlayerJoinListener {

    private final VersionChecker versionChecker;

    public PlayerJoinListener(@Nonnull VersionChecker versionChecker) {
        this.versionChecker = versionChecker;
    }

    // Hytale unregisters plugin events on shutdown, so there is no unregister here
    public void register(@Nonnull JavaPlugin plugin) {
        // Global because PlayerReadyEvent is keyed by String and we want every player
        plugin.getEventRegistry().registerGlobal(PlayerReadyEvent.class, this::onPlayerReady);
    }

    private void onPlayerReady(@Nonnull PlayerReadyEvent event) {
        if (!versionChecker.isUpdateAvailable()) {
            return;
        }
        Ref<EntityStore> entity = event.getPlayerRef();
        PlayerRef player = entity.getStore().getComponent(entity, PlayerRef.getComponentType());
        // Operators have the wildcard permission
        if (player != null && player.hasPermission("*")) {
            player.sendMessage(Message.raw(versionChecker.getPlayerMessage()));
        }
    }
}
