package ru.adaptionwheel.mixin;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import ru.adaptionwheel.client.RenderStateEntityAccess;

@Mixin(LivingEntityRenderState.class)
public class RenderStateEntityMixin implements RenderStateEntityAccess {
    private LivingEntity adaptionwheel$entity;

    @Override
    public LivingEntity adaptionwheel$entity() {
        return adaptionwheel$entity;
    }

    @Override
    public void adaptionwheel$entity(LivingEntity entity) {
        this.adaptionwheel$entity = entity;
    }
}
