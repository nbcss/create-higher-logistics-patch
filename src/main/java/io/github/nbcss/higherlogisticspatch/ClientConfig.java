package io.github.nbcss.higherlogisticspatch;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Per-patch toggles of client-only patches ({@code config/createhigherlogisticspatch-client.toml}). */
public final class ClientConfig {

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue FAST_INGREDIENT_RESOLVE;
    private static final ModConfigSpec.BooleanValue MAX_CRAFTABLE_OVERFLOW;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.translation(ServerConfig.KEY + "patches").push("patches");
        FAST_INGREDIENT_RESOLVE = builder
                .comment("The Stock Keeper resolves recipe ingredient amounts in batches, fixing a freeze with huge or",
                        "infinite stock.")
                .translation(ServerConfig.KEY + "fast_ingredient_resolve")
                .define("fastIngredientResolve", true);
        MAX_CRAFTABLE_OVERFLOW = builder
                .comment("The Stock Keeper's craftable amount saturates instead of overflowing to a negative number with",
                        "huge or infinite stock.")
                .translation(ServerConfig.KEY + "max_craftable_overflow")
                .define("maxCraftableOverflow", true);
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {}

    public static boolean fastIngredientResolve() { return FAST_INGREDIENT_RESOLVE.getAsBoolean(); }
    public static boolean maxCraftableOverflow() { return MAX_CRAFTABLE_OVERFLOW.getAsBoolean(); }
}
