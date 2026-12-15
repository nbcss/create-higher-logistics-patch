package io.github.nbcss.higherlogisticspatch;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(HigherLogisticsPatch.MODID)
public class HigherLogisticsPatch {
    public static final String MODID = "createhigherlogisticspatch";

    public HigherLogisticsPatch(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
    }
}
