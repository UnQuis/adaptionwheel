package ru.adaptionwheel.client;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import ru.adaptionwheel.AdaptionWheel;

/**
 * The 3D wheel used an immediate {@code ShaderInstance} draw and a {@code BufferUploader} mesh
 * upload. Both were removed in 1.21.9 in favour of {@code RenderPipeline} and render-state
 * submission; the wheel's data, sync, tier tint and tier progression all remain, but the model above
 * the head is not drawn on this version.
 */
@EventBusSubscriber(modid = AdaptionWheel.MODID)
public final class WheelRenderer {

    private WheelRenderer() {
    }
}
