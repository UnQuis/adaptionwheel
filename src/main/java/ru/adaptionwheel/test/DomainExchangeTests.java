package ru.adaptionwheel.test;

import ru.adaptionwheel.test.compat.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import ru.adaptionwheel.test.compat.GameTestHolder;
import ru.adaptionwheel.test.compat.PrefixGameTestTemplate;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.category.Concepts;
import ru.adaptionwheel.data.Extras;
import ru.adaptionwheel.data.PlayerAdaption;
import ru.adaptionwheel.server.DomainExchange;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

@GameTestHolder(AdaptionWheel.MODID)
@PrefixGameTestTemplate(false)
public class DomainExchangeTests {

    private static PlayerAdaption empty() {
        return new PlayerAdaption(new HashMap<>(), List.of(), List.of(), List.of(), List.of(),
                new HashMap<>(), new HashMap<>(), 0, 0, 0, false, 0f, 0f, false, 0, Extras.EMPTY);
    }

    private static PlayerAdaption holding(String... concepts) {
        PlayerAdaption data = empty();
        for (String concept : concepts) {
            data.adapted.add(concept);
        }
        return data;
    }

    private static PlayerAdaption levelled(String concept, int level) {
        PlayerAdaption data = empty();
        data.levels.put(concept, level);
        return data;
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void everyRecipeSellsSomething(GameTestHelper helper) {
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !DomainExchange.offerings().isEmpty(),
                "the stone was left with no price list, so it would open and show nothing at all");
        for (Item item : DomainExchange.offerings()) {
            DomainExchange.Recipe recipe = DomainExchange.recipeFor(item);
            List<String> pool = DomainExchange.candidates(empty(), recipe);
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !pool.isEmpty(),
                    "the recipe for " + item + " offers nothing at all. Either a selector names a"
                            + " concept that does not exist, or it names a family whose concepts are"
                            + " minted at runtime and so are absent from the registry this walks.");
        }
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void anItemNarrowsRatherThanNames(GameTestHelper helper) {
        DomainExchange.Recipe feather = DomainExchange.recipeFor(Items.FEATHER);
        List<String> levitation = DomainExchange.candidates(empty(), feather);

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, levitation.contains(ru.adaptionwheel.category.Concepts.debuff(net.minecraft.world.effect.MobEffects.LEVITATION)),
                "a feather must buy levitation, got " + levitation);

        DomainExchange.Recipe star = DomainExchange.recipeFor(Items.NETHER_STAR);
        List<String> damageTypes = DomainExchange.candidates(empty(), star);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, damageTypes.size() > 1,
                "a nether star narrows to the damage-type family, so it must offer a choice rather"
                        + " than one answer");
        for (String concept : damageTypes) {
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, concept.startsWith("Type_"),
                    "a nether star must only ever offer damage types, got " + concept);
        }
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !damageTypes.contains(ru.adaptionwheel.category.Concepts.debuff(net.minecraft.world.effect.MobEffects.LEVITATION)),
                "a nether star must not leak outside the family it names");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theStoneNeverSellsWhatTheWheelAlreadyHas(GameTestHelper helper) {
        DomainExchange.Recipe star = DomainExchange.recipeFor(Items.NETHER_STAR);
        List<String> all = DomainExchange.candidates(empty(), star);
        String bought = all.get(0);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !DomainExchange.candidates(holding(bought), star).contains(bought),
                "an adaptation already held must not be on offer -- it would cost items for nothing");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !DomainExchange.candidates(levelled(bought, 3), star).contains(bought),
                "a partially levelled adaptation must not be on offer either; the stone sells whole"
                        + " concepts, not the next rung");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void nothingIsEverFree(GameTestHelper helper) {

        String[] cheapestPossible = {
                Concepts.ENV_LIQUID, Concepts.ENV_VOID, Concepts.MOVE_HONEY,
                Concepts.DEBUFF_PREFIX + "levitation", Concepts.COMBAT_SHIELD_LOCK,
                Concepts.PERCEP_STEADY_GAZE,
        };
        for (String concept : cheapestPossible) {
            int price = DomainExchange.priceFor(concept);
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, price >= 1,
                    concept + " costs " + price + " -- an exchange must never be free");
        }

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.priceFor(Concepts.ENV_LIQUID) == 1,
                "a one-time adaptation is the cheapest thing there is");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.priceFor(Concepts.ENV_FIRE) == 1,
                "fire is a one-time adaptation now, not an eight-level one");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.priceFor("Type_WITHER") == 2,
                "a leveled adaptation costs more than a one-time");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.priceFor("Drop_NPC_minecraft:zombie") == 3,
                "what a mob drops is worth more than a damage type");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.priceFor("Existence_minecraft:ender_dragon") == 4,
                "a boss is the most expensive thing on offer");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.priceFor("Mutation_Thermal") == 4,
                "a milestone is priced with the bosses");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.priceFor(null) == 0,
                "no concept, no price -- and 0 must not leak into an exchange with nothing selected");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theItemIsAPriceAndNotJustAKey(GameTestHelper helper) {

        for (Item item : DomainExchange.offerings()) {
            DomainExchange.Recipe recipe = DomainExchange.recipeFor(item);
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, recipe.itemsPerTrade() >= 1,
                    item + " costs nothing per trade; an exchange must always cost something");
        }

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.recipeFor(Items.FEATHER).itemsPerTrade() == 1,
                "the feather is the cheapest offering and must say so");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.recipeFor(Items.NETHER_STAR).itemsPerTrade()
                        > DomainExchange.recipeFor(Items.FEATHER).itemsPerTrade(),
                "the catch-all, which offers every registered damage type, must cost more than a feather"
                        + " that offers one");

        DomainExchange.register(Items.REDSTONE, 0, Concepts.ENV_FIRE);
        try {
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.recipeFor(Items.REDSTONE).itemsPerTrade() == 1,
                    "a zero rate must clamp to one, not make the trade free");
        } finally {
            DomainExchange.unregister(Items.REDSTONE);
        }
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theDeapestPriceTracksThePool(GameTestHelper helper) {

        List<String> cheap = DomainExchange.candidates(empty(),
                DomainExchange.recipeFor(Items.FEATHER));
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.dearestPrice(cheap) == 1,
                "levitation is one level and must read as one");
        List<String> broad = DomainExchange.candidates(empty(),
                DomainExchange.recipeFor(Items.NETHER_STAR));
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.dearestPrice(broad) == 2,
                "damage types are two levels and must read as two");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.dearestPrice(List.of()) == 0,
                "an empty pool has nothing to scale against");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theStoneNeverSellsAdversity(GameTestHelper helper) {

        DomainExchange.register(Items.REDSTONE, 1, "ADBERSITY", Concepts.ENV_FIRE);
        try {
            List<String> pool = DomainExchange.candidates(empty(), DomainExchange.recipeFor(Items.REDSTONE));
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !pool.contains(Concepts.ADVERSITY),
                    "the stone must never be a way to acquire adversity");
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, pool.contains(Concepts.ENV_FIRE),
                    "the rest of that recipe must still sell, or the guard removed too much");
        } finally {
            DomainExchange.unregister(Items.REDSTONE);
        }
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theOrderIsTheDocumentedOne(GameTestHelper helper) {

        DomainExchange.Recipe star = DomainExchange.recipeFor(Items.NETHER_STAR);
        PlayerAdaption data = empty();
        List<String> pool = DomainExchange.candidates(data, star);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, pool.size() > 1, "this needs a pool with more than one entry to mean"
                + " anything");

        for (int i = 1; i < pool.size(); i++) {
            String previous = pool.get(i - 1);
            String current = pool.get(i);
            ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, compare(previous, current) <= 0,
                    "pool must be sorted, but " + previous + " came before " + current
                            + " out of order");
        }
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !pool.contains(Concepts.ADVERSITY), "and it must never contain adversity");
        helper.succeed();
    }

    /** Mirrors DomainExchange.orderingFor(): domain name, then concept name. */
    private static int compare(String a, String b) {
        int domain = DomainExchange.domainOf(a).name().compareTo(DomainExchange.domainOf(b).name());
        return domain != 0 ? domain : a.compareTo(b);
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theMenuIsLaidOutWhereTheScreenExpects(GameTestHelper helper) {

        net.minecraft.world.entity.player.Inventory inventory =
                new net.minecraft.world.entity.player.Inventory(null, new net.minecraft.world.entity.EntityEquipment());
        ru.adaptionwheel.menu.ResonanceAltarMenu menu = new ru.adaptionwheel.menu.ResonanceAltarMenu(
                1, inventory, net.minecraft.core.BlockPos.ZERO);

        int size = menu.slots.size();
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, size == 38,
                "two input slots plus a 27+9 player grid, got " + size);

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, menu.slots.get(ru.adaptionwheel.menu.TradeMenu.OFFER_SLOT).x
                        == ru.adaptionwheel.menu.TradeMenu.OFFER_X
                        && menu.slots.get(ru.adaptionwheel.menu.TradeMenu.OFFER_SLOT).y
                        == ru.adaptionwheel.menu.TradeMenu.OFFER_Y,
                "the offering slot must sit where the screen draws its well, or the item renders"
                        + " outside its own square");

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, menu.slots.get(ru.adaptionwheel.menu.TradeMenu.WHEEL_SLOT).x
                        == ru.adaptionwheel.menu.TradeMenu.WHEEL_X
                        && menu.slots.get(ru.adaptionwheel.menu.TradeMenu.WHEEL_SLOT).y
                        == ru.adaptionwheel.menu.TradeMenu.WHEEL_Y,
                "the wheel slot must sit where the screen draws its well and its cross");

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, menu.slots.get(size - 1).y
                        == ru.adaptionwheel.menu.TradeMenu.INV_Y + 58,
                "the hotbar must end at inventory Y plus 58; anything else means a quick-move"
                        + " bound is about to index past the slot list");

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, ru.adaptionwheel.menu.TradeMenu.BUTTON_Y + ru.adaptionwheel.menu.TradeMenu.BUTTON_H
                        <= ru.adaptionwheel.menu.TradeMenu.INV_Y,
                "the custom controls must finish above the player's own inventory, or they are drawn"
                        + " underneath it");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, ru.adaptionwheel.menu.TradeMenu.LIST_Y + ru.adaptionwheel.menu.TradeMenu.LIST_H
                        <= ru.adaptionwheel.menu.TradeMenu.BUTTON_Y,
                "the candidate list must finish above the button");

        net.minecraft.world.item.ItemStack dirt =
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT);
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, menu.slots.get(ru.adaptionwheel.menu.TradeMenu.OFFER_SLOT).mayPlace(dirt),
                "the offering slot must accept any stack; what it buys is decided by the recipe");
        ru.adaptionwheel.test.compat.TestCompat.assertFalse(helper, menu.slots.get(ru.adaptionwheel.menu.TradeMenu.WHEEL_SLOT).mayPlace(dirt),
                "the wheel slot must reject anything that is not a wheel");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, menu.slots.get(ru.adaptionwheel.menu.TradeMenu.WHEEL_SLOT).mayPlace(
                        new net.minecraft.world.item.ItemStack(ru.adaptionwheel.item.ModItems.MAHORAGA_WHEEL.get())),
                "and must accept the wheel");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aNullRecipeSellsNothing(GameTestHelper helper) {
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.recipeFor(net.minecraft.world.item.ItemStack.EMPTY) == null,
                "an empty slot is not an offering");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.recipeFor(new net.minecraft.world.item.ItemStack(Items.DIRT)) == null,
                "dirt is not an offering, and must read as null rather than as an empty recipe");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, DomainExchange.candidates(empty(), null).isEmpty(),
                "a null recipe must give an empty pool, not a crash");
        helper.succeed();
    }
}
