package ru.adaptionwheel.effect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import ru.adaptionwheel.AdaptionWheel;

public class WildReleaseEffect extends MobEffect {

    private static final ResourceLocation ID =
            new ResourceLocation(AdaptionWheel.MODID, "wild_release");

    public static final int MAX_AMPLIFIER = 3;

    public WildReleaseEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFB03D8B);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, id("damage"),
                0.20, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.ATTACK_SPEED, id("speed"),
                0.25, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, id("move"),
                0.15, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.ARMOR, id("armor"),
                6.0, AttributeModifier.Operation.ADDITION);
        addAttributeModifier(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED.value(), id("break"),
                0.30, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.MAX_HEALTH, id("health"),
                2.0, AttributeModifier.Operation.ADDITION);
    }

    private static String id(String suffix) {
        return java.util.UUID.nameUUIDFromBytes(("adaptionwheel:wild_release_" + suffix).getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
    }
}
