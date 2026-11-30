package ru.adaptionwheel.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import ru.adaptionwheel.entity.CursedSlashProjectile;

/**
 * The visible blade is drawn by {@link SlashWorldRenderer} after the translucent block pass, so
 * this renderer only has to satisfy the entity-renderer contract and never paints from the entity
 * pass (which runs before water).
 */
public class CursedSlashRenderer extends EntityRenderer<CursedSlashProjectile, CursedSlashRenderer.State> {

    public static final class State extends EntityRenderState {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    public CursedSlashRenderer(EntityRendererProvider.Context context) {
        super(context);
    }


}
