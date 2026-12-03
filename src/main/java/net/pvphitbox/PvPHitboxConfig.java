package net.pvphitbox;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Settings, saved in .minecraft/config/pvphitbox.json
 */
public class PvPHitboxConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("pvphitbox.json");

    // Hitboxes
    public boolean hitboxes = true;
    public boolean showPlayers = true;
    public boolean showPearls = true;
    public boolean showWindCharges = true;
    public boolean showArrows = true;
    public float lineWidth = 2.0f;
    public int maxDistance = 96;

    // Colours (ARGB)
    public int playerColor = 0xFFFFFFFF;
    public int hurtColor = 0xFFFF2020;
    public int pearlColor = 0xFFB040FF;
    public int windChargeColor = 0xFF40E0FF;
    public int arrowColor = 0xFFFFD020;

    // Players turn red when they take damage
    public boolean redOnHurt = true;
    public float hurtFillOpacity = 0.35f;

    // Critical hit sound
    public boolean critSound = true;
    public float critVolume = 1.0f;
    public float critPitch = 1.0f;

    // Anti-knockback (percent of the knockback you still take)
    public boolean antiKnockback = true;
    public int horizontalPercent = 60;
    public int verticalPercent = 40;

    public static PvPHitboxConfig load() {
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH)) {
                PvPHitboxConfig config = GSON.fromJson(reader, PvPHitboxConfig.class);
                if (config != null) return config;
            } catch (Exception e) {
                PvPHitbox.LOGGER.warn("Couldn't read {}, using the defaults", PATH, e);
            }
        }

        PvPHitboxConfig config = new PvPHitboxConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            PvPHitbox.LOGGER.warn("Couldn't save {}", PATH, e);
        }
    }
}
