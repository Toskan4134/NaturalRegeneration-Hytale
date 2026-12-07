package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;

import javax.annotation.Nonnull;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Passively regenerates player health after a while without taking damage. Configured with /nr.
 */
public class NaturalRegenerationPlugin extends JavaPlugin {

    private static final long UPDATE_CHECK_INTERVAL_HOURS = 12;

    private final Config<RegenConfig> config;
    // Created in setup because a shut down executor cannot be reused if the plugin is reloaded
    private ScheduledExecutorService updateScheduler;

    public NaturalRegenerationPlugin(@Nonnull JavaPluginInit init) {
        super(init);
        this.config = this.withConfig("NaturalRegeneration", RegenConfig.CODEC);
        getLogger().atInfo().log("Starting " + getName() + " v" + version());
    }

    @Override
    protected void setup() {
        // Writes the file with defaults on first run and migrates old keys
        config.save();
        updateScheduler = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "NaturalRegeneration-UpdateChecker");
            thread.setDaemon(true);
            return thread;
        });

        RegenerationTickSystem regeneration = new RegenerationTickSystem(config);
        if (!regeneration.supportsSleep()) {
            getLogger().atWarning().log("Hytale:Beds is not loaded, sleep options will have no effect");
        }
        getEntityStoreRegistry().registerSystem(new DamageListenerSystem());
        getEntityStoreRegistry().registerSystem(regeneration);
        getCommandRegistry().registerCommand(new NaturalRegenerationCommand(config, version()));

        if (config.get().isCheckForUpdates()) {
            startUpdateChecker();
        }
        getLogger().atInfo().log(getName() + " ready, use /nr menu to configure it");
    }

    @Override
    protected void shutdown() {
        updateScheduler.shutdownNow();
        DamageTracker.clearAll();
    }

    private void startUpdateChecker() {
        // One checker for the whole run, so the join notice always sees the latest result
        VersionChecker checker = new VersionChecker(version());
        new PlayerJoinListener(checker).register(this);
        updateScheduler.scheduleAtFixedRate(() -> checkForUpdates(checker), 0, UPDATE_CHECK_INTERVAL_HOURS, TimeUnit.HOURS);
    }

    private void checkForUpdates(VersionChecker checker) {
        // An exception would silently cancel every later scheduled check
        try {
            checker.checkForUpdates();
            if (checker.isUpdateAvailable()) {
                getLogger().atWarning().log(checker.getConsoleMessage());
            }
        } catch (RuntimeException e) {
            getLogger().atWarning().log("Failed to check for updates: " + e.getMessage());
        }
    }

    private String version() {
        return getManifest().getVersion().toString();
    }
}
