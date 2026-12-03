package net.pvphitbox.mixin;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;
import net.pvphitbox.KnockbackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Unique private Vec3d pvphitbox$velocityBefore;
    @Unique private Vec3d pvphitbox$explosionBefore;

    // Knockback from hits (and anything else that sets your velocity)
    @Inject(method = "onEntityVelocityUpdate(Lnet/minecraft/network/packet/s2c/play/EntityVelocityUpdateS2CPacket;)V", at = @At("HEAD"))
    private void pvphitbox$beforeVelocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        this.pvphitbox$velocityBefore = KnockbackHandler.capture(packet.getEntityId());
    }

    @Inject(method = "onEntityVelocityUpdate(Lnet/minecraft/network/packet/s2c/play/EntityVelocityUpdateS2CPacket;)V", at = @At("TAIL"))
    private void pvphitbox$afterVelocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        KnockbackHandler.apply(this.pvphitbox$velocityBefore);
        this.pvphitbox$velocityBefore = null;
    }

    // Knockback from explosions: end crystals, respawn anchors, wind charges...
    @Inject(method = "onExplosion(Lnet/minecraft/network/packet/s2c/play/ExplosionS2CPacket;)V", at = @At("HEAD"))
    private void pvphitbox$beforeExplosion(ExplosionS2CPacket packet, CallbackInfo ci) {
        this.pvphitbox$explosionBefore = KnockbackHandler.captureLocalPlayer();
    }

    @Inject(method = "onExplosion(Lnet/minecraft/network/packet/s2c/play/ExplosionS2CPacket;)V", at = @At("TAIL"))
    private void pvphitbox$afterExplosion(ExplosionS2CPacket packet, CallbackInfo ci) {
        KnockbackHandler.apply(this.pvphitbox$explosionBefore);
        this.pvphitbox$explosionBefore = null;
    }
}
