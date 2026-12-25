package org.wildeprojekt.utilities.mixin;

import org.wildeprojekt.utilities.ProjektUtilities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public class MobEntityMixin {
    /**
     * Prevents leashing of mobs by players without the "wildeprojekt.utilities.allowleashing" permission.
     */
    @Inject(method = "attachLeash", at = @At("HEAD"), cancellable = true)
    private void preventLeashing(Entity entity, boolean sendPacket, CallbackInfo ci) {
        if (entity instanceof ServerPlayerEntity player && !ProjektUtilities.hasPermission(player, "wildeprojekt.utilities.allowleashing")) {
            ci.cancel();

            player.networkHandler.sendPacket(new EntityAttachS2CPacket((Entity) (Object) this, null));
        }
    }
}
