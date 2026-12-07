package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.DefaultArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.Config;

import javax.annotation.Nonnull;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * /nr command collection to configure the plugin in-game.
 * Requires the "naturalregeneration" permission.
 */
public class NaturalRegenerationCommand extends AbstractCommandCollection {

    public NaturalRegenerationCommand(Config<RegenConfig> config, String version) {
        super("naturalregeneration", "Configure the Natural Regeneration plugin");
        this.addAliases("naturalregen", "nr");
        this.requirePermission("naturalregeneration");

        this.addSubCommand(new MenuCommand(config, version));
        this.addSubCommand(new StatusCommand(config, version));
        this.addSubCommand(new ToggleCommand(config));
        this.addSubCommand(new FloatCommand(config, "delay", "Set delay in seconds before regeneration starts",
                RegenConfig::setDelaySeconds, cfg -> "Delay set to " + cfg.getDelaySeconds() + " seconds"));
        this.addSubCommand(new FloatCommand(config, "interval", "Set seconds between regeneration ticks",
                RegenConfig::setIntervalSeconds, cfg -> "Interval set to " + cfg.getIntervalSeconds() + " seconds"));
        this.addSubCommand(new FloatCommand(config, "sleepmultiplier", "Set regeneration multiplier while sleeping (1 disables)",
                RegenConfig::setSleepMultiplier, cfg -> "Sleep multiplier set to x" + cfg.getSleepMultiplier()));
        this.addSubCommand(new SleepSkipsDelayCommand(config));
        this.addSubCommand(new AmountCommand(config));
        this.addSubCommand(new HealthCapCommand(config));
    }

    private static String describe(String healthValue) {
        if (healthValue.isEmpty()) {
            return "None";
        }
        return healthValue.endsWith("%") ? healthValue + " of max health" : healthValue + " HP";
    }

    private static class MenuCommand extends AbstractPlayerCommand {
        private final Config<RegenConfig> config;
        private final String version;

        MenuCommand(Config<RegenConfig> config, String version) {
            super("menu", "Open the settings menu");
            this.config = config;
            this.version = version;
        }

        @Override
        protected void execute(@Nonnull CommandContext ctx, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref,
                               @Nonnull PlayerRef playerRef, @Nonnull World world) {
            Player player = store.getComponent(ref, Player.getComponentType());
            player.getPageManager().openCustomPage(ref, store, new RegenMenuPage(playerRef, config, version));
        }
    }

    private static class StatusCommand extends CommandBase {
        private final Config<RegenConfig> config;
        private final String version;

        StatusCommand(Config<RegenConfig> config, String version) {
            super("status", "Show current configuration");
            this.config = config;
            this.version = version;
        }

        @Override
        protected void executeSync(@Nonnull CommandContext ctx) {
            RegenConfig cfg = config.get();
            ctx.sendMessage(Message.raw("=== Natural Regeneration v" + version + " ===\n\n"
                    + "Status: " + (cfg.isEnabled() ? "ENABLED" : "DISABLED") + "\n"
                    + "Delay: " + cfg.getDelaySeconds() + " sec\n"
                    + "Amount: " + describe(cfg.getAmount()) + "\n"
                    + "Interval: " + cfg.getIntervalSeconds() + " sec\n"
                    + "Health Cap: " + describe(cfg.getHealthCap()) + "\n"
                    + "Min Health: " + describe(cfg.getMinHealth()) + "\n"
                    + "Sleep Multiplier: x" + cfg.getSleepMultiplier() + "\n"
                    + "Sleep Skips Delay: " + (cfg.isSleepSkipsDelay() ? "YES" : "NO")));
        }
    }

    private static class ToggleCommand extends CommandBase {
        private final Config<RegenConfig> config;

        ToggleCommand(Config<RegenConfig> config) {
            super("toggle", "Toggle regeneration on/off");
            this.config = config;
        }

        @Override
        protected void executeSync(@Nonnull CommandContext ctx) {
            RegenConfig cfg = config.get();
            cfg.toggle();
            config.save();
            ctx.sendMessage(Message.raw("Regeneration: " + (cfg.isEnabled() ? "ENABLED" : "DISABLED")));
        }
    }

    private static class FloatCommand extends CommandBase {
        private final Config<RegenConfig> config;
        private final RequiredArg<Float> valueArg;
        private final BiConsumer<RegenConfig, Float> setter;
        private final Function<RegenConfig, String> feedback;

        FloatCommand(Config<RegenConfig> config, String name, String description,
                     BiConsumer<RegenConfig, Float> setter, Function<RegenConfig, String> feedback) {
            super(name, description);
            this.config = config;
            this.valueArg = this.withRequiredArg("value", description, ArgTypes.FLOAT);
            this.setter = setter;
            this.feedback = feedback;
        }

        @Override
        protected void executeSync(@Nonnull CommandContext ctx) {
            setter.accept(config.get(), ctx.get(valueArg));
            config.save();
            ctx.sendMessage(Message.raw(feedback.apply(config.get())));
        }
    }

    private static class SleepSkipsDelayCommand extends CommandBase {
        private final Config<RegenConfig> config;
        private final RequiredArg<Boolean> valueArg;

        SleepSkipsDelayCommand(Config<RegenConfig> config) {
            super("sleepskipdelay", "Regenerate in bed without waiting for the damage delay");
            this.config = config;
            this.valueArg = this.withRequiredArg("value", "true or false", ArgTypes.BOOLEAN);
        }

        @Override
        protected void executeSync(@Nonnull CommandContext ctx) {
            config.get().setSleepSkipsDelay(ctx.get(valueArg));
            config.save();
            ctx.sendMessage(Message.raw("Sleep skips delay: " + (config.get().isSleepSkipsDelay() ? "YES" : "NO")));
        }
    }

    private static class AmountCommand extends CommandBase {
        private final Config<RegenConfig> config;
        private final RequiredArg<String> valueArg;

        AmountCommand(Config<RegenConfig> config) {
            super("amount", "Set health regenerated per interval ('2' HP or '2%' of max health)");
            this.config = config;
            this.valueArg = this.withRequiredArg("value", "HP ('2') or percentage of max health ('2%')", ArgTypes.STRING);
        }

        @Override
        protected void executeSync(@Nonnull CommandContext ctx) {
            try {
                config.get().setAmount(ctx.get(valueArg));
            } catch (IllegalArgumentException e) {
                ctx.sendMessage(Message.raw("Invalid value. Use a positive number ('2') or a percentage ('2%')"));
                return;
            }
            config.save();
            ctx.sendMessage(Message.raw("Amount set to " + describe(config.get().getAmount()) + " per interval"));
        }
    }

    // Both limits are optional so either can be changed alone: /nr healthcap --min=30% --max=80%
    private static class HealthCapCommand extends CommandBase {
        // DefaultArg instead of OptionalArg so the usage line reads [--min=current] instead of [--min=?]
        private static final String KEEP = "current";

        private final Config<RegenConfig> config;
        private final DefaultArg<String> minArg;
        private final DefaultArg<String> maxArg;

        HealthCapCommand(Config<RegenConfig> config) {
            super("healthcap", "Set the health limits for regeneration (--min=30% --max=80%, 'none' disables)");
            this.config = config;
            this.minArg = this.withDefaultArg("min", "Only regenerate above this health ('30', '30%' or 'none')", ArgTypes.STRING, KEEP, KEEP);
            this.maxArg = this.withDefaultArg("max", "Stop regenerating at this health ('80', '80%' or 'none')", ArgTypes.STRING, KEEP, KEEP);
        }

        @Override
        protected void executeSync(@Nonnull CommandContext ctx) {
            RegenConfig cfg = config.get();
            String min;
            String max;
            try {
                // Validate both before applying so an invalid value changes nothing
                min = resolve(ctx.get(minArg), cfg.getMinHealth());
                max = resolve(ctx.get(maxArg), cfg.getHealthCap());
            } catch (IllegalArgumentException e) {
                ctx.sendMessage(Message.raw("Invalid value. Use a positive number ('80'), a percentage ('80%') or 'none'"));
                return;
            }
            if (RegenConfig.isMinAboveMax(min, max)) {
                ctx.sendMessage(Message.raw("Min (" + min + ") cannot be above max (" + max + ")"));
                return;
            }
            cfg.setMinHealth(min);
            cfg.setHealthCap(max);
            config.save();
            ctx.sendMessage(Message.raw("Health cap: min " + describe(cfg.getMinHealth()) + ", max " + describe(cfg.getHealthCap())));
        }

        private static String resolve(String input, String current) {
            return input.equalsIgnoreCase(KEEP) ? current : RegenConfig.normalizeHealthValue(input);
        }
    }
}
