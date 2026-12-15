package io.github.nbcss.higherlogisticspatch;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Per-patch toggles of the logistics logic ({@code serverconfig/createhigherlogisticspatch-server.toml}).
 * Client-only patches live in {@link ClientConfig}.
 */
public final class ServerConfig {

    public static final ModConfigSpec SPEC;
    static final String KEY = HigherLogisticsPatch.MODID + ".config.";
    private static final ModConfigSpec.BooleanValue SUMMARY_STACK_COPY;
    private static final ModConfigSpec.BooleanValue KEEP_SUMMARY_ON_INVENTORY_LOSS;
    private static final ModConfigSpec.BooleanValue SERVER_SIDE_ARRIVALS;
    private static final ModConfigSpec.BooleanValue SHARED_INVENTORY_ARRIVALS;
    private static final ModConfigSpec.BooleanValue MULTI_PACKAGER_ORDERS;
    private static final ModConfigSpec.BooleanValue STORAGE_RELOAD;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.translation(KEY + "patches").push("patches");
        SUMMARY_STACK_COPY = builder
                .comment("Stock summaries store a copy of each item stack instead of directly using the container's stack,",
                        "which could change and make a gauge read 0.")
                .translation(KEY + "summary_stack_copy")
                .define("summaryStackCopy", true);
        KEEP_SUMMARY_ON_INVENTORY_LOSS = builder
                .comment("A packager keeps its last stock reading while its inventory is briefly unavailable.")
                .translation(KEY + "keep_summary_on_inventory_loss")
                .define("keepSummaryOnInventoryLoss", true);
        SERVER_SIDE_ARRIVALS = builder
                .comment("Item arrivals credit promises on the server only",
                        "to prevent gauges from over-requesting in singleplayer worlds.")
                .translation(KEY + "server_side_arrivals")
                .define("serverSideArrivals", true);
        SHARED_INVENTORY_ARRIVALS = builder
                .comment("Arrivals into an inventory shared by several packagers credit the network's promises only once.")
                .translation(KEY + "shared_inventory_arrivals")
                .define("sharedInventoryArrivals", true);
        MULTI_PACKAGER_ORDERS = builder
                .comment("An order listing the same item in several entries is split across packagers by their actual",
                        "stock, instead of all going to the first one.")
                .translation(KEY + "multi_packager_orders")
                .define("multiPackagerOrders", true);
        STORAGE_RELOAD = builder
                .comment("Gauges wait while any stock link of their network is missing from the stock summary,",
                        "instead of over-requesting. With minor performance impact.")
                .translation(KEY + "storage_reload")
                .define("storageReload", true);
        builder.pop();
        SPEC = builder.build();
    }

    private ServerConfig() {}

    public static boolean summaryStackCopy() { return enabled(SUMMARY_STACK_COPY); }
    public static boolean keepSummaryOnInventoryLoss() { return enabled(KEEP_SUMMARY_ON_INVENTORY_LOSS); }
    public static boolean serverSideArrivals() { return enabled(SERVER_SIDE_ARRIVALS); }
    public static boolean sharedInventoryArrivals() { return enabled(SHARED_INVENTORY_ARRIVALS); }
    public static boolean multiPackagerOrders() { return enabled(MULTI_PACKAGER_ORDERS); }
    public static boolean storageReload() { return enabled(STORAGE_RELOAD); }

    private static boolean enabled(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() ? value.getAsBoolean() : value.getDefault();
    }
}
