package ru.adaptionwheel.test;

import ru.adaptionwheel.test.compat.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.adaptionwheel.test.compat.GameTestHolder;
import ru.adaptionwheel.test.compat.PrefixGameTestTemplate;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.category.Concepts;
import ru.adaptionwheel.data.PlayerAdaption;
import ru.adaptionwheel.server.CacheService;

@GameTestHolder(AdaptionWheel.MODID)
@PrefixGameTestTemplate(false)
public class ToggleAndCacheTests {

    private static PlayerAdaption empty() {
        return new PlayerAdaption();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aDisabledConceptReadsAsZeroAndInactive(GameTestHelper helper) {

        PlayerAdaption data = empty();
        data.levels.put(Concepts.type(ru.adaptionwheel.category.AdaptionCategory.FIRE), 5);
        data.adapted.add(Concepts.ENV_LAVA);

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.level(Concepts.type(ru.adaptionwheel.category.AdaptionCategory.FIRE)) == 5, "the level is still stored");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.isAdapted(Concepts.ENV_LAVA), "the adaptation is still stored");

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.toggleEnabled(Concepts.type(ru.adaptionwheel.category.AdaptionCategory.FIRE)) == false, "the first toggle turns it off");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.toggleEnabled(Concepts.ENV_LAVA) == false, "one-time adaptations toggle too");

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.level(Concepts.type(ru.adaptionwheel.category.AdaptionCategory.FIRE)) == 5, "turning it off does not forget the level");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.isAdapted(Concepts.ENV_LAVA), "turning it off does not forget the adaptation");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.levelOrZero(Concepts.type(ru.adaptionwheel.category.AdaptionCategory.FIRE)) == 0, "effects read zero while it is off");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !data.active(Concepts.ENV_LAVA), "effects see it as inactive while it is off");

        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aSecondToggleTurnsItBackOn(GameTestHelper helper) {

        PlayerAdaption data = empty();
        data.levels.put(Concepts.type(ru.adaptionwheel.category.AdaptionCategory.FIRE), 5);
        data.toggleEnabled(Concepts.type(ru.adaptionwheel.category.AdaptionCategory.FIRE));
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.toggleEnabled(Concepts.type(ru.adaptionwheel.category.AdaptionCategory.FIRE)), "the second toggle turns it back on");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.levelOrZero(Concepts.type(ru.adaptionwheel.category.AdaptionCategory.FIRE)) == 5, "and the level reads again");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theCacheIsFiftySlotsWideAndKeepsWhatIsInIt(GameTestHelper helper) {

        PlayerAdaption data = empty();
        data.cache.add(new ItemStack(Items.DIAMOND, 7));
        data.cache.add(new ItemStack(Items.EMERALD, 3));

        CacheService.pad(data);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.cache.size() == CacheService.SLOTS, "padding brings it to the full width");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.cache.get(0).is(Items.DIAMOND) && data.cache.get(0).getCount() == 7,
                "the first stack is untouched");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.cache.get(1).is(Items.EMERALD) && data.cache.get(1).getCount() == 3,
                "the second stack is untouched");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.cache.get(2).isEmpty(), "and the rest are empty slots");

        data.cache.set(0, ItemStack.EMPTY);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.cache.get(1).is(Items.EMERALD), "emptying one slot leaves the others alone");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aShortCacheGrowsWithoutLosingStacks(GameTestHelper helper) {

        PlayerAdaption data = empty();
        data.cache.add(new ItemStack(Items.NETHERITE_INGOT, 2));
        data.cache.add(new ItemStack(Items.GOLD_INGOT, 64));

        CacheService.pad(data);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.cache.size() == CacheService.SLOTS, "it grows to the full width");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.cache.get(0).is(Items.NETHERITE_INGOT), "the first stack survives");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, data.cache.get(1).is(Items.GOLD_INGOT) && data.cache.get(1).getCount() == 64,
                "a full stack keeps its count");
        helper.succeed();
    }
}