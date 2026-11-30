package ru.adaptionwheel.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.ResourceLocation;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.entity.DiscipleEntity;

public class DiscipleRenderer extends MobRenderer<DiscipleEntity, HumanoidRenderState, DiscipleModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AdaptionWheel.MODID, "textures/entity/disciple.png");

    @Override
    public HumanoidRenderState createRenderState() {
        return new HumanoidRenderState();
    }

    @Override
    public ResourceLocation getTextureLocation(HumanoidRenderState state) {
        return TEXTURE;
    }

    public DiscipleRenderer(EntityRendererProvider.Context context) {
        super(context, new DiscipleModel(context.bakeLayer(ModModelLayers.DISCIPLE)), 0.4F);
    }


}
