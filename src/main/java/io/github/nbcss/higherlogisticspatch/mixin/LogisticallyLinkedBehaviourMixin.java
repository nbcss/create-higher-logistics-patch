package io.github.nbcss.higherlogisticspatch.mixin;

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import io.github.nbcss.higherlogisticspatch.helper.LinkCoverage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LogisticallyLinkedBehaviour.class, remap = false)
public abstract class LogisticallyLinkedBehaviourMixin {
    @Inject(method = "remove", at = @At("RETURN"))
    private static void hlp$linkRemoved(LogisticallyLinkedBehaviour link, CallbackInfo ci) {
        LinkCoverage.invalidate(link.freqId);
    }
}
