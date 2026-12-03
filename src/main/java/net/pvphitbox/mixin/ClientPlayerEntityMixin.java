package net.pvphitbox.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.pvphitbox.CritSound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
    /**
     * Vanilla calls this on your own player only when your attack is a critical hit
     * (it's what spawns the crit particles), so it's the exact same check the game uses.
     */
    @Inject(method = "addCritParticles(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"))
    private void pvphitbox$onCrit(Entity target, CallbackInfo ci) {
        CritSound.play();
    }
}
