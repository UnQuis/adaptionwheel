package ru.adaptionwheel.advancement;

import com.google.gson.JsonObject;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import ru.adaptionwheel.data.PlayerAdaption;

import java.util.Optional;

public class AdaptationTrigger extends SimpleCriterionTrigger<AdaptationTrigger.Instance> {

    public static final AdaptationTrigger INSTANCE =
            CriteriaTriggers.register("adaptionwheel:adaptation", new AdaptationTrigger());

    public static final String ID = "adaptionwheel:adaptation";

    public static void evaluate(net.minecraft.server.level.ServerPlayer player, PlayerAdaption data) {
        INSTANCE.trigger(player, instance -> instance.matches(player, data));
    }

    @Override
    protected Instance createInstance(JsonObject json, Optional<ContextAwarePredicate> player,
                                      DeserializationContext context) {
        return new Instance(
                json.has("concept") ? Optional.of(json.get("concept").getAsString()) : Optional.empty(),
                json.has("min_level") ? Optional.of(json.get("min_level").getAsInt()) : Optional.empty(),
                json.has("min_adapt_count") ? Optional.of(json.get("min_adapt_count").getAsInt()) : Optional.empty(),
                json.has("min_sheds") ? Optional.of(json.get("min_sheds").getAsInt()) : Optional.empty(),
                json.has("any_synergy") ? Optional.of(json.get("any_synergy").getAsBoolean()) : Optional.empty(),
                json.has("any_resonance") ? Optional.of(json.get("any_resonance").getAsBoolean()) : Optional.empty(),
                player);
    }

    public record Instance(Optional<String> concept,
                           Optional<Integer> minLevel,
                           Optional<Integer> minAdaptCount,
                           Optional<Integer> minSheds,
                           Optional<Boolean> anySynergy,
                           Optional<Boolean> anyResonance,
                           Optional<ContextAwarePredicate> playerPredicate) implements SimpleInstance {

        @Override
        public com.google.gson.JsonObject serializeToJson() {
            return new com.google.gson.JsonObject();
        }

        @Override
        public Optional<ContextAwarePredicate> playerPredicate() {
            return playerPredicate;
        }

        public boolean matches(net.minecraft.server.level.ServerPlayer player, PlayerAdaption data) {
            if (minAdaptCount.isPresent() && data.getAdaptCount() < minAdaptCount.get()) return false;
            if (concept.isPresent() && !holds(data, concept.get())) return false;
            if (minLevel.isPresent() && !levelReached(data)) return false;
            if (minSheds.isPresent() && data.shedCount < minSheds.get()) return false;
            if (anySynergy.orElse(false) && ru.adaptionwheel.category.Synergies.activeIds(data).isEmpty()) return false;
            if (anyResonance.orElse(false)
                    && player.getEffect(ru.adaptionwheel.effect.ModEffects.RESONANCE.get()) == null) return false;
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
            for (String key : data.levels.keySet()) {
                if (data.levels.get(key) > 0 && key.startsWith(concept)) return true;
            }
            return false;
        }
    }
}
