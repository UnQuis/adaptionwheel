package ru.adaptionwheel.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import ru.adaptionwheel.entity.SpatialRiftProjectile;

/**
 * The visible rift blade is drawn by {@link SlashWorldRenderer}, deliberately after the
 * translucent pass so water cannot paint over it.
 */
public class SpatialRiftRenderer extends EntityRenderer<SpatialRiftProjectile, SpatialRiftRenderer.State> {

    public static final class State extends EntityRenderState {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    public SpatialRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
    }


}
