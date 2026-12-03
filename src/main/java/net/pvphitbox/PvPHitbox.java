package net.pvphitbox;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BiConsumer;

public class PvPHitbox implements ClientModInitializer {
    public static final String MOD_ID = "pvphitbox";
    public static final Logger LOGGER = LoggerFactory.getLogger("PvP Hitbox");

    public static PvPHitboxConfig config;

    @Override
    public void onInitializeClient() {
        config = PvPHitboxConfig.load();

        // No toggle keys: everything is always on
        config.hitboxes = true;
        config.antiKnockback = true;
        config.save();

        // Hitboxes are drawn after the world's solid geometry (same event Fabric API's own test uses for boxes)
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(HitboxRenderer::render);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(buildCommand()));

        LOGGER.info("PvP Hitbox loaded");
    }

    private static Text status(String name, boolean on) {
        return Text.literal(name + ": ").append(on
            ? Text.literal("ON").formatted(Formatting.GREEN)
            : Text.literal("OFF").formatted(Formatting.RED));
    }

    // ---- /hb command ----

    private static int feedback(CommandContext<FabricClientCommandSource> ctx, Text text) {
        config.save();
        ctx.getSource().sendFeedback(Text.literal("[PvP Hitbox] ").formatted(Formatting.AQUA).append(text));
        return 1;
    }

    /**
     * Adds "<name> on" / "<name> off" sub commands.
     */
    private static LiteralArgumentBuilder<FabricClientCommandSource> toggle(String name, String label, BiConsumer<PvPHitboxConfig, Boolean> setter) {
        return ClientCommandManager.literal(name)
            .then(ClientCommandManager.literal("on").executes(ctx -> { setter.accept(config, true); return feedback(ctx, status(label, true)); }))
            .then(ClientCommandManager.literal("off").executes(ctx -> { setter.accept(config, false); return feedback(ctx, status(label, false)); }));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> buildCommand() {
        return ClientCommandManager.literal("hb")
            .executes(ctx -> feedback(ctx, Text.literal(String.format(
                "hitbox=%s, rojo=%s, tik=%s (vol %.1f), kb=%s (H %d%% / V %d%%)",
                onOff(config.hitboxes), onOff(config.redOnHurt), onOff(config.critSound), config.critVolume,
                onOff(config.antiKnockback), config.horizontalPercent, config.verticalPercent))))

            .then(toggle("hitbox", "Hitboxes", (c, v) -> c.hitboxes = v))
            .then(toggle("jugadores", "Hitbox jugadores", (c, v) -> c.showPlayers = v))
            .then(toggle("perlas", "Hitbox perlas", (c, v) -> c.showPearls = v))
            .then(toggle("viento", "Hitbox cargas de viento", (c, v) -> c.showWindCharges = v))
            .then(toggle("flechas", "Hitbox flechas", (c, v) -> c.showArrows = v))
            .then(toggle("rojo", "Rojo al recibir daño", (c, v) -> c.redOnHurt = v))

            .then(toggle("tik", "Sonido de crítico", (c, v) -> c.critSound = v)
                .then(ClientCommandManager.literal("volumen")
                    .then(ClientCommandManager.argument("volumen", FloatArgumentType.floatArg(0f, 2f))
                        .executes(ctx -> {
                            config.critVolume = FloatArgumentType.getFloat(ctx, "volumen");
                            CritSound.play();
                            return feedback(ctx, Text.literal("Volumen del tik: " + config.critVolume));
                        }))))

            .then(toggle("kb", "Anti-knockback", (c, v) -> c.antiKnockback = v)
                .then(ClientCommandManager.argument("horizontal", IntegerArgumentType.integer(0, 100))
                    .then(ClientCommandManager.argument("vertical", IntegerArgumentType.integer(0, 100))
                        .executes(ctx -> {
                            config.horizontalPercent = IntegerArgumentType.getInteger(ctx, "horizontal");
                            config.verticalPercent = IntegerArgumentType.getInteger(ctx, "vertical");
                            config.antiKnockback = true;
                            return feedback(ctx, Text.literal(String.format("Knockback: %d%% horizontal, %d%% vertical",
                                config.horizontalPercent, config.verticalPercent)));
                        }))));
    }

    private static String onOff(boolean value) {
        return value ? "on" : "off";
    }
}
