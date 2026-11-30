package ru.adaptionwheel.sound;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import ru.adaptionwheel.AdaptionWheel;

public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, AdaptionWheel.MODID);

    public static final RegistryObject<SoundEvent> ADAPT_VOICE =
            register("adapt_voice");

    public static final RegistryObject<SoundEvent> ADAPT_VOICE_FULL =
            register("adapt_voice_full");

    public static final RegistryObject<SoundEvent> DIMENSION_CUT =
            register("dimension_cut");

    public static final RegistryObject<SoundEvent> SWING =
            register("swing");

    public static final RegistryObject<SoundEvent> SOE_HIT_1 =
            register("soe_hit1");

    public static final RegistryObject<SoundEvent> SOE_HIT_2 =
            register("soe_hit2");

    public static final RegistryObject<SoundEvent> REF =
            register("ref");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(AdaptionWheel.MODID, name)));
    }

    private ModSounds() {
    }
}
