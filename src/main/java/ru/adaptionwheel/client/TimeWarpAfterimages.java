package ru.adaptionwheel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import ru.adaptionwheel.AdaptionWheel;

import java.util.ArrayList;
import java.util.List;

/**
 * Frozen-time residue: while a Time Warp zone is active, its caster leaves a short trail.
 *
 * <p>26.3 port: ghost sampling/timing is kept; world-space ghost rendering is stubbed because
 * 26.3 replaced MultiBufferSource/dispatcher.render with the submit-node pipeline.
 * shortcut: ghost render not drawn on 26.3, upgrade when a stable submit-based ghost path is wired.</p>
 */
@EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT)
public final class TimeWarpAfterimages {

    private static final int LIFE_TICKS = 14;
    private static final int SAMPLE_TICKS = 2;
    private static final double MIN_MOVE_SQR = 0.25 * 0.25;
    private static final int MAX_GHOSTS = 32;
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

    public static boolean isDrawingGhost() {
        return drawingGhost;
    }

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
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        GHOSTS.clear();
        sample = 0;
        hasLast = false;
    }
}
