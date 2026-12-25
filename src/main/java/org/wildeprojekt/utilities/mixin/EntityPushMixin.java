package org.wildeprojekt.utilities.mixin;

import org.wildeprojekt.utilities.ProjektUtilities;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityPushMixin {
    /**
     * Prevents entity collisions for players without the "wildeprojekt.utilities.allowentitypush" permission.
     */
    @Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
    private void preventEntityCollisions(Entity other, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self instanceof ServerPlayerEntity player && !ProjektUtilities.hasPermission(player, "wildeprojekt.utilities.allowentitypush")) {
            ci.cancel();
        } else if (other instanceof ServerPlayerEntity player && !ProjektUtilities.hasPermission(player, "wildeprojekt.utilities.allowentitypush")) {
            ci.cancel();
        }
    }
}
