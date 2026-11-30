package ru.adaptionwheel.advancement;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import ru.adaptionwheel.data.PlayerAdaption;

import java.util.Optional;

public class AdaptationTrigger extends SimpleCriterionTrigger<AdaptationTrigger.Instance> {

    public static final AdaptationTrigger INSTANCE = CriteriaTriggers.register(new AdaptationTrigger());
    public static final String ID = "adaptation";

    @Override
    public ResourceLocation getId() {
        return new ResourceLocation(ru.adaptionwheel.AdaptionWheel.MODID, ID);
    }

    public static void evaluate(net.minecraft.server.level.ServerPlayer player, PlayerAdaption data) {
        INSTANCE.trigger(player, instance -> instance.matches(player, data));
    }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player,
                                      DeserializationContext context) {
        return Instance.CODEC.parse(JsonOps.INSTANCE, json).result().orElseThrow();
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        public final Optional<String> concept;
        public final Optional<Integer> minLevel;
        public final Optional<Integer> minAdaptCount;
        public final Optional<Integer> minSheds;
        public final Optional<Boolean> anySynergy;
        public final Optional<Boolean> anyResonance;

        public Instance(Optional<String> concept, Optional<Integer> minLevel,
                        Optional<Integer> minAdaptCount, Optional<Integer> minSheds,
                        Optional<Boolean> anySynergy, Optional<Boolean> anyResonance) {
            super(new ResourceLocation(ru.adaptionwheel.AdaptionWheel.MODID, ID), ContextAwarePredicate.ANY);
            this.concept = concept;
            this.minLevel = minLevel;
            this.minAdaptCount = minAdaptCount;
            this.minSheds = minSheds;
            this.anySynergy = anySynergy;
            this.anyResonance = anyResonance;
        }

        public static final com.mojang.serialization.Codec<Instance> CODEC =
                com.mojang.serialization.codecs.RecordCodecBuilder.create(inst -> inst.group(
                        com.mojang.serialization.Codec.STRING.optionalFieldOf("concept").forGetter(i -> i.concept),
                        com.mojang.serialization.Codec.INT.optionalFieldOf("min_level").forGetter(i -> i.minLevel),
                        com.mojang.serialization.Codec.INT.optionalFieldOf("min_adapt_count").forGetter(i -> i.minAdaptCount),
                        com.mojang.serialization.Codec.INT.optionalFieldOf("min_sheds").forGetter(i -> i.minSheds),
                        com.mojang.serialization.Codec.BOOL.optionalFieldOf("any_synergy").forGetter(i -> i.anySynergy),
                        com.mojang.serialization.Codec.BOOL.optionalFieldOf("any_resonance").forGetter(i -> i.anyResonance)
                ).apply(inst, Instance::new));

        @Override
        public JsonObject serializeToJson(net.minecraft.advancements.critereon.SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            concept.ifPresent(v -> json.addProperty("concept", v));
            minLevel.ifPresent(v -> json.addProperty("min_level", v));
            minAdaptCount.ifPresent(v -> json.addProperty("min_adapt_count", v));
            minSheds.ifPresent(v -> json.addProperty("min_sheds", v));
            anySynergy.ifPresent(v -> json.addProperty("any_synergy", v));
            anyResonance.ifPresent(v -> json.addProperty("any_resonance", v));
            return json;
        }

        public boolean matches(net.minecraft.server.level.ServerPlayer player, PlayerAdaption data) {
            if (minAdaptCount.isPresent() && data.getAdaptCount() < minAdaptCount.get()) return false;
            if (concept.isPresent() && !holds(data, concept.get())) return false;
            if (minLevel.isPresent() && !levelReached(data)) return false;
            if (minSheds.isPresent() && data.shedCount < minSheds.get()) return false;
            if (anySynergy.orElse(false) && ru.adaptionwheel.category.Synergies.activeIds(data).isEmpty()) return false;
            if (anyResonance.orElse(false)
                    && player.getEffect(net.minecraft.world.effect.MobEffects.REGENERATION) == null) return false;
            return true;
        }

        private boolean levelReached(PlayerAdaption data) {
            if (concept.isPresent()) return data.level(concept.get()) >= minLevel.get();
            for (int level : data.levels.values()) if (level >= minLevel.get()) return true;
            return false;
        }

        private static boolean holds(PlayerAdaption data, String concept) {
            if (data.isAdapted(concept) || data.level(concept) > 0) return true;
            if (!concept.endsWith("_")) return false;
            for (String held : data.adapted) if (held.startsWith(concept)) return true;
            for (String key : data.levels.keySet()) if (data.level(key) > 0 && key.startsWith(concept)) return true;
            return false;
        }
    }
}
