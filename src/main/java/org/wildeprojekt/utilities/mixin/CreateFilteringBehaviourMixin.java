package org.wildeprojekt.utilities.mixin;


import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import com.simibubi.create.foundation.networking.SimplePacketBase;
import org.wildeprojekt.utilities.ProjektUtilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Restricts Create block-entity configuration packets unless the sender has
 * {@code wildeprojekt.utilities.create} (or bypass).
 */
@Mixin(BlockEntityConfigurationPacket.class)
abstract class CreateFilteringBehaviourMixin {

    @Inject(method = "handle", at = @At(value = "HEAD"), remap = false, cancellable = true)
    private void handle(SimplePacketBase.Context context, CallbackInfoReturnable<Boolean> cir) {
        if (!ProjektUtilities.hasCreate(context.getSender())) {
            cir.setReturnValue(true);
            cir.cancel();
        }
    }

}
