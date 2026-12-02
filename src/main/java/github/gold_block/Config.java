package github.gold_block;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue TWILIGHT_LOOTR_ENABLED = BUILDER
            .define("twilight_lootr_enabled", true);
    public static final ModConfigSpec.BooleanValue FIX_WEATHER_COMMAND = BUILDER
            .define("fix_weather_command", true);
    public static final ModConfigSpec.BooleanValue PHANTOM_KNIGHT_TOOLS = BUILDER
            .define("phantom_knight_tools", true);
    public static final ModConfigSpec.BooleanValue SCEPTER_RETEXURE = BUILDER
            .define("scepter_retexture", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
    }
}
