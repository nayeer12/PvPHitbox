package net.pvphitbox;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Scales the knockback you take from hits and explosions (crystals, anchors, wind charges).
 * Works by comparing your velocity before and after the server's packet is applied.
 */
public class KnockbackHandler {
    /**
     * @return the player's velocity before the packet, or null if we shouldn't touch it
     */
    public static Vec3d capture(int entityId) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;

        // Packet handlers run once on the network thread before being rescheduled, ignore that run
        if (!client.isOnThread() || player == null || !PvPHitbox.config.antiKnockback) return null;
        if (entityId != player.getId()) return null;

        return player.getVelocity();
    }

    public static Vec3d captureLocalPlayer() {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        return player == null ? null : capture(player.getId());
    }

    public static void apply(Vec3d before) {
        if (before == null) return;

        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) return;

        PvPHitboxConfig config = PvPHitbox.config;
        double horizontal = Math.max(0, Math.min(100, config.horizontalPercent)) / 100.0;
        double vertical = Math.max(0, Math.min(100, config.verticalPercent)) / 100.0;

        Vec3d after = player.getVelocity();
        Vec3d delta = after.subtract(before);

        player.setVelocity(
            before.x + delta.x * horizontal,
            before.y + delta.y * vertical,
            before.z + delta.z * horizontal
        );
    }
}
