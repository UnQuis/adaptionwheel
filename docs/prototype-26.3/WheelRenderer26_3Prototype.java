package ru.adaptionwheel.client;

/*
 * PROTOTYPE (26.3 adaptation sketch, NOT compiled in 1.21.1 worktree).
 *
 * Goal: preserve the current 26.3 baked submit path as unconditional fallback while
 * layering optional OBJ + wheel_metal runtime rendering (ported from 1.21.1).
 *
 * Key 26.3 differences vs 1.21.1:
 * - AvatarRenderStateModifier populates per-avatar render data (ContextKey) instead of
 *   reading the live Player entity during submission.
 * - Rendering submits via SubmitNodeCollector (submitModelPart / submitCustomGeometry)
 *   rather than MultiBufferSource/VertexConsumer + immediate BufferUploader draws.
 * - Custom shader path must be expressed as a RenderPipeline/RenderType (+ bind groups /
 *   uniform buffer) instead of ShaderInstance.safeGetUniform + RenderSystem state.
 * - Identifier replaces ResourceLocation; render event signature is Post<?,?,?>.
 */

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.render.ModRenderTypes;
import ru.adaptionwheel.compat.WheelSlots;
import ru.adaptionwheel.config.AdaptionConfig;

@EventBusSubscriber(modid = AdaptionWheel.MODID, value = net.neoforged.api.distmarker.Dist.CLIENT)
public final class WheelRenderer26_3Prototype {

    private static final float MODEL_RADIUS_PX = 4.5f;
    private static final float PX_PER_BLOCK = 16.0f;
    private static final float BOB_AMPLITUDE = 0.06f;
    private static final float BOB_SPEED = 0.08f;

    // Render-state payload: extend with packed light / sky+block amounts / glow / camera-relative
    // hints as needed for CPU-lit OBJ or shader uniform buffer population.
    private static final ContextKey<Boolean> WEARING_WHEEL =
            new ContextKey<>(Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "wearing_wheel"));
    private static final ContextKey<Integer> ADAPT_COUNT =
            new ContextKey<>(Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "adapt_count"));
    private static final ContextKey<Float> WORLD_TIME =
            new ContextKey<>(Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "world_time"));

    // Runtime caches (port from 1.21.1): spoke-click spin state, wearing cache, parsed OBJ, lights.
    // private static volatile ObjMesh wheelMesh;
    // private static final Map<UUID, SpinState> SPIN = new HashMap<>();
    // private static final Map<UUID, long[]> WEARING_CACHE = new HashMap<>();

    @SubscribeEvent
    public static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                if (!(avatar instanceof Player player)) return;
                boolean wearing = AdaptionConfig.WHEEL_ABOVE_HEAD.get() && isWearingWheel(player);
                state.setRenderData(WEARING_WHEEL, wearing ? Boolean.TRUE : null);
                if (wearing) {
                    state.setRenderData(ADAPT_COUNT, adaptCountFor(player));
                    state.setRenderData(WORLD_TIME, player.level().getGameTime() + state.partialTick);
                    // TODO: capture block/sky light, darkness glow eligibility, and any data needed by
                    // shader uniforms that cannot be derived safely from render state alone.
                }
            }
        });
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        // TODO 26.3: register OBJ mesh reload (ObjMesh.parse) using 26.3 reload listener API.
        // event.registerReloadListener(new WheelMeshReloadListener());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        // SPIN.clear(); WEARING_CACHE.clear(); WheelLights.clear();
    }

    @SubscribeEvent
    public static void render(RenderLivingEvent.Post<?, ?, ?> event) {
        LivingEntityRenderState state = event.getRenderState();
        if (!(state instanceof AvatarRenderState) || !Boolean.TRUE.equals(state.getRenderData(WEARING_WHEEL))) {
            return;
        }

        Integer storedCount = state.getRenderData(ADAPT_COUNT);
        int adaptCount = storedCount != null ? storedCount : 0;
        Float storedTime = state.getRenderData(WORLD_TIME);
        float time = storedTime != null ? storedTime : state.ageInTicks;

        PoseStack poseStack = event.getPoseStack();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();

        float height = state.boundingBoxHeight + 0.45f;
        float bob = Mth.sin(time * BOB_SPEED) * BOB_AMPLITUDE;
        float wheelSize = (float) (double) AdaptionConfig.WHEEL_SIZE.get();

        poseStack.pushPose();
        try {
            poseStack.translate(0, height + bob, 0);
            // 1.21.1 kept wheel in world space (no body-yaw follow) and advanced by spoke clicks.
            // 26.3 followup currently cancels bodyRot and spins continuously; reconcile behavior.
            poseStack.rotate(Axis.YP, (float) Math.toRadians(-state.bodyRot));
            // poseStack.rotate(Axis.YP, wheelAngle(uuid-or-state-key, adaptCount, time));

            // --- Fallback chain: shader OBJ -> CPU-lit OBJ -> baked model (never break visibility) ---
            // ObjMesh mesh = wheelMesh;
            // if (mesh != null && canUseWheelMetalShader(...)) {
            //     renderMeshShader(collector, poseStack, mesh, adaptCount, time, /*uniform inputs*/);
            // } else if (mesh != null) {
            //     renderMeshCpuLit(collector, poseStack, mesh, adaptCount, /*light inputs*/);
            // } else {
            renderBakedFallback(collector, poseStack, adaptCount, wheelSize);
            // }
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderBakedFallback(SubmitNodeCollector collector, PoseStack poseStack,
                                            int adaptCount, float wheelSize) {
        ModelPart rootPart = DharmaChakraModel.getBakedRoot();
        float scale = wheelSize * PX_PER_BLOCK / MODEL_RADIUS_PX;
        float growth = 1.0F + 0.55F * (adaptCount / 60.0F);
        scale *= Math.min(growth, 1.55F);

        PoseStack local = new PoseStack();
        // NOTE: in real integration, apply scale/rotation on the same pose stack passed in; this
        // sketch isolates fallback math. Keep current 26.3 baked behavior working first.
        local.mulPose(poseStack.last().pose());
        local.scale(scale, scale, scale);
        int tint = tintFor(adaptCount);
        collector.submitModelPart(rootPart, poseStack, // use transformed poseStack in production
                RenderTypes.entityCutout(DharmaChakraModel.TEXTURE),
                LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null, 0xF3000000 | tint);
    }

    // P0: submitCustomGeometry with a CPU-lit/cutout OBJ path (no custom shader uniforms required).
    // P1: submitCustomGeometry (or dedicated pass) against ModRenderTypes.wheelMetal() backed by
    //     WHEEL_METAL pipeline + per-draw uniform buffer (camera/centre/sun/sky/params/glow/lights).

    private static int adaptCountFor(Player player) {
        if (player.isLocalPlayer()) return ClientAdaption.adaptedCount;
        return WheelSlots.findWorn(player)
                .map(stack -> stack.get(ru.adaptionwheel.data.ModDataComponents.WHEEL_DATA.get()))
                .map(ru.adaptionwheel.data.WheelData::adaptCount)
                .orElse(0);
    }

    private static boolean isWearingWheel(Player player) {
        if (player.isLocalPlayer()) return ClientAdaption.wearingWheel;
        // TODO: retain 26.3 TTL cache from followup to avoid per-frame slot lookups for remotes.
        return WheelSlots.isWorn(player);
    }

    private static int tintFor(int adaptCount) {
        float t = Math.min(1.0F, adaptCount / 60.0F);
        int r = (int) (0x4A + (0xFF - 0x4A) * t);
        int g = (int) (0x4A + (0xD7 - 0x4A) * t);
        int b = (int) (0x4A + (0x5C - 0x4A) * t);
        return r << 16 | g << 8 | b;
    }
}
