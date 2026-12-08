package ru.adaptionwheel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.slf4j.Logger;
import ru.adaptionwheel.AdaptionWheel;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

/**
 * Draws the Sword of Extermination as one real 3D assembly: blade, bandage and guard.
 *
 * <p><b>Why a custom renderer.</b> The sword is not held like a vanilla sword: its base sits inside
 * the forearm and the steel runs along the arm, so the placement has to be expressed in the arm's
 * frame, which only this renderer knows. A {@code handheld} JSON model can place an item at the
 * hand, but not inside the forearm.
 *
 * <p><b>The arm's frame.</b> {@code ItemInHandLayer} places a third-person item with
 * {@code translateToHand(arm)}, then {@code XP(-90)}, {@code YP(180)} and a small offset. In the
 * frame handed to this renderer, +Y is the player's front, -Z runs down the arm past the hand, and
 * the origin sits 0.0625 blocks sideways and 0.125 above the hand.
 *
 * <p><b>The fit is measured, not tuned.</b> The author's {@code Cube.003} in SOE.blend is a vanilla
 * arm box scaled up: 1.688 x 1.691 x 5.072 source units = 0.25 x 0.25 x 0.75 blocks. All three
 * sword meshes are exported in that same world space into one FRRB binary, so one affine map from
 * {@link SwordFit} puts the whole assembly on the arm. X is mirrored for the right hand because the
 * author fitted the blade to the -X side of the cube. The blade ends up about 1.34 blocks long:
 * that is the consequence of fitting the cube exactly, not a stale 1.25 constant.
 *
 * <p><b>Three materials, one texture.</b> The exporter bakes a flat vertex colour into each part
 * (steel / cream leather / dark metal). {@code soe_blade.png} remains the generated steel
 * placeholder and the renderer multiplies it by those colours, so the three parts remain legible
 * without supplying three real textures. The inventory icon is still the author's sprite: a 3D
 * blade in a 16-pixel slot is unreadable.
 *
 * <p><b>The item box is 0..1, not -0.5..0.5.</b> {@code ItemRenderer} applies
 * {@code translate(-0.5, -0.5, -0.5)} before this renderer runs, so the first act below restores the
 * centred box. Without it the blade hangs at the hem of the robe and the GUI icon lands half a slot
 * off, with no error anywhere.
 *
 * <p>First person is a different frame: {@code ItemInHandRenderer} has already moved the pose to the
 * hand in view space (+Y up, -Z forward) and draws no arm for a non-empty stack. Its transform is
 * computed from the same mesh, not eyeballed in game.
 */
public final class SwordOfExterminationRenderer extends BlockEntityWithoutLevelRenderer {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation BLADE_MODEL = ResourceLocation.fromNamespaceAndPath(
            AdaptionWheel.MODID, "models/entity/soe.bin");
    private static final ResourceLocation BLADE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            AdaptionWheel.MODID, "textures/item/soe_blade.png");
    private static final ResourceLocation ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            AdaptionWheel.MODID, "textures/item/sword_of_extermination.png");

    /** Null until a reload has read the binary, and again if reading it failed. */
    private static volatile ObjMesh bladeMesh;

    /** One per client; the constructor needs the client's render dispatchers, so it is lazy. */
    private static volatile SwordOfExterminationRenderer instance;

    /** First-person scale, relative to the fitted arm scale. */
    private static final float FIRST_PERSON_SCALE = 0.85F;

    /** First-person upward tilt, in degrees: lifts the point towards the screen's centre. */
    private static final float FIRST_PERSON_TILT = 30.0F;

    /** First-person sink towards the camera, in blocks, so the grip leaves the bottom edge. */
    private static final float FIRST_PERSON_SINK = 0.18F;

    /** Dropped and framed items: one block tall, standing on the bottom of the item box. */
    private static final float LOOSE_LENGTH = 1.0F;

    /** Length of the exported blade in source units, used only for the loose-item scale. */
    private static final float SOURCE_BLADE_LENGTH = 9.05586F;

    /**
     * Light direction in <b>view</b> space, not world space: the pose is already camera-relative.
     */
    private static final Vector3f LIGHT = new Vector3f(0.30F, 0.70F, 0.65F).normalize();
    private static final Vector3f NORMAL_SCRATCH = new Vector3f();
    private static final float AMBIENT = 0.50F;

    private SwordOfExterminationRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    /** Lazily built on the render thread, the first time an item is drawn. */
    public static SwordOfExterminationRenderer get() {
        SwordOfExterminationRenderer local = instance;
        if (local == null) {
            synchronized (SwordOfExterminationRenderer.class) {
                local = instance;
                if (local == null) {
                    local = new SwordOfExterminationRenderer();
                    instance = local;
                }
            }
        }
        return local;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        // ItemRenderer has already applied translate(-0.5, -0.5, -0.5): the box spans 0..1 here.
        pose.translate(0.5F, 0.5F, 0.5F);

        if (context == ItemDisplayContext.GUI) {
            drawIcon(pose, buffers, light, overlay);
            pose.popPose();
            return;
        }

        ObjMesh mesh = bladeMesh;
        if (mesh == null) {
            pose.popPose();
            return;
        }

        Vector3f centre = mesh.centre();
        switch (context) {
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                float scale = SwordFit.SCALE * FIRST_PERSON_SCALE;
                // The assembly already points tip-first down -Z in view space; the tilt lifts it.
                pose.mulPose(Axis.XP.rotationDegrees(FIRST_PERSON_TILT));
                // Translations before the scale are in blocks, after it in source units.
                pose.translate(0.0F, 0.0F, FIRST_PERSON_SINK);
                pose.scale(scale, scale, scale);
                pose.translate(-centre.x(), -centre.y(), -centre.z());
            }
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                boolean left = context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
                Vector3f translation = SwordFit.thirdPersonTranslation(left, centre);
                Vector3f scale = SwordFit.scale(left);
                pose.translate(translation.x(), translation.y(), translation.z());
                pose.scale(scale.x(), scale.y(), scale.z());
            }
            case GROUND, FIXED, NONE -> {
                float scale = LOOSE_LENGTH / SOURCE_BLADE_LENGTH;
                // Source +Z is the grip; XP(-90) stands it up with the point on the floor.
                pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
                pose.translate(0.0F, 0.5F, 0.0F);
                pose.scale(scale, scale, scale);
                pose.translate(-centre.x(), -centre.y(), -centre.z());
            }
            default -> {
                pose.popPose();
                return;
            }
        }

        drawMesh(mesh, pose, buffers, light, overlay);
        pose.popPose();
    }

    /**
     * The inventory icon: the original sprite, drawn as a quad filling the item's one-block box.
     * The GUI frame has +Y up, so the texture's top edge (v = 0) belongs at +0.5.
     */
    private static void drawIcon(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(ICON_TEXTURE));
        PoseStack.Pose last = pose.last();
        vertex(consumer, last, -0.5F, -0.5F, 0.0F, 1.0F, light, overlay);
        vertex(consumer, last, 0.5F, -0.5F, 1.0F, 1.0F, light, overlay);
        vertex(consumer, last, 0.5F, 0.5F, 1.0F, 0.0F, light, overlay);
        vertex(consumer, last, -0.5F, 0.5F, 0.0F, 0.0F, light, overlay);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose,
                               float x, float y, float u, float v, int light, int overlay) {
        consumer.addVertex(pose, x, y, 0.0F)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(0.0F, 0.0F, 1.0F);
    }

    /**
     * Pushes the OBJ's triangle soup into the entity vertex format.
     *
     * <p>Four corners per triangle, not three: the render type's mode is QUADS, and three vertices
     * per triangle are grouped across triangle boundaries into slivers that leave holes in the mesh.
     * See ObjMesh.quadCorners().
     *
     * <p>The exporter's vertex colour rides in corners 8..10 and is multiplied with the shared steel
     * texture, which is what keeps the blade, bandage and guard distinguishable. The shade is a
     * fixed view-space light, so the assembly is never lit from behind the viewer.
     */
    private static void drawMesh(ObjMesh mesh, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
        // Translucent while a Time Warp ghost is drawing, or the ghost tint would never reach the
        // blade: cutout only discards, it does not blend. The icon above stays cutout.
        VertexConsumer consumer = buffers.getBuffer(TimeWarpAfterimages.ghostAlpha() > 0.0F
                ? RenderType.entityTranslucent(BLADE_TEXTURE)
                : RenderType.entityCutoutNoCull(BLADE_TEXTURE));
        PoseStack.Pose last = pose.last();
        Matrix3f normalMatrix = last.normal();
        float[] corners = mesh.quadCorners();
        for (int i = 0; i < corners.length; i += ObjMesh.STRIDE * 4) {
            NORMAL_SCRATCH.set(corners[i + 5], corners[i + 6], corners[i + 7]).mul(normalMatrix).normalize();
            // Two-sided: the shell's flat faces are both visible depending on the camera side.
            float shade = AMBIENT + (1.0F - AMBIENT) * Math.abs(NORMAL_SCRATCH.dot(LIGHT));

            for (int corner = 0; corner < 4; corner++) {
                int o = i + corner * ObjMesh.STRIDE;
                consumer.addVertex(last, corners[o], corners[o + 1], corners[o + 2])
                        .setColor(corners[o + 8] * shade, corners[o + 9] * shade, corners[o + 10] * shade, 1.0F)
                        .setUv(corners[o + 3], corners[o + 4])
                        .setOverlay(overlay)
                        .setLight(light)
                        .setNormal(NORMAL_SCRATCH.x(), NORMAL_SCRATCH.y(), NORMAL_SCRATCH.z());
            }
        }
    }

    /**
     * Reads the model binary during a resource reload rather than on the first frame the sword is
     * seen: the parse belongs behind the loading screen, and a resource pack replacing the model
     * takes effect on F3+T like every other asset.
     */
    public static final class MeshReloadListener extends SimplePreparableReloadListener<ObjMesh> {

        @Override
        protected ObjMesh prepare(ResourceManager resources, ProfilerFiller profiler) {
            Optional<Resource> resource = resources.getResource(BLADE_MODEL);
            if (resource.isEmpty()) {
                LOGGER.error("[{}] Sword model {} is not in the resource manager; the blade will not draw",
                        AdaptionWheel.MODID, BLADE_MODEL);
                return null;
            }

            try (InputStream in = resource.get().open()) {
                ObjMesh mesh = ObjMesh.parseBinary(in.readAllBytes());
                LOGGER.info("[{}] Sword model {}: {} faces -> {} triangles, {} units long",
                        AdaptionWheel.MODID, BLADE_MODEL, mesh.faceCount(), mesh.triangleCount(), mesh.height());
                return mesh;
            } catch (IOException | RuntimeException e) {
                LOGGER.error("[{}] Could not read sword model {}; the blade will not draw",
                        AdaptionWheel.MODID, BLADE_MODEL, e);
                return null;
            }
        }

        @Override
        protected void apply(ObjMesh mesh, ResourceManager resources, ProfilerFiller profiler) {
            bladeMesh = mesh;
        }
    }
}
