package net.pvphitbox;

import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/**
 * Plays a short "tik" when you land a critical hit. Normal hits stay silent.
 */
public class CritSound {
    private static final SoundEvent CRIT_TICK = SoundEvent.of(Identifier.of(PvPHitbox.MOD_ID, "crit_tick"));

    public static void play() {
        PvPHitboxConfig config = PvPHitbox.config;
        if (!config.critSound) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        // Played right on the player, without distance attenuation
        client.world.playSoundClient(
            client.player.getX(), client.player.getEyeY(), client.player.getZ(),
            CRIT_TICK, SoundCategory.PLAYERS, config.critVolume, config.critPitch, false
        );
    }
}
