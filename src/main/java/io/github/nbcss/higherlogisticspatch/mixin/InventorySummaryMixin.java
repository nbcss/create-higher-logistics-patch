package io.github.nbcss.higherlogisticspatch.mixin;

import io.github.nbcss.higherlogisticspatch.ServerConfig;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import io.github.nbcss.higherlogisticspatch.api.NetworkAvailability;
import io.github.nbcss.higherlogisticspatch.helper.SummaryAvailability;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Bug Fix: https://github.com/Creators-of-Create/Create/pull/10496
 */
@Mixin(value = InventorySummary.class, remap = false, priority = 1500)
public class InventorySummaryMixin implements SummaryAvailability {
    @Unique
    private NetworkAvailability hlp$availability = NetworkAvailability.UNKNOWN;

    @Override
    public NetworkAvailability hlp$availability() {
        return hlp$availability;
    }

    @Override
    public void hlp$setAvailability(NetworkAvailability availability) {
        hlp$availability = availability;
    }

    @ModifyArg(
        method = "add(Lnet/minecraft/world/item/ItemStack;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lcom/simibubi/create/content/logistics/BigItemStack;<init>(Lnet/minecraft/world/item/ItemStack;I)V"
        ),
        index = 0
    )
    private ItemStack hlp$copyStackBeforeStore(ItemStack stack) {
        return ServerConfig.summaryStackCopy() ? stack.copyWithCount(1) : stack;
    }
}
