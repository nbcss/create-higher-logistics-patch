package io.github.nbcss.higherlogisticspatch.mixin;

import io.github.nbcss.higherlogisticspatch.ServerConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.packagerLink.GlobalLogisticsManager;
import io.github.nbcss.higherlogisticspatch.helper.LinkCoverage;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(value = GlobalLogisticsManager.class, remap = false)
public abstract class GlobalLogisticsManagerMixin {
    @ModifyReturnValue(method = "getUnloadedLinkCount", at = @At("RETURN"))
    private int hlp$includeMissingLinks(int original, UUID network) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (!ServerConfig.storageReload() || server == null || !server.isSameThread()
                || !Create.LOGISTICS.logisticsNetworks.containsKey(network))
            return original;
        return Math.max(original, LinkCoverage.missingCount(server, network));
    }

    @Inject(method = {"linkAdded", "linkRemoved", "linkLoaded", "linkInvalidated"}, at = @At("RETURN"))
    private void hlp$registryChanged(CallbackInfo ci, @Local(argsOnly = true) UUID network) {
        LinkCoverage.invalidate(network);
    }
}
