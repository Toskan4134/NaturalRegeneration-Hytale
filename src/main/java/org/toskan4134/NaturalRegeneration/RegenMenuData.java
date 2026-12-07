package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.ui.builder.EventData;

/**
 * Values the menu sends back to the server. Keys starting with '@' are read from UI elements.
 */
public class RegenMenuData {

    static final String SAVE = "Save";
    static final String RESET = "Reset";
    static final String CANCEL = "Cancel";
    static final String TOGGLE = "Toggle";

    public static final BuilderCodec<RegenMenuData> CODEC = BuilderCodec.builder(RegenMenuData.class, RegenMenuData::new)
            .append(new KeyedCodec<>("Action", Codec.STRING), (d, v, i) -> d.action = v, (d, i) -> d.action).add()
            .append(new KeyedCodec<>("@Enabled", Codec.BOOLEAN), (d, v, i) -> d.enabled = v, (d, i) -> d.enabled).add()
            .append(new KeyedCodec<>("@Delay", Codec.DOUBLE), (d, v, i) -> d.delay = v, (d, i) -> d.delay).add()
            .append(new KeyedCodec<>("@Interval", Codec.DOUBLE), (d, v, i) -> d.interval = v, (d, i) -> d.interval).add()
            .append(new KeyedCodec<>("@Amount", Codec.DOUBLE), (d, v, i) -> d.amount = v, (d, i) -> d.amount).add()
            .append(new KeyedCodec<>("@AmountUnit", Codec.STRING), (d, v, i) -> d.amountUnit = v, (d, i) -> d.amountUnit).add()
            .append(new KeyedCodec<>("@MinUse", Codec.BOOLEAN), (d, v, i) -> d.minUse = v, (d, i) -> d.minUse).add()
            .append(new KeyedCodec<>("@Min", Codec.DOUBLE), (d, v, i) -> d.min = v, (d, i) -> d.min).add()
            .append(new KeyedCodec<>("@MinUnit", Codec.STRING), (d, v, i) -> d.minUnit = v, (d, i) -> d.minUnit).add()
            .append(new KeyedCodec<>("@MaxUse", Codec.BOOLEAN), (d, v, i) -> d.maxUse = v, (d, i) -> d.maxUse).add()
            .append(new KeyedCodec<>("@Max", Codec.DOUBLE), (d, v, i) -> d.max = v, (d, i) -> d.max).add()
            .append(new KeyedCodec<>("@MaxUnit", Codec.STRING), (d, v, i) -> d.maxUnit = v, (d, i) -> d.maxUnit).add()
            .append(new KeyedCodec<>("@SleepMultiplier", Codec.DOUBLE), (d, v, i) -> d.sleepMultiplier = v, (d, i) -> d.sleepMultiplier).add()
            .append(new KeyedCodec<>("@SleepSkipsDelay", Codec.BOOLEAN), (d, v, i) -> d.sleepSkipsDelay = v, (d, i) -> d.sleepSkipsDelay).add()
            .append(new KeyedCodec<>("@CheckForUpdates", Codec.BOOLEAN), (d, v, i) -> d.checkForUpdates = v, (d, i) -> d.checkForUpdates).add()
            .build();

    String action = "";
    boolean enabled;
    double delay;
    double interval;
    double amount;
    String amountUnit = "HP";
    boolean minUse;
    double min;
    String minUnit = "HP";
    boolean maxUse;
    double max;
    String maxUnit = "HP";
    double sleepMultiplier;
    boolean sleepSkipsDelay;
    boolean checkForUpdates;

    /** Sends every form field so the server can validate and save them together. */
    static EventData saveEvent() {
        return toggleEvent(SAVE)
                .append("@Delay", "#Delay #Input.Value")
                .append("@Interval", "#Interval #Input.Value")
                .append("@Amount", "#Amount #Input.Value")
                .append("@AmountUnit", "#Amount #Unit.Value")
                .append("@Min", "#Min #Input.Value")
                .append("@MinUnit", "#Min #Unit.Value")
                .append("@Max", "#Max #Input.Value")
                .append("@MaxUnit", "#Max #Unit.Value")
                .append("@SleepMultiplier", "#SleepMultiplier #Input.Value")
                .append("@SleepSkipsDelay", "#SleepSkipsDelay #CheckBox.Value")
                .append("@CheckForUpdates", "#CheckForUpdates #CheckBox.Value");
    }

    /** The checkboxes that show or hide other parts of the form. */
    static EventData toggleEvent(String action) {
        return EventData.of("Action", action)
                .append("@Enabled", "#Enabled #CheckBox.Value")
                .append("@MinUse", "#Min #Use.Value")
                .append("@MaxUse", "#Max #Use.Value");
    }
}
