package ru.adaptionwheel.test;

import ru.adaptionwheel.test.compat.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import ru.adaptionwheel.test.compat.GameTestHolder;
import ru.adaptionwheel.test.compat.PrefixGameTestTemplate;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.data.PlayerAdaption;
import ru.adaptionwheel.item.ModItems;
import ru.adaptionwheel.server.AdaptionEvents;

import java.util.List;

@GameTestHolder(AdaptionWheel.MODID)
@PrefixGameTestTemplate(false)
public class TradeWheelDataTests {

    private static final List<String> EXISTING = List.of(
            "Type_Magic", "Env_Lava", "Contact_minecraft:zombie", "Offense_NPC_minecraft:skeleton");

    private static PlayerAdaption progressed() {
        PlayerAdaption data = new PlayerAdaption();
        for (String concept : EXISTING) {
            data.levels.put(concept, PlayerAdaption.MAX_LEVEL);
        }
        data.adapted.add("Env_Void");
        data.killCounts.put("Drop_NPC_minecraft:chicken", 40);
        data.invalidateAdaptCount();
        return data;
    }

    private static ItemStack wheel(PlayerAdaption data) {
        ItemStack stack = new ItemStack(ModItems.MAHORAGA_WHEEL.get());
        AdaptionEvents.saveToStack(stack, data);
        return stack;
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theStateATradeReadsComesOffTheStack(GameTestHelper helper) {
        PlayerAdaption onWheel = progressed();
        ItemStack stack = wheel(onWheel);

        PlayerAdaption elsewhere = new PlayerAdaption();

        PlayerAdaption read = AdaptionEvents.readFrom(stack);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, read.level("Type_Magic") == PlayerAdaption.MAX_LEVEL,
                "a fed wheel must report its own Type_Magic, got " + read.level("Type_Magic"));
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, read.level("Contact_minecraft:zombie") == PlayerAdaption.MAX_LEVEL,
                "and its own Contact_minecraft:zombie");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, read.isAdapted("Env_Void"), "and its own one-time adaptations");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, read.kills("Drop_NPC_minecraft:chicken") == 40,
                "and its own kill counts, which is what a drop-rate adaptation is derived from");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, read != elsewhere,
                "readFrom must hand back a detached state; sharing one would put two wheels' data"
                        + " in the same object");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void buyingOneKeepsTheRestOfTheWheel(GameTestHelper helper) {
        ItemStack stack = wheel(progressed());

        PlayerAdaption fed = AdaptionEvents.readFrom(stack);
        fed.levels.put("Type_WITHER", PlayerAdaption.MAX_LEVEL);
        AdaptionEvents.saveToStack(stack, fed);

        PlayerAdaption after = AdaptionEvents.readFrom(stack);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, after.level("Type_WITHER") == PlayerAdaption.MAX_LEVEL,
                "the adaptation just bought must be on the wheel");
        for (String concept : EXISTING) {
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, after.level(concept) == PlayerAdaption.MAX_LEVEL,
                    concept + " was on the wheel before the purchase and must still be there;"
                            + " losing it was the reported bug");
        }
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, after.isAdapted("Env_Void"),
                "and the one-time adaptations survive too, not just the leveled ones");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, after.kills("Drop_NPC_minecraft:chicken") == 40,
                "and the kill counts, since a drop-rate adaptation is derived from them");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, after.getAdaptCount() == EXISTING.size() + 2,
                "the wheel's adapt count must have grown by exactly one, got " + after.getAdaptCount());
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void anEmptySlotIsAnEmptyState(GameTestHelper helper) {
        PlayerAdaption read = AdaptionEvents.readFrom(ItemStack.EMPTY);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, read.getAdaptCount() == 0, "nothing fed, nothing adapted");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, read.level("Type_Magic") == 0, "and no levels invented out of thin air");

        PlayerAdaption bare = AdaptionEvents.readFrom(new ItemStack(ModItems.MAHORAGA_WHEEL.get()));
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, bare.getAdaptCount() == 0, "a fresh wheel starts empty, not corrupt");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void equippingKeepsWhatThePlayerAlreadyHad(GameTestHelper helper) {
        PlayerAdaption attachment = new PlayerAdaption();
        attachment.levels.put("Type_Magic", PlayerAdaption.MAX_LEVEL);
        attachment.adapted.add("Mutation_Flight");
        attachment.adapted.add("Debuff_minecraft:levitation");
        attachment.killCounts.put("Drop_NPC_minecraft:chicken", 12);
        attachment.invalidateAdaptCount();

        PlayerAdaption onWheel = new PlayerAdaption();
        onWheel.levels.put("Contact_minecraft:phantom", PlayerAdaption.MAX_LEVEL);
        onWheel.adapted.add("Env_Void");
        onWheel.invalidateAdaptCount();
        ru.adaptionwheel.data.WheelData.fromPlayer(onWheel).loadInto(attachment);

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, attachment.level("Type_Magic") == PlayerAdaption.MAX_LEVEL,
                "a grant made while the wheel was off must survive equipping it; loadInto used to clear"
                        + " every collection first, which silently threw those adaptations away");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, attachment.isAdapted("Mutation_Flight"),
                "and Mutation_Flight with them, which is why Flight never took effect");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, attachment.isAdapted("Debuff_minecraft:levitation"),
                "and the levitation adaptation, the third of Flight's conditions");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, attachment.kills("Drop_NPC_minecraft:chicken") == 12,
                "and the kill counts, which a Drop_NPC_ level is derived from");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, attachment.level("Contact_minecraft:phantom") == PlayerAdaption.MAX_LEVEL,
                "while what the wheel itself carried comes across too");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, attachment.isAdapted("Env_Void"),
                "including its one-time adaptations");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void loadingNeverLowersAConceptOrDuplicatesATask(GameTestHelper helper) {
        PlayerAdaption attachment = new PlayerAdaption();
        attachment.levels.put("Type_Magic", 7);
        attachment.killCounts.put("Drop_NPC_minecraft:zombie", 30);
        attachment.tasks.add(new ru.adaptionwheel.data.AdaptionTask("Env_Lava", 40, 100));
        attachment.invalidateAdaptCount();

        PlayerAdaption weaker = new PlayerAdaption();
        weaker.levels.put("Type_Magic", 2);
        weaker.killCounts.put("Drop_NPC_minecraft:zombie", 5);
        weaker.tasks.add(new ru.adaptionwheel.data.AdaptionTask("Env_Lava", 10, 100));
        weaker.tasks.add(new ru.adaptionwheel.data.AdaptionTask("Env_Void", 10, 100));
        weaker.invalidateAdaptCount();
        ru.adaptionwheel.data.WheelData.fromPlayer(weaker).loadInto(attachment);

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, attachment.level("Type_Magic") == 7,
                "a merge takes the higher level, so handing a wheel over cannot walk a concept backwards,"
                        + " got " + attachment.level("Type_Magic"));
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, attachment.kills("Drop_NPC_minecraft:zombie") == 30,
                "kill counts must not fall either, or a Drop_NPC_ adaptation would regress");
        int envLava = 0;
        int total = 0;
        for (ru.adaptionwheel.data.AdaptionTask task : attachment.tasks) {
            if (task.concept.equals("Env_Lava")) {
                envLava++;
            }
            total++;
        }
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, envLava == 1,
                "one analysis per concept, or the same task completes twice and pays out twice;"
                        + " found " + envLava);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, total == 2, "and the task the wheel carried is still added, got " + total);
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theKillsADropPurchasePaysForAreTheOnesTheTableAsksFor(GameTestHelper helper) {
        int max = PlayerAdaption.MAX_LEVEL;
        int wanted = (int) Math.ceil(ru.adaptionwheel.config.AdaptionConfig.lootKills(max));
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, wanted > 0, "maxing a drop-rate adaptation must cost some kills, got " + wanted);

        PlayerAdaption fed = AdaptionEvents.readFrom(ItemStack.EMPTY);
        fed.killCounts.merge("Drop_NPC_minecraft:zombie", wanted, Integer::sum);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, ru.adaptionwheel.config.AdaptionConfig.dropLevelFromKills(fed.kills(
                        "Drop_NPC_minecraft:zombie")) == max,
                "paying those kills must reach max through the ordinary rule, or the altar would be"
                        + " inventing a second way to reach the same number");
        helper.succeed();
    }
}
