package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.Config;

import javax.annotation.Nonnull;
import java.math.BigDecimal;

/**
 * In-game settings menu opened with /nr menu.
 */
public class RegenMenuPage extends InteractiveCustomUIPage<RegenMenuData> {

    private static final String LAYOUT = "Pages/Toskan4134_NaturalRegeneration/Menu.ui";
    private static final String PERCENT = "%";
    private static final String HP = "HP";
    // Shown when a limit is switched on for the first time
    private static final String SUGGESTED_MIN = "30%";
    private static final String SUGGESTED_MAX = "80%";

    // Must match Hytale's Common.ui: default label, gray caption, input text and dropdown label colors
    private static final String LABEL_COLOR = "#96a9be";
    private static final String CAPTION_COLOR = "#878e9c";
    private static final String INPUT_COLOR = "#ffffff";
    private static final String DROPDOWN_COLOR = "#96a9be";
    private static final String MUTED_COLOR = "#4b5566";
    private static final String[] LABELS = {
            "#RegenerationTitle", "#HealthCapTitle", "#SleepTitle", "#GeneralTitle",
            "#Delay #Label", "#Interval #Label", "#Amount #Label", "#Min #Label", "#Max #Label",
            "#SleepMultiplier #Label", "#SleepMultiplier #Suffix", "#SleepSkipsDelay #Label", "#CheckForUpdates #Label"
    };
    private static final String[] CAPTIONS = {"#Delay #Suffix", "#Interval #Suffix", "#Hint"};
    private static final String[] INPUTS = {
            "#Delay #Input", "#Interval #Input", "#Amount #Input", "#Min #Input", "#Max #Input", "#SleepMultiplier #Input"
    };
    private static final String[] DROPDOWNS = {"#Amount #Unit", "#Min #Unit", "#Max #Unit"};

    private final Config<RegenConfig> config;
    private final String version;

    public RegenMenuPage(@Nonnull PlayerRef playerRef, Config<RegenConfig> config, String version) {
        super(playerRef, CustomPageLifetime.CanDismiss, RegenMenuData.CODEC);
        this.config = config;
        this.version = version;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder cmd,
                      @Nonnull UIEventBuilder events, @Nonnull Store<EntityStore> store) {
        cmd.append(LAYOUT);
        cmd.set("#Version.Text", "Version " + version);
        writeForm(cmd, config.get());

        events.addEventBinding(CustomUIEventBindingType.Activating, "#SaveButton", RegenMenuData.saveEvent());
        events.addEventBinding(CustomUIEventBindingType.Activating, "#ResetButton", EventData.of("Action", RegenMenuData.RESET));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#CancelButton", EventData.of("Action", RegenMenuData.CANCEL));
        EventData toggle = RegenMenuData.toggleEvent(RegenMenuData.TOGGLE);
        events.addEventBinding(CustomUIEventBindingType.ValueChanged, "#Enabled #CheckBox", toggle, false);
        events.addEventBinding(CustomUIEventBindingType.ValueChanged, "#Min #Use", toggle, false);
        events.addEventBinding(CustomUIEventBindingType.ValueChanged, "#Max #Use", toggle, false);
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull RegenMenuData data) {
        // Closing discards the form, so there is nothing to send back
        if (RegenMenuData.CANCEL.equals(data.action)) {
            close();
            return;
        }
        UICommandBuilder cmd = new UICommandBuilder();
        switch (data.action) {
            case RegenMenuData.SAVE -> save(cmd, data);
            case RegenMenuData.RESET -> {
                writeForm(cmd, new RegenConfig());
                hideFeedback(cmd);
            }
            case RegenMenuData.TOGGLE -> {
                setSettingsMuted(cmd, !data.enabled);
                setLimitVisible(cmd, "#Min", data.minUse);
                setLimitVisible(cmd, "#Max", data.maxUse);
            }
            default -> {
            }
        }
        sendUpdate(cmd);
    }

    private void save(UICommandBuilder cmd, RegenMenuData data) {
        String amount = toHealthValue(data.amount, data.amountUnit);
        String min = data.minUse ? toHealthValue(data.min, data.minUnit) : "";
        String max = data.maxUse ? toHealthValue(data.max, data.maxUnit) : "";
        try {
            validate(amount, min, max);
        } catch (IllegalArgumentException e) {
            showError(cmd, e.getMessage());
            return;
        }

        RegenConfig cfg = config.get();
        cfg.setEnabled(data.enabled);
        cfg.setDelaySeconds((float) data.delay);
        cfg.setIntervalSeconds((float) data.interval);
        cfg.setAmount(amount);
        cfg.setHealthCapMin(min);
        cfg.setHealthCapMax(max);
        cfg.setSleepMultiplier((float) data.sleepMultiplier);
        cfg.setSleepSkipsDelay(data.sleepSkipsDelay);
        cfg.setCheckForUpdates(data.checkForUpdates);
        config.save();

        // Rewrite the form so clamped or disabled values show what was actually stored
        writeForm(cmd, cfg);
        cmd.set("#Saved.Visible", true);
        cmd.set("#Error.Visible", false);
    }

    /** Throws IllegalArgumentException with a message fit for the player. */
    static void validate(String amount, String min, String max) {
        String normalizedAmount;
        try {
            normalizedAmount = RegenConfig.normalizeHealthValue(amount);
            RegenConfig.normalizeHealthValue(min);
            RegenConfig.normalizeHealthValue(max);
        } catch (IllegalArgumentException e) {
            // The number fields only allow numbers, so the only invalid input left is a negative one
            throw new IllegalArgumentException("Values cannot be negative", e);
        }
        if (normalizedAmount.isEmpty()) {
            throw new IllegalArgumentException("Heal amount must be above 0");
        }
        if (RegenConfig.isMinAboveMax(min, max)) {
            throw new IllegalArgumentException("Minimum (" + min + ") cannot be above maximum (" + max + ")");
        }
    }

    static String toHealthValue(double number, String unit) {
        String plain = BigDecimal.valueOf(number).stripTrailingZeros().toPlainString();
        return PERCENT.equals(unit) ? plain + PERCENT : plain;
    }

    private static void writeForm(UICommandBuilder cmd, RegenConfig cfg) {
        cmd.set("#Enabled #CheckBox.Value", cfg.isEnabled());
        setSettingsMuted(cmd, !cfg.isEnabled());
        cmd.set("#Delay #Input.Value", (double) cfg.getDelaySeconds());
        cmd.set("#Interval #Input.Value", (double) cfg.getIntervalSeconds());
        writeHealthValue(cmd, "#Amount", cfg.getAmount());
        writeLimit(cmd, "#Min", cfg.getHealthCapMin(), SUGGESTED_MIN);
        writeLimit(cmd, "#Max", cfg.getHealthCapMax(), SUGGESTED_MAX);
        cmd.set("#SleepMultiplier #Input.Value", (double) cfg.getSleepMultiplier());
        cmd.set("#SleepSkipsDelay #CheckBox.Value", cfg.isSleepSkipsDelay());
        cmd.set("#CheckForUpdates #CheckBox.Value", cfg.isCheckForUpdates());
    }

    private static void writeLimit(UICommandBuilder cmd, String row, String value, String suggested) {
        boolean used = !value.isEmpty();
        writeHealthValue(cmd, row, used ? value : suggested);
        cmd.set(row + " #Use.Value", used);
        setLimitVisible(cmd, row, used);
    }

    private static void writeHealthValue(UICommandBuilder cmd, String row, String value) {
        cmd.set(row + " #Input.Value", (double) RegenConfig.parseNumber(value));
        cmd.set(row + " #Unit.Value", value.endsWith(PERCENT) ? PERCENT : HP);
    }

    // Muted text instead of Disabled: Hytale only uses Disabled on buttons, and settings stay editable
    private static void setSettingsMuted(UICommandBuilder cmd, boolean muted) {
        cmd.set("#OffNotice.Visible", muted);
        paint(cmd, LABELS, ".Style.TextColor", muted ? MUTED_COLOR : LABEL_COLOR);
        paint(cmd, CAPTIONS, ".Style.TextColor", muted ? MUTED_COLOR : CAPTION_COLOR);
        paint(cmd, INPUTS, ".Style.TextColor", muted ? MUTED_COLOR : INPUT_COLOR);
        paint(cmd, DROPDOWNS, ".Style.LabelStyle.TextColor", muted ? MUTED_COLOR : DROPDOWN_COLOR);
    }

    private static void paint(UICommandBuilder cmd, String[] selectors, String property, String color) {
        for (String selector : selectors) {
            cmd.set(selector + property, color);
        }
    }

    private static void setLimitVisible(UICommandBuilder cmd, String row, boolean visible) {
        cmd.set(row + " #Input.Visible", visible);
        cmd.set(row + " #Unit.Visible", visible);
    }

    private static void showError(UICommandBuilder cmd, String message) {
        cmd.set("#Error.Text", message);
        cmd.set("#Error.Visible", true);
        cmd.set("#Saved.Visible", false);
    }

    private static void hideFeedback(UICommandBuilder cmd) {
        cmd.set("#Error.Visible", false);
        cmd.set("#Saved.Visible", false);
    }
}
