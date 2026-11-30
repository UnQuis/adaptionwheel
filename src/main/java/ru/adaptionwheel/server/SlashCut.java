package ru.adaptionwheel.server;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.adaptionwheel.config.AdaptionConfig;
import ru.adaptionwheel.network.SlashCutPayload;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Server-authoritative cut geometry for a cursed slash sweep. */
public final class SlashCut {

    private static final Set<String> EXCLUDED_IDS = new HashSet<>();

    private static final Map<UUID, Long> LAST_SCRATCH = new HashMap<>();

    private SlashCut() {
    }

    /**
     * Where the cut plane falls inside the target's AABB, projected onto {@code normal}, 0..1.
     */
    public static float fraction(LivingEntity target, Vec3 point, Vec3 normal) {
        AABB box = target.getBoundingBox();
        double dmin = Double.POSITIVE_INFINITY;
        double dmax = Double.NEGATIVE_INFINITY;
        for (double x : new double[]{box.minX, box.maxX}) {
            for (double y : new double[]{box.minY, box.maxY}) {
                for (double z : new double[]{box.minZ, box.maxZ}) {
                    double d = new Vec3(x, y, z).subtract(point).dot(normal);
                    dmin = Math.min(dmin, d);
                    dmax = Math.max(dmax, d);
                }
            }
        }
        return dmax - dmin < 1e-6 ? 0.5f : (float) (-dmin / (dmax - dmin));
    }

    /** Attempt a cut. Returns true when the target was removed by the cut. */
    public static boolean cut(ServerLevel level, LivingEntity target, LivingEntity owner, Vec3 from, Vec3 to) {
        if (!(target instanceof Mob) || target instanceof Player) {
            return false;
        }
        if (target.isDeadOrDying() || target.isRemoved() || !target.isAlive()) {
            return false;
        }
        if (EXCLUDED_IDS.contains(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                .getKey(target.getType()).toString())) {
            return false;
        }

        Vec3 dir = to.subtract(from);
        if (dir.lengthSqr() < 1e-6) {
            return false;
        }
        // The blade sweeps a vertical plane; keep the eye-relative band for where a cut may land,
        // but put the plane sent to the client through the body so both halves exist. The old
        // eye/sweep triangle gate rejected mobs the inflated sweep really did hit.
        Vec3 normal = dir.cross(new Vec3(0, 1, 0));
        if (normal.lengthSqr() < 1e-6) {
            normal = dir.cross(new Vec3(1, 0, 0));
        }
        if (normal.lengthSqr() < 1e-6) {
            return false;
        }
        normal = normal.normalize();

        Vec3 point = target.getBoundingBox().getCenter();
        float frac = fraction(target, owner.getEyePosition(), normal);
        if (frac < (float) (double) AdaptionConfig.SLASH_CUT_FRAC_MIN.get()
                || frac > (float) (double) AdaptionConfig.SLASH_CUT_FRAC_MAX.get()) {
            scratch(level, target, owner);
            return false;
        }
        SlashCutPayload.sendNear(level, target.position(),
                new SlashCutPayload(target.getId(), point, normal, dir, owner.getId()));

        // Loot, XP and Curios contents must exist before the entity is removed. die() is the
        // vanilla choke point for all three and fires LivingDeathEvent, which the mob-wheel save
        // hook uses to write the attachment back onto the stack Curios drops.
        target.setLastHurtByPlayer(owner instanceof ServerPlayer player ? player : null);
        DamageSource source = Wearers.damageSource(owner);
        target.setHealth(0f);
        target.die(source);
        target.discard();
        return true;
    }

    private static void scratch(ServerLevel level, LivingEntity target, LivingEntity owner) {
        long now = level.getGameTime();
        Long last = LAST_SCRATCH.get(target.getUUID());
        int throttle = Math.max(0, AdaptionConfig.SLASH_CUT_SCRATCH_THROTTLE_TICKS.get());
        if (last != null && now - last < throttle) {
            return;
        }
        LAST_SCRATCH.put(target.getUUID(), now);
        target.hurtServer((net.minecraft.server.level.ServerLevel) target.level(), Wearers.damageSource(owner),
                (float) (double) AdaptionConfig.SLASH_CUT_SCRATCH_DAMAGE.get());
        target.setRemainingFireTicks(
                Math.max(0, AdaptionConfig.SLASH_CUT_SCRATCH_FIRE_SECONDS.get()) * 20);
    }

}
