package ru.adaptionwheel.test;
import net.minecraft.network.chat.Component;

import ru.adaptionwheel.compat.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import ru.adaptionwheel.compat.gametest.GameTestHolder;
import ru.adaptionwheel.compat.gametest.PrefixGameTestTemplate;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.category.AdaptionCategory;
import ru.adaptionwheel.category.CombatFistTiers;
import ru.adaptionwheel.category.Concepts;
import ru.adaptionwheel.category.FistTiers;
import ru.adaptionwheel.category.Synergies;
import ru.adaptionwheel.config.AdaptionConfig;
import ru.adaptionwheel.data.PlayerAdaption;
import ru.adaptionwheel.server.MartialArts;
import ru.adaptionwheel.server.SynergyEffects;

@GameTestHolder(AdaptionWheel.MODID)
@PrefixGameTestTemplate(false)
public class MartialArtsAndSynergyTests {

    private static PlayerAdaption empty() {
        return new PlayerAdaption();
    }

    private static PlayerAdaption withLevel(String concept, int level) {
        PlayerAdaption data = empty();
        data.levels.put(concept, level);
        data.invalidateAdaptCount();
        return data;
    }

    private static PlayerAdaption withLevels(String first, int firstLevel, String second, int secondLevel) {
        PlayerAdaption data = empty();
        data.levels.put(first, firstLevel);
        data.levels.put(second, secondLevel);
        data.invalidateAdaptCount();
        return data;
    }

    private static PlayerAdaption withLevelAndOneTime(String leveled, int level, String oneTime) {
        PlayerAdaption data = withLevel(leveled, level);
        data.adapted.add(oneTime);
        data.invalidateAdaptCount();
        return data;
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void anUntrainedFistDealsNoBonus(GameTestHelper helper) {

        helper.assertTrue(MartialArts.bonus(empty()) == 0f, Component.literal("a wheel with no fist level adds nothing to a punch"));
        helper.assertTrue(MartialArts.bonus(withLevel(Concepts.type(AdaptionCategory.MAGIC), 8)) == 0f, Component.literal("an unrelated adaptation does not make the fist train itself"));
        helper.succeed();
    }

    private static float expectedFist(int level, int adaptCount) {
        float base = (float) (AdaptionConfig.FIST_DAMAGE_BASE.get()
                + AdaptionConfig.FIST_DAMAGE_PER_LEVEL.get() * level);
        return base * (1f + adaptCount * AdaptionConfig.FIST_DAMAGE_PER_ADAPTATION.get().floatValue());
    }

    private static float expectedFist(int tier, int level, int adaptCount) {
        return expectedFist(level, adaptCount) * AdaptionConfig.fistDamageTierMultiplier(tier);
    }

    private static PlayerAdaption withFistLevel(int tier, int level) {
        return withLevel(CombatFistTiers.concept(tier), level);
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theFistGrowsWithEveryLevel(GameTestHelper helper) {

        float previous = 0f;
        for (int level = 1; level <= PlayerAdaption.MAX_LEVEL; level++) {
            float bonus = MartialArts.bonus(withFistLevel(0, level));
            helper.assertTrue(bonus > previous, Component.literal("level " + level + " (" + bonus + ") must be stronger than level "
                            + (level - 1) + " (" + previous + ")"));
            previous = bonus;
        }

        helper.assertTrue(Math.abs(previous - expectedFist(0, PlayerAdaption.MAX_LEVEL, 1)) < 0.0001f, Component.literal("a maxed wooden fist on a wheel that knows only itself pays "
                        + expectedFist(0, PlayerAdaption.MAX_LEVEL, 1) + ", which is not " + previous));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theFistAlsoScalesWithHowMuchTheWheelKnows(GameTestHelper helper) {

        String fist = CombatFistTiers.concept(0);
        PlayerAdaption knowsNothing = withLevel(fist, 4);
        PlayerAdaption knowsFifty = withLevel(fist, 4);
        for (int i = 0; i < 50; i++) {
            knowsFifty.adapted.add("Filler_" + i);
        }
        knowsFifty.invalidateAdaptCount();

        float bare = MartialArts.bonus(knowsNothing);
        float broad = MartialArts.bonus(knowsFifty);

        helper.assertTrue(Math.abs(bare - expectedFist(0, 4, knowsNothing.getAdaptCount())) < 0.0001f, Component.literal("a level-4 fist on a wheel that knows " + knowsNothing.getAdaptCount()
                        + " adaptations pays " + expectedFist(0, 4, knowsNothing.getAdaptCount())
                        + ", which is not " + bare));
        helper.assertTrue(Math.abs(broad - expectedFist(0, 4, knowsFifty.getAdaptCount())) < 0.0001f, Component.literal("the same level-4 fist on a wheel that knows " + knowsFifty.getAdaptCount()
                        + " adaptations pays " + expectedFist(0, 4, knowsFifty.getAdaptCount())
                        + ", which is not " + broad));
        helper.assertTrue(broad > bare, Component.literal("and it must actually be stronger, " + broad + " vs " + bare));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aFistThatIsSwitchedOffStopsPaying(GameTestHelper helper) {

        PlayerAdaption data = withFistLevel(0, 8);
        helper.assertTrue(MartialArts.bonus(data) > 0f, Component.literal("the fist pays while it is on"));

        data.toggleEnabled(CombatFistTiers.concept(0));
        helper.assertTrue(data.level(CombatFistTiers.concept(0)) == 8, Component.literal("switching it off forgets nothing"));
        helper.assertTrue(MartialArts.bonus(data) == 0f, Component.literal("but a fist that is switched off must add no damage at all"));
        helper.succeed();
    }

    /**
     * Switching a finished stage off must not reopen it as the training target: "this stage is
     * maxed" is a fact about the ladder, so the kills still hand over to the next material. Reading
     * the maxed check through {@code levelOrZero()} made a switched-off Wood look like level 0, so
     * the disabled stage became the target again -- the exact "keeps training a switched-off stage"
     * shape, one level up from the per-stage gate in {@code onFistKill}.
     */
    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aFinishedStageSwitchedOffStillHandsItsKillsToTheNext(GameTestHelper helper) {

        PlayerAdaption data = withFistLevel(0, PlayerAdaption.MAX_LEVEL);
        data.toggleEnabled(CombatFistTiers.concept(0));

        helper.assertTrue(MartialArts.currentTier(data) == 0, Component.literal("the switch does not un-reach the stage: the HUD row and the ladder are permanent"));
        helper.assertTrue(MartialArts.trainingTier(data) == 1, Component.literal("a switched-off maxed Wood still hands its kills to Stone, got tier "
                        + MartialArts.trainingTier(data)));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void synergyStrengthIsNeverBelowItsFloor(GameTestHelper helper) {

        PlayerAdaption emptyWheel = empty();
        for (Synergies.Synergy synergy : Synergies.ALL) {
            double strength = SynergyEffects.strengthOf(emptyWheel, synergy);
            helper.assertTrue(strength >= 1.0, Component.literal(synergy.id() + " fell to " + strength + ", below its 1.0 floor"));
        }

        PlayerAdaption broad = empty();
        for (int i = 0; i < 200; i++) {
            broad.adapted.add("Filler_" + i);
        }
        broad.invalidateAdaptCount();
        for (Synergies.Synergy synergy : Synergies.ALL) {
            double strength = SynergyEffects.strengthOf(broad, synergy);
            helper.assertTrue(strength <= 4.0 + 0.0001, Component.literal(synergy.id() + " rose to " + strength + ", above its 4.0 ceiling"));
        }
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aSynergyGrowsWithTheLevelsBehindIt(GameTestHelper helper) {

        String freeze = Concepts.type(AdaptionCategory.FREEZE);
        double barely = SynergyEffects.strengthOf(
                withLevelAndOneTime(freeze, 1, Concepts.ENV_ICE), Synergies.GLACIERBLOOD);
        double halfway = SynergyEffects.strengthOf(
                withLevelAndOneTime(freeze, 4, Concepts.ENV_ICE), Synergies.GLACIERBLOOD);
        double maxed = SynergyEffects.strengthOf(
                withLevelAndOneTime(freeze, PlayerAdaption.MAX_LEVEL, Concepts.ENV_ICE),
                Synergies.GLACIERBLOOD);

        helper.assertTrue(barely < halfway && halfway < maxed, Component.literal("Glacierblood must scale with its freeze level: " + barely + ", " + halfway + ", " + maxed));
        helper.assertTrue(Math.abs(maxed - 4.0) < 1e-9, Component.literal("a maxed requirement is worth the full 1.0 + 3.0 * 1.0 = 4.0, not " + maxed));
        helper.assertTrue(Math.abs(halfway - 2.5) < 1e-9, Component.literal("half a level ladder is half strength, 2.5, not " + halfway));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aMaxedRequirementGatesWithoutAddingStrength(GameTestHelper helper) {

        String fist = FistTiers.concept(2);
        PlayerAdaption data = empty();
        data.levels.put(fist, PlayerAdaption.MAX_LEVEL);
        data.adapted.add(Concepts.MUTATION_THERMAL);
        data.invalidateAdaptCount();

        helper.assertTrue(Synergies.satisfied(data, Synergies.GOLIATH), Component.literal("a maxed fist plus Thermal Mastery lights Goliath"));

        // MAXED requirements are deliberately skipped by strengthOf: they gate the synergy, they
        // do not contribute a level. Goliath then has nothing left to average, so its strength is
        // the documented whole-wheel fallback -- not a free 4.0 for having maxed the fist.
        double expected = 1.0 + 3.0 * Math.min(1.0, data.getAdaptCount() / 60.0);
        double actual = SynergyEffects.strengthOf(data, Synergies.GOLIATH);
        helper.assertTrue(Math.abs(actual - expected) < 1e-9, Component.literal("a maxed requirement must not add strength of its own: expected the wheel-breadth "
                        + "fallback " + expected + ", got " + actual));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aFamilyRequirementGatesWithoutWeakening(GameTestHelper helper) {

        String voidEnv = Concepts.ENV_VOID;
        PlayerAdaption alone = withLevel(voidEnv, PlayerAdaption.MAX_LEVEL);
        PlayerAdaption withBoss = withLevels(voidEnv, PlayerAdaption.MAX_LEVEL,
                Concepts.existence("minecraft:wither"), PlayerAdaption.MAX_LEVEL);

        helper.assertTrue(Synergies.satisfied(withBoss, Synergies.UNMAKER), Component.literal("one boss satisfies the Existence_ family"));
        helper.assertTrue(SynergyEffects.strengthOf(withBoss, Synergies.UNMAKER)
                        == SynergyEffects.strengthOf(alone, Synergies.UNMAKER), Component.literal("the family member is a gate, not a level, so it must not dilute the average either"));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void oneTimeMutationsAddNoStrengthOfTheirOwn(GameTestHelper helper) {

        String freeze = Concepts.type(AdaptionCategory.FREEZE);
        PlayerAdaption freezeOnly = withLevelAndOneTime(freeze, 4, Concepts.ENV_ICE);
        PlayerAdaption freezeAndThermal = withLevelAndOneTime(freeze, 4, Concepts.ENV_ICE);
        freezeAndThermal.adapted.add(Concepts.MUTATION_THERMAL);
        freezeAndThermal.invalidateAdaptCount();

        helper.assertTrue(Synergies.satisfied(freezeAndThermal, Synergies.GLACIERBLOOD), Component.literal("freeze plus Env_Ice lights Glacierblood"));
        helper.assertTrue(SynergyEffects.strengthOf(freezeAndThermal, Synergies.GLACIERBLOOD)
                        == SynergyEffects.strengthOf(freezeOnly, Synergies.GLACIERBLOOD), Component.literal("a one-time mutation has no level to average in, so it must not raise the strength"));
        helper.succeed();
    }

    /**
     * The switch has to reach synergy matching on both sides. The client asks the same
     * {@code satisfied(...)} with its mirrored DISABLED set, so a concept that is switched off must
     * neither light a chip nor keep the server effect running -- otherwise the panel hides the
     * synergy while the player still freezes what they hit.
     */
    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aSwitchedOffRequirementStopsSatisfyingItsSynergy(GameTestHelper helper) {

        String freeze = Concepts.type(AdaptionCategory.FREEZE);
        PlayerAdaption data = withLevelAndOneTime(freeze, PlayerAdaption.MAX_LEVEL, Concepts.ENV_ICE);

        double lit = SynergyEffects.strengthOf(data, Synergies.GLACIERBLOOD);
        helper.assertTrue(Synergies.satisfied(data, Synergies.GLACIERBLOOD), Component.literal("freeze plus Env_Ice lights Glacierblood while both are switched on"));

        data.toggleEnabled(Concepts.ENV_ICE);
        helper.assertTrue(!Synergies.satisfied(data, Synergies.GLACIERBLOOD), Component.literal("switching the one-time half off must put the synergy out"));
        helper.assertTrue(!Synergies.activeIds(data).contains(Synergies.GLACIERBLOOD.id()), Component.literal("the active set the server effects read has to agree with satisfied()"));

        data.toggleEnabled(Concepts.ENV_ICE);
        data.toggleEnabled(freeze);
        helper.assertTrue(!Synergies.satisfied(data, Synergies.GLACIERBLOOD), Component.literal("and switching off the leveled half must put it out too"));
        helper.assertTrue(SynergyEffects.strengthOf(data, Synergies.GLACIERBLOOD) < lit, Component.literal("a switched-off leveled requirement must also stop strengthening the synergy"));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aSynergyWithNothingToAverageFallsBackToTheWheelBreadth(GameTestHelper helper) {

        String labor = Concepts.MINE_LABOR;
        String fistMutation = Concepts.MUTATION_FIST;
        PlayerAdaption narrow = empty();
        narrow.levels.put(labor, PlayerAdaption.MAX_LEVEL);
        narrow.adapted.add(fistMutation);
        narrow.invalidateAdaptCount();

        PlayerAdaption broad = empty();
        broad.levels.put(labor, PlayerAdaption.MAX_LEVEL);
        broad.adapted.add(fistMutation);
        for (int i = 0; i < 60; i++) {
            broad.adapted.add("Filler_" + i);
        }
        broad.invalidateAdaptCount();

        helper.assertTrue(Synergies.satisfied(narrow, Synergies.ASTRAL_MINE), Component.literal("a maxed Mine_Labor plus the fist lights Astral Mine"));

        double narrowStrength = SynergyEffects.strengthOf(narrow, Synergies.ASTRAL_MINE);
        double narrowExpected = 1.0 + 3.0 * (narrow.getAdaptCount() / 60.0);
        helper.assertTrue(Math.abs(narrowStrength - narrowExpected) < 1e-9, Component.literal("with every requirement a gate rather than a level, the strength falls back to how much "
                        + "the wheel knows: " + narrow.getAdaptCount() + " adaptations is "
                        + narrowExpected + ", not " + narrowStrength));

        PlayerAdaption padded = empty();
        padded.adapted.add(fistMutation);
        padded.adapted.add(labor);
        for (int i = 0; i < 10; i++) {
            padded.adapted.add("Filler_" + i);
        }
        padded.invalidateAdaptCount();
        helper.assertTrue(SynergyEffects.strengthOf(padded, Synergies.ASTRAL_MINE)
                        > narrowStrength, Component.literal("and ten unrelated adaptations elsewhere on the wheel still make it stronger, because "
                        + "the fallback counts the whole wheel rather than the synergy's own members"));

        helper.assertTrue(Math.abs(SynergyEffects.strengthOf(broad, Synergies.ASTRAL_MINE) - 4.0) < 1e-9, Component.literal("and 60 adaptations elsewhere on the wheel reach the 4.0 ceiling"));
        helper.succeed();
    }
}