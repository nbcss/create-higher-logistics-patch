package io.github.nbcss.higherlogisticspatch.api;

import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import io.github.nbcss.higherlogisticspatch.ServerConfig;
import io.github.nbcss.higherlogisticspatch.helper.LinkCoverage;
import io.github.nbcss.higherlogisticspatch.helper.SummaryAvailability;
import net.minecraft.core.GlobalPos;

import java.util.List;
import java.util.UUID;

/**
 * Link coverage of the server's cached stock summary. An unstamped summary has unknown coverage.
 * With the storage reload patch off, only unloaded links count as missing (Create's own check).
 */
public record NetworkAvailability(boolean complete, List<GlobalPos> missingLinks) {
    public static final NetworkAvailability UNKNOWN = new NetworkAvailability(false, List.of());
    public static final NetworkAvailability COMPLETE = new NetworkAvailability(true, List.of());

    public NetworkAvailability {
        missingLinks = List.copyOf(missingLinks);
    }

    public static NetworkAvailability of(UUID network) {
        if (!ServerConfig.storageReload()) return LinkCoverage.unloaded(network);
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, false);
        return ((SummaryAvailability) summary).hlp$availability();
    }
}
