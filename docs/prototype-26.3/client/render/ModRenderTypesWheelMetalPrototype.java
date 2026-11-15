package ru.adaptionwheel.client.render;

/*
 * PROTOTYPE (26.3 adaptation sketch): RenderType for wheel_metal custom geometry submission.
 * Pair with ModRenderPipelinesWheelMetalPrototype.WHEEL_METAL and submitCustomGeometry.
 */

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import ru.adaptionwheel.client.render.pipeline.ModRenderPipelinesWheelMetalPrototype;

public final class ModRenderTypesWheelMetalPrototype {

    private static final RenderType WHEEL_METAL = RenderType.create("adaptionwheel_wheel_metal",
            RenderSetup.builder(ModRenderPipelinesWheelMetalPrototype.WHEEL_METAL)
                    .setOutline(RenderSetup.OutlineProperty.NONE)
                    .createRenderSetup());

    private ModRenderTypesWheelMetalPrototype() {
    }

    public static RenderType wheelMetal() {
        return WHEEL_METAL;
    }
}
