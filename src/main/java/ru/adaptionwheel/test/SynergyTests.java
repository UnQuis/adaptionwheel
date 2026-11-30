package ru.adaptionwheel.test;

import ru.adaptionwheel.test.compat.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import ru.adaptionwheel.test.compat.GameTestHolder;
import ru.adaptionwheel.test.compat.PrefixGameTestTemplate;
import ru.adaptionwheel.category.AdaptionCategory;
import ru.adaptionwheel.category.Concepts;
import ru.adaptionwheel.category.FistTiers;
import ru.adaptionwheel.category.Synergies;
import ru.adaptionwheel.data.PlayerAdaption;

@GameTestHolder(ru.adaptionwheel.AdaptionWheel.MODID)
@PrefixGameTestTemplate(false)
public class SynergyTests {

    private static PlayerAdaption empty() {
        return new PlayerAdaption(
                new java.util.HashMap<>(), java.util.List.of(), java.util.List.of(),
                java.util.List.of(), java.util.List.of(), new java.util.HashMap<>(),
                new java.util.HashMap<>(), 0, 0, 0, false, 0f, 0f, false, 0, ru.adaptionwheel.data.Extras.EMPTY);
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void nothingIsActiveOnAnEmptyWheel(GameTestHelper helper) {
        PlayerAdaption data = empty();
        for (Synergies.Synergy synergy : Synergies.ALL) {
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !Synergies.satisfied(data, synergy),
                    synergy.id() + " must not be satisfied by an empty adaptation set");
        }
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, Synergies.activeIds(data).isEmpty(), "an empty set yields no synergies");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void everyRosterEntrySatisfiesItself(GameTestHelper helper) {

        for (Synergies.Synergy synergy : Synergies.ALL) {
            PlayerAdaption data = empty();
            for (String[] requirement : synergy.requires()) {
                String concept = requirement[0];
                if (ru.adaptionwheel.category.Synergies.Requirement.MAXED.name()
                        .equals(requirement[1])) {
                    data.levels.put(concept, PlayerAdaption.MAX_LEVEL);
                } else {

                    String concrete = concreteMember(concept);
                    if (data.isAdapted(concrete) || data.level(concrete) > 0) {

                        continue;
                    }
                    data.levels.put(concrete, 1);
                }
            }
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, Synergies.satisfied(data, synergy),
                    synergy.id() + " is not satisfied by exactly its own requirements ("
                            + synergy.requires() + ")");
        }
        helper.succeed();
    }

    private static String concreteMember(String requirement) {
        if (requirement.equals(Concepts.EXISTENCE_PREFIX)) {
            return Concepts.existence("minecraft:ender_dragon");
        }
        if (requirement.equals(Concepts.CONTACT_PREFIX)) {
            return Concepts.contact("minecraft:zombie");
        }
        if (requirement.startsWith("Offense_")) {
            return Concepts.offense("minecraft:zombie");
        }
        if (requirement.startsWith("Drop_NPC_")) {
            return "Drop_NPC_minecraft:zombie";
        }
        return requirement;
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aFamilyRequirementMatchesAnyMember(GameTestHelper helper) {

        PlayerAdaption data = empty();
        data.levels.put(Concepts.ENV_VOID, 1);
        data.levels.put(Concepts.existence("minecraft:wither"), 1);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, Synergies.satisfied(data, Synergies.UNMAKER),
                "Env_Void plus one boss must light Unmaker");

        PlayerAdaption other = empty();
        other.levels.put(Concepts.ENV_VOID, 1);
        other.levels.put(Concepts.existence("someothermod:the_final_boss"), 1);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, Synergies.satisfied(other, Synergies.UNMAKER),
                "a modded boss must satisfy an Existence requirement just as a vanilla one does");

        PlayerAdaption alone = empty();
        alone.levels.put(Concepts.ENV_VOID, 1);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !Synergies.satisfied(alone, Synergies.UNMAKER),
                "Env_Void alone must not satisfy Unmaker");

        PlayerAdaption unrelated = empty();
        unrelated.levels.put(Concepts.ENV_VOID, 1);
        unrelated.levels.put(Concepts.type(AdaptionCategory.MAGIC), PlayerAdaption.MAX_LEVEL);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !Synergies.satisfied(unrelated, Synergies.UNMAKER),
                "an unrelated concept must not satisfy an Existence requirement");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aMaxedRequirementIsNotSatisfiedByAPartialLevel(GameTestHelper helper) {
        PlayerAdaption data = empty();
        data.adapted.add(Concepts.ENV_FIRE);
        data.adapted.add(Concepts.MUTATION_THERMAL);
        data.levels.put(FistTiers.concept(2), PlayerAdaption.MAX_LEVEL - 1);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, Synergies.satisfied(data, Synergies.ASHWALKER),
                "Ashwalker does not require a fist, so it must already be active");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !Synergies.satisfied(data, Synergies.GOLIATH),
                "Goliath needs a maxed fist, and the fist is one short");

        data.levels.put(FistTiers.concept(2), PlayerAdaption.MAX_LEVEL);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, Synergies.satisfied(data, Synergies.GOLIATH),
                "Goliath must light once the fist is actually maxed");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void idsAreUniqueAndResolvable(GameTestHelper helper) {
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Synergies.Synergy synergy : Synergies.ALL) {
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, seen.add(synergy.id()), "duplicate synergy id " + synergy.id());
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, Synergies.byId(synergy.id()) == synergy,
                    synergy.id() + " does not resolve back to itself");
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !synergy.requires().isEmpty(),
                    synergy.id() + " has no requirements, so it is always on");
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !synergy.blurb().isBlank(), synergy.id() + " has no blurb");
        }
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, Synergies.byId("nope") == null, "an unknown id must not resolve");
        helper.succeed();
    }
}
