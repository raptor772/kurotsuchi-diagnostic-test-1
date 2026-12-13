package com.example.tklevels;

import net.neoforged.neoforge.common.ModConfigSpec;

public class TkConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.IntValue MAX_LEVEL;
    public static final ModConfigSpec.DoubleValue CURVE;
    public static final ModConfigSpec.BooleanValue SCALE_PAST_MAX;
    public static final ModConfigSpec.ConfigValue<String> DAMAGE_ID;
    public static final ModConfigSpec.BooleanValue DEBUG;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Damage scaling for Telekinetic Essence").push("damage");

        ENABLED = b.comment("Turn level-based damage scaling on or off")
                .define("enabled", true);

        MAX_LEVEL = b.comment("The player level at which Telekinetic Essence does 100% of the damage set in its own config.")
                .defineInRange("maxLevel", 60, 1, 10000);

        CURVE = b.comment("Shape of the scaling. 1.0 = linear (level 30 of 60 = 50%). Above 1 = weaker early, stronger late. Below 1 = stronger early.")
                .defineInRange("curve", 1.0, 0.1, 10.0);

        SCALE_PAST_MAX = b.comment("false = damage stops at 100% at maxLevel. true = keeps growing past maxLevel (level 120 of 60 = 200%).")
                .define("scalePastMax", false);

        DAMAGE_ID = b.comment("Damage type id used by the Telekinesis mod. Only change this if a mod update changes it.")
                .define("damageMsgId", "telekinesis");

        DEBUG = b.comment("Log each scaled hit to the game log")
                .define("debug", false);

        b.pop();
        SPEC = b.build();
    }
}
