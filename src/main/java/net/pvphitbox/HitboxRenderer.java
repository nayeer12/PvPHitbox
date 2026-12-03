package net.pvphitbox;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractWindChargeEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class HitboxRenderer {
    private record HurtBox(Box box, int color) {}

    /**
     * @return the outline colour for the entity, or 0 if it shouldn't get a hitbox
     */
    private static int getColor(PvPHitboxConfig config, Entity entity) {
        if (entity instanceof PlayerEntity player) {
            if (!config.showPlayers) return 0;
            if (config.redOnHurt && player.hurtTime > 0) return config.hurtColor;
            return config.playerColor;
        }
        if (entity instanceof EnderPearlEntity) return config.showPearls ? config.pearlColor : 0;
        if (entity instanceof AbstractWindChargeEntity) return config.showWindCharges ? config.windChargeColor : 0;
        if (entity instanceof PersistentProjectileEntity && !(entity instanceof TridentEntity)) return config.showArrows ? config.arrowColor : 0;
        return 0;
    }

    public static void render(WorldRenderContext context) {
        PvPHitboxConfig config = PvPHitbox.config;
        if (!config.hitboxes) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        Vec3d camera = context.worldState().cameraRenderState.pos;
        float tickDelta = client.getRenderTickCounter().getTickProgress(true);
        double maxDistanceSq = (double) config.maxDistance * config.maxDistance;
        boolean firstPerson = client.options.getPerspective().isFirstPerson();

        MatrixStack matrices = context.matrices();
        VertexConsumerProvider consumers = context.consumers();
        List<HurtBox> hurtBoxes = new ArrayList<>();

        // Outlines
        VertexConsumer lines = consumers.getBuffer(RenderLayers.lines());

        for (Entity entity : client.world.getEntities()) {
            if (entity == client.player && firstPerson) continue;
            if (entity.isInvisibleTo(client.player) && !(entity instanceof PlayerEntity)) continue;
            if (entity.squaredDistanceTo(client.player) > maxDistanceSq) continue;

            int color = getColor(config, entity);
            if (color == 0) continue;

            // Smooth movement between ticks
            Vec3d offset = entity.getLerpedPos(tickDelta).subtract(entity.getEntityPos());
            Box box = entity.getBoundingBox().offset(offset);

            VertexRendering.drawOutline(matrices, lines, VoxelShapes.cuboid(box), -camera.x, -camera.y, -camera.z, color, config.lineWidth);

            // Remember the hurt players for the red fill
            if (config.redOnHurt && entity instanceof PlayerEntity player && player.hurtTime > 0) {
                float progress = player.maxHurtTime > 0 ? (float) player.hurtTime / player.maxHurtTime : 1f;
                int alpha = Math.round(255 * config.hurtFillOpacity * progress);
                if (alpha > 0) hurtBoxes.add(new HurtBox(box, ColorHelper.withAlpha(alpha, config.hurtColor)));
            }
        }

        if (hurtBoxes.isEmpty()) return;

        // Translucent red fill on players that just took damage
        VertexConsumer fill = consumers.getBuffer(RenderLayers.debugFilledBox());

        matrices.push();
        matrices.translate(-camera.x, -camera.y, -camera.z);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        for (HurtBox hurtBox : hurtBoxes) {
            drawFilledBox(matrix, fill, hurtBox.box().expand(0.002), hurtBox.color());
        }

        matrices.pop();
    }

    private static void quad(Matrix4f m, VertexConsumer v, int color,
                             double x1, double y1, double z1, double x2, double y2, double z2,
                             double x3, double y3, double z3, double x4, double y4, double z4) {
        v.vertex(m, (float) x1, (float) y1, (float) z1).color(color);
        v.vertex(m, (float) x2, (float) y2, (float) z2).color(color);
        v.vertex(m, (float) x3, (float) y3, (float) z3).color(color);
        v.vertex(m, (float) x4, (float) y4, (float) z4).color(color);
    }

    private static void drawFilledBox(Matrix4f m, VertexConsumer v, Box b, int c) {
        quad(m, v, c, b.minX, b.minY, b.minZ, b.maxX, b.minY, b.minZ, b.maxX, b.maxY, b.minZ, b.minX, b.maxY, b.minZ); // front
        quad(m, v, c, b.maxX, b.minY, b.maxZ, b.minX, b.minY, b.maxZ, b.minX, b.maxY, b.maxZ, b.maxX, b.maxY, b.maxZ); // back
        quad(m, v, c, b.minX, b.minY, b.maxZ, b.minX, b.minY, b.minZ, b.minX, b.maxY, b.minZ, b.minX, b.maxY, b.maxZ); // left
        quad(m, v, c, b.maxX, b.minY, b.minZ, b.maxX, b.minY, b.maxZ, b.maxX, b.maxY, b.maxZ, b.maxX, b.maxY, b.minZ); // right
        quad(m, v, c, b.minX, b.maxY, b.minZ, b.maxX, b.maxY, b.minZ, b.maxX, b.maxY, b.maxZ, b.minX, b.maxY, b.maxZ); // top
        quad(m, v, c, b.minX, b.minY, b.maxZ, b.maxX, b.minY, b.maxZ, b.maxX, b.minY, b.minZ, b.minX, b.minY, b.minZ); // bottom
    }
}
