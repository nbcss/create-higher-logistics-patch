package io.github.nbcss.higherlogisticspatch.helper;

import io.github.nbcss.higherlogisticspatch.api.NetworkAvailability;

public interface SummaryAvailability {
    NetworkAvailability hlp$availability();
    void hlp$setAvailability(NetworkAvailability availability);
}
