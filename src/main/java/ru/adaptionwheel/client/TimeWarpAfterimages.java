package ru.adaptionwheel.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import ru.adaptionwheel.AdaptionWheel;

import java.util.ArrayList;
import java.util.List;

/**
 * Frozen-time residue: while a Time Warp zone is active, its caster leaves a short trail of
 * translucent copies of their own player model. The copies are display-only and are never sent back.
 *
 * <p>The trail records positions rather than meshes: the old mesh capture was filled only on frames
 * where the entity was actually drawn, so in first person it was empty and the ghosts appeared at
 * unrelated coordinates. Re-rendering the real player at a recorded position needs no capture at all.</p>
 */
@EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT)
public final class TimeWarpAfterimages {

    private static final int LIFE_TICKS = 14;
    private static final int SAMPLE_TICKS = 2;
    private static final double MIN_MOVE_SQR = 0.25 * 0.25;
    private static final int MAX_GHOSTS = 32;
    private static final float ALPHA = 0.45f;
    static final float TINT_R = 0.49f;
    static final float TINT_G = 0.83f;
    static final float TINT_B = 1.0f;

    private static final List<Ghost> GHOSTS = new ArrayList<>();
    private static int sample;
    private static double lastX;
    private static double lastY;
    private static double lastZ;
    private static boolean hasLast;
    private static boolean drawingGhost;
    private static float drawingAlpha;

    private static final class Ghost {
        final double x;
        final double y;
        final double z;
        final float yaw;
        int age;

        Ghost(double x, double y, double z, float yaw) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
        }

        double distanceSqr(Vec3 at) {
            double dx = x - at.x;
            double dy = y - at.y;
            double dz = z - at.z;
            return dx * dx + dy * dy + dz * dz;
        }
    }

    private TimeWarpAfterimages() {
    }

    /** True while the afterimages are being drawn, so the renderer can switch to a translucent type. */
    public static boolean isDrawingGhost() {
        return drawingGhost;
    }

    /**
     * Alpha of the ghost being drawn right now, or 0 outside a ghost pass. Custom renderers that
     * draw outside the vanilla living-entity shader need it: {@code setShaderColor} reaches those
     * programs as {@code ColorModulator}, and the wheel's own PBR program has no such uniform.
     */
    public static float ghostAlpha() {
        return drawingGhost ? drawingAlpha : 0.0F;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        for (int i = GHOSTS.size() - 1; i >= 0; i--) {
            if (++GHOSTS.get(i).age > LIFE_TICKS) {
                GHOSTS.remove(i);
            }
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !TimeWarpClient.isActive() || !TimeWarpClient.isOwner(player)) {
            hasLast = false;
            sample = 0;
            return;
        }
        if (++sample % SAMPLE_TICKS != 0) {
            return;
        }
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        double dx = x - lastX;
        double dy = y - lastY;
        double dz = z - lastZ;
        if (hasLast && dx * dx + dy * dy + dz * dz < MIN_MOVE_SQR) {
            return;
        }
        lastX = x;
        lastY = y;
        lastZ = z;
        hasLast = true;
        GHOSTS.add(new Ghost(x, y, z, player.yBodyRot));
        while (GHOSTS.size() > MAX_GHOSTS) {
            GHOSTS.remove(0);
        }
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || GHOSTS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        Player player = mc.player;
        if (level == null || player == null) {
            return;
        }
        Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double lightY = player.getBbHeight() * 0.5;

        List<Ghost> ordered = new ArrayList<>(GHOSTS);
        ordered.sort((a, b) -> Double.compare(b.distanceSqr(camera), a.distanceSqr(camera)));

        // Dropped items are buffered in the fixed translucent-cull sheet, which vanilla does not
        // flush until after this stage. The first ghost's endBatch() would flush them under the
        // ghost tint (and behind the ghost's depth), so every such item was drawn once as a faint
        // copy of itself and read as missing. Flush now, while the shader colour is still white.
        buffers.endBatch();

        dispatcher.setRenderShadow(false);
        drawingGhost = true;
        try {
            for (Ghost ghost : ordered) {
                float alpha = ALPHA * (1f - ghost.age / (float) LIFE_TICKS);
                // The last frame before removal has alpha exactly 0. Drawing it is not harmless:
                // the body is translucent and vanishes, but every custom renderer that keys its
                // type off ghostAlpha() > 0 (the wheel, the sword) flips back to its opaque type
                // and pops at full strength. Nothing of a fully faded ghost should draw.
                if (alpha <= 0.0F) {
                    continue;
                }
                drawingAlpha = alpha;
                RenderSystem.setShaderColor(TINT_R, TINT_G, TINT_B, alpha);
                int light = LevelRenderer.getLightColor(level, BlockPos.containing(ghost.x, ghost.y + lightY, ghost.z));
                dispatcher.render(player, ghost.x - camera.x, ghost.y - camera.y, ghost.z - camera.z,
                        ghost.yaw, partialTick, pose, buffers, light);
                buffers.endBatch();
            }
        } finally {
            drawingGhost = false;
            drawingAlpha = 0.0F;
            dispatcher.setRenderShadow(true);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        GHOSTS.clear();
        sample = 0;
        hasLast = false;
    }
}
