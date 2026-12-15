package io.github.nbcss.higherlogisticspatch.helper;

import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.LogisticsNetwork;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.TickBasedCache;
import io.github.nbcss.higherlogisticspatch.api.NetworkAvailability;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class LinkCoverage {
    // A zero timeout shares the result only within the current Create tick.
    private static final TickBasedCache<UUID, Integer> LIVE = new TickBasedCache<>(0, false);
    private static final Comparator<GlobalPos> POSITION_ORDER =
        Comparator.comparing((GlobalPos pos) -> pos.dimension().location().toString())
            .thenComparingInt(pos -> pos.pos().getX())
            .thenComparingInt(pos -> pos.pos().getY())
            .thenComparingInt(pos -> pos.pos().getZ());

    private LinkCoverage() {}

    public static NetworkAvailability snapshot(UUID network, Collection<LogisticallyLinkedBehaviour> links) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread()) return NetworkAvailability.UNKNOWN;
        return of(missingLinks(server, network, links));
    }

    private static NetworkAvailability of(Collection<GlobalPos> missing) {
        if (missing.isEmpty()) return NetworkAvailability.COMPLETE;
        return new NetworkAvailability(false, missing.stream().sorted(POSITION_ORDER).toList());
    }

    public static NetworkAvailability unloaded(UUID network) {
        LogisticsNetwork registry = Create.LOGISTICS.logisticsNetworks.get(network);
        if (registry == null || registry.totalLinks.size() == registry.loadedLinks.size())
            return NetworkAvailability.COMPLETE;
        return of(registry.totalLinks.stream().filter(pos -> !registry.loadedLinks.contains(pos)).toList());
    }

    // Gauges may reuse either cached summary or rebuild it after checking the count.
    public static int missingCount(MinecraftServer server, UUID network) {
        int loose = cachedCount(LogisticsManager.SUMMARIES.getIfPresent(network));
        int accurate = cachedCount(LogisticsManager.ACCURATE_SUMMARIES.getIfPresent(network));
        Integer live = LIVE.getIfPresent(network);
        if (live == null) {
            live = missingLinks(server, network, LogisticallyLinkedBehaviour.getAllPresent(network, false)).size();
            LIVE.put(network, live);
        }
        return Math.max(live, Math.max(loose, accurate));
    }

    private static int cachedCount(InventorySummary summary) {
        if (summary == null) return 0;
        NetworkAvailability availability = ((SummaryAvailability) summary).hlp$availability();
        return availability.complete() ? 0 : Math.max(1, availability.missingLinks().size());
    }

    public static void invalidate(UUID network) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && server.isSameThread()) LIVE.invalidate(network);
    }

    private static Set<GlobalPos> missingLinks(MinecraftServer server, UUID network,
                                                Collection<LogisticallyLinkedBehaviour> links) {
        LogisticsNetwork registry = Create.LOGISTICS.logisticsNetworks.get(network);
        if (registry == null || registry.totalLinks.isEmpty()) return Set.of();

        Set<GlobalPos> missing = new HashSet<>(registry.totalLinks);
        for (LogisticallyLinkedBehaviour link : links)
            missing.remove(GlobalPos.of(link.getWorld().dimension(), link.getPos()));
        if (!missing.isEmpty()) missing.removeIf(pos -> switchedOff(server, network, pos));
        return missing;
    }

    private static boolean switchedOff(MinecraftServer server, UUID network, GlobalPos pos) {
        ServerLevel level = server.getLevel(pos.dimension());
        if (level == null || !level.isLoaded(pos.pos())) return false;
        LogisticallyLinkedBehaviour link = BlockEntityBehaviour.get(level, pos.pos(), LogisticallyLinkedBehaviour.TYPE);
        return link != null && network.equals(link.freqId) && link.redstonePower == 15;
    }
}
