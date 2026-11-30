package ru.adaptionwheel.test;

import ru.adaptionwheel.test.compat.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import ru.adaptionwheel.test.compat.GameTestHolder;
import ru.adaptionwheel.test.compat.PrefixGameTestTemplate;
import ru.adaptionwheel.entity.DiscipleEntity;

@GameTestHolder(ru.adaptionwheel.AdaptionWheel.MODID)
@PrefixGameTestTemplate(false)
public class DiscipleTests {

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void scalingIsMonotonicAndBounded(GameTestHelper helper) {
        double lastHealth = 0.0D;
        double lastDamage = 0.0D;
        for (int count = 0; count <= 500; count++) {
            int scaled = DiscipleEntity.scaledAdaptations(count);
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, scaled >= 0 && scaled <= DiscipleEntity.SCALING_CAP,
                    "scaling escaped its bounds at " + count + " adaptations: " + scaled);
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DiscipleEntity.healthFor(count) >= lastHealth,
                    "a Disciple got weaker going from " + (count - 1) + " to " + count);
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DiscipleEntity.damageFor(count) >= lastDamage,
                    "a Disciple hit weaker going from " + (count - 1) + " to " + count);
            lastHealth = DiscipleEntity.healthFor(count);
            lastDamage = DiscipleEntity.damageFor(count);
        }
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aFreshPlayerFacesAnOrdinaryMob(GameTestHelper helper) {

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DiscipleEntity.healthFor(0) <= 25.0D,
                "an unadapted player must not meet a boss, got " + DiscipleEntity.healthFor(0));
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DiscipleEntity.damageFor(0) <= 5.0D,
                "an unadapted player must be able to survive a hit, got "
                        + DiscipleEntity.damageFor(0));
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DiscipleEntity.armourFor(0) == 0.0D,
                "an unadapted player must not meet a wall, got " + DiscipleEntity.armourFor(0));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theCapStopsTheFightBecomingImpossible(GameTestHelper helper) {

        double capped = DiscipleEntity.healthFor(DiscipleEntity.SCALING_CAP);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DiscipleEntity.healthFor(DiscipleEntity.SCALING_CAP + 1) == capped,
                "health kept scaling past the cap");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DiscipleEntity.healthFor(100000) == capped,
                "an absurd adaptation count must clamp to the same value as the cap");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, capped > DiscipleEntity.healthFor(0),
                "the cap must still be a real increase over an unadapted player");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void learningIsCumulativeButBounded(GameTestHelper helper) {

        float resistance = 0.0F;
        for (int hit = 0; hit < 50; hit++) {
            resistance = DiscipleEntity.nextResistance(resistance, true);
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, resistance >= 0.0F && resistance <= 1.0F,
                    "resistance left the legal range on hit " + hit + ": " + resistance);
        }

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, resistance < 1.0F,
                "it must still take some damage after fifty hits, resistance was " + resistance);
        float fresh = DiscipleEntity.nextResistance(resistance, false);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, fresh < resistance,
                "a new damage type must reset the resistance, got " + fresh + " from " + resistance);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, fresh > 0.0F,
                "even a new damage type is partly shrugged off, or there is no adapting at all");
        helper.succeed();
    }
}
