package ru.adaptionwheel.client.render.slash;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.adaptionwheel.entity.CursedSlashProjectile;

/** Renders cursed slashes with the same swept-crescent model as the 1.21.1 branch. */
public class CursedSlashRenderer extends EntityRenderer<CursedSlashProjectile, SlashRenderState> {

    private static final float SPAN = 6.0f;
    private static final float GLOW_HALF = 0.22f;
    private static final float CORE_HALF = 0.13f;
    /** 1.21.1 {@code CURSED_BLADE}: near-black ink, so the slash reads partly black. */
    private static final int TINT_CYAN = 0xFF121822;
    /** 1.21.1 {@code CURSED_GLOW}: saturated cyan aura. */
    private static final int GLOW_CYAN = 0xFF4ADEFF;
    private static final float FADE_START = 24f;
    private static final float FADE_END = 36f;

    public CursedSlashRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public SlashRenderState createRenderState() {
        return new SlashRenderState();
    }

    @Override
    public void extractRenderState(CursedSlashProjectile entity, SlashRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
        state.roll = entity.getRoll();
        state.age = entity.tickCount + partialTick;
        state.seed = entity.getId();
    }

    @Override
    protected AABB getBoundingBoxForCulling(CursedSlashProjectile entity, float partialTicks) {
        return super.getBoundingBoxForCulling(entity, partialTicks).inflate(8.0);
    }

    @Override
    public void submit(SlashRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        Vec3 motion = state.motion;
        float age = state.age;
        float fade = age < FADE_START ? 1f : Math.clamp(1f - (age - FADE_START) / (FADE_END - FADE_START), 0f, 1f);

        // Motion echoes behind the live blade, matching the 1.21.1 SlashWorldRenderer pass so the
        // slash reads as a travelling cut rather than a single detached plate.
        Vec3 dir = motion.lengthSqr() < 1.0e-8 ? new Vec3(0, 0, 1) : motion.normalize();
        for (int i = 2; i >= 1; i--) {
            poseStack.pushPose();
            Vec3 offset = dir.scale(-i * 0.75);
            poseStack.translate(offset.x, offset.y, offset.z);
            float echoAge = Math.max(0f, age - i * 1.25f);
            float echoFade = fade * (i == 1 ? 0.26f : 0.11f);
            FlyingSlashRenderer.render(poseStack, collector, motion, state.roll + i * 0.045f, echoAge,
                    SPAN * 0.92f, GLOW_HALF * 0.78f, CORE_HALF * 0.62f, TINT_CYAN, GLOW_CYAN,
                    echoFade, state.seed + i * 31);
            poseStack.popPose();
        }

        FlyingSlashRenderer.render(poseStack, collector, motion, state.roll, age,
                SPAN, GLOW_HALF, CORE_HALF, TINT_CYAN, GLOW_CYAN, fade, state.seed);
        super.submit(state, poseStack, collector, camera);
    }
}
