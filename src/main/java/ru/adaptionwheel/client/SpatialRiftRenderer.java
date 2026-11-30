package ru.adaptionwheel.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import ru.adaptionwheel.entity.SpatialRiftProjectile;

/**
 * The visible rift blade is drawn by {@link SlashWorldRenderer}, deliberately after the
 * translucent pass so water cannot paint over it.
 */
public class SpatialRiftRenderer extends EntityRenderer<SpatialRiftProjectile, EntityRenderState> {

    public SpatialRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    /** Culling uses the inflated blade volume; 1.21.4 moved this decision onto the renderer. */
    @Override
    public boolean shouldRender(SpatialRiftProjectile entity, Frustum frustum,
                                double x, double y, double z) {
        AABB box = entity.getBoundingBox().inflate(8.0);
        return frustum.isVisible(box);
    }

    public ResourceLocation getTextureLocation(EntityRenderState state) {
        return MissingTextureAtlasSprite.getLocation();
    }
}
