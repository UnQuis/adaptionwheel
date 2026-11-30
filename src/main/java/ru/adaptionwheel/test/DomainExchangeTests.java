package ru.adaptionwheel.test;
import net.minecraft.network.chat.Component;

import ru.adaptionwheel.compat.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import ru.adaptionwheel.compat.gametest.GameTestHolder;
import ru.adaptionwheel.compat.gametest.PrefixGameTestTemplate;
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
        helper.assertTrue(!DomainExchange.offerings().isEmpty(), Component.literal("the stone was left with no price list, so it would open and show nothing at all"));
        for (Item item : DomainExchange.offerings()) {
            DomainExchange.Recipe recipe = DomainExchange.recipeFor(item);
            List<String> pool = DomainExchange.candidates(empty(), recipe);
            helper.assertTrue(!pool.isEmpty(), Component.literal("the recipe for " + item + " offers nothing at all. Either a selector names a"
                            + " concept that does not exist, or it names a family whose concepts are"
                            + " minted at runtime and so are absent from the registry this walks."));
        }
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void anItemNarrowsRatherThanNames(GameTestHelper helper) {
        DomainExchange.Recipe feather = DomainExchange.recipeFor(Items.FEATHER);
        List<String> levitation = DomainExchange.candidates(empty(), feather);

        helper.assertTrue(levitation.contains(ru.adaptionwheel.category.Concepts.debuff(net.minecraft.world.effect.MobEffects.LEVITATION)), Component.literal("a feather must buy levitation, got " + levitation));

        DomainExchange.Recipe star = DomainExchange.recipeFor(Items.NETHER_STAR);
        List<String> damageTypes = DomainExchange.candidates(empty(), star);
        helper.assertTrue(damageTypes.size() > 1, Component.literal("a nether star narrows to the damage-type family, so it must offer a choice rather"
                        + " than one answer"));
        for (String concept : damageTypes) {
            helper.assertTrue(concept.startsWith("Type_"), Component.literal("a nether star must only ever offer damage types, got " + concept));
        }
        helper.assertTrue(!damageTypes.contains(ru.adaptionwheel.category.Concepts.debuff(net.minecraft.world.effect.MobEffects.LEVITATION)), Component.literal("a nether star must not leak outside the family it names"));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theStoneNeverSellsWhatTheWheelAlreadyHas(GameTestHelper helper) {
        DomainExchange.Recipe star = DomainExchange.recipeFor(Items.NETHER_STAR);
        List<String> all = DomainExchange.candidates(empty(), star);
        String bought = all.get(0);
        helper.assertTrue(!DomainExchange.candidates(holding(bought), star).contains(bought), Component.literal("an adaptation already held must not be on offer -- it would cost items for nothing"));
        helper.assertTrue(!DomainExchange.candidates(levelled(bought, 3), star).contains(bought), Component.literal("a partially levelled adaptation must not be on offer either; the stone sells whole"
                        + " concepts, not the next rung"));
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
            helper.assertTrue(price >= 1, Component.literal(concept + " costs " + price + " -- an exchange must never be free"));
        }

        helper.assertTrue(DomainExchange.priceFor(Concepts.ENV_LIQUID) == 1, Component.literal("a one-time adaptation is the cheapest thing there is"));
        helper.assertTrue(DomainExchange.priceFor(Concepts.ENV_FIRE) == 1, Component.literal("fire is a one-time adaptation now, not an eight-level one"));
        helper.assertTrue(DomainExchange.priceFor("Type_WITHER") == 2, Component.literal("a leveled adaptation costs more than a one-time"));
        helper.assertTrue(DomainExchange.priceFor("Drop_NPC_minecraft:zombie") == 3, Component.literal("what a mob drops is worth more than a damage type"));
        helper.assertTrue(DomainExchange.priceFor("Existence_minecraft:ender_dragon") == 4, Component.literal("a boss is the most expensive thing on offer"));
        helper.assertTrue(DomainExchange.priceFor("Mutation_Thermal") == 4, Component.literal("a milestone is priced with the bosses"));
        helper.assertTrue(DomainExchange.priceFor(null) == 0, Component.literal("no concept, no price -- and 0 must not leak into an exchange with nothing selected"));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theItemIsAPriceAndNotJustAKey(GameTestHelper helper) {

        for (Item item : DomainExchange.offerings()) {
            DomainExchange.Recipe recipe = DomainExchange.recipeFor(item);
            helper.assertTrue(recipe.itemsPerTrade() >= 1, Component.literal(item + " costs nothing per trade; an exchange must always cost something"));
        }

        helper.assertTrue(DomainExchange.recipeFor(Items.FEATHER).itemsPerTrade() == 1, Component.literal("the feather is the cheapest offering and must say so"));
        helper.assertTrue(DomainExchange.recipeFor(Items.NETHER_STAR).itemsPerTrade()
                        > DomainExchange.recipeFor(Items.FEATHER).itemsPerTrade(), Component.literal("the catch-all, which offers every registered damage type, must cost more than a feather"
                        + " that offers one"));

        DomainExchange.register(Items.REDSTONE, 0, Concepts.ENV_FIRE);
        try {
            helper.assertTrue(DomainExchange.recipeFor(Items.REDSTONE).itemsPerTrade() == 1, Component.literal("a zero rate must clamp to one, not make the trade free"));
        } finally {
            DomainExchange.unregister(Items.REDSTONE);
        }
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theDeapestPriceTracksThePool(GameTestHelper helper) {

        List<String> cheap = DomainExchange.candidates(empty(),
                DomainExchange.recipeFor(Items.FEATHER));
        helper.assertTrue(DomainExchange.dearestPrice(cheap) == 1, Component.literal("levitation is one level and must read as one"));
        List<String> broad = DomainExchange.candidates(empty(),
                DomainExchange.recipeFor(Items.NETHER_STAR));
        helper.assertTrue(DomainExchange.dearestPrice(broad) == 2, Component.literal("damage types are two levels and must read as two"));
        helper.assertTrue(DomainExchange.dearestPrice(List.of()) == 0, Component.literal("an empty pool has nothing to scale against"));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void theStoneNeverSellsAdversity(GameTestHelper helper) {

        DomainExchange.register(Items.REDSTONE, 1, "ADBERSITY", Concepts.ENV_FIRE);
        try {
            List<String> pool = DomainExchange.candidates(empty(), DomainExchange.recipeFor(Items.REDSTONE));
            helper.assertTrue(!pool.contains(Concepts.ADVERSITY), Component.literal("the stone must never be a way to acquire adversity"));
            helper.assertTrue(pool.contains(Concepts.ENV_FIRE), Component.literal("the rest of that recipe must still sell, or the guard removed too much"));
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
        helper.assertTrue(pool.size() > 1, Component.literal("this needs a pool with more than one entry to mean"
                + " anything"));

        for (int i = 1; i < pool.size(); i++) {
            String previous = pool.get(i - 1);
            String current = pool.get(i);
            helper.assertTrue(compare(previous, current) <= 0, Component.literal("pool must be sorted, but " + previous + " came before " + current
                            + " out of order"));
        }
        helper.assertTrue(!pool.contains(Concepts.ADVERSITY), Component.literal("and it must never contain adversity"));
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
        helper.assertTrue(size == 38, Component.literal("two input slots plus a 27+9 player grid, got " + size));

        helper.assertTrue(menu.slots.get(ru.adaptionwheel.menu.TradeMenu.OFFER_SLOT).x
                        == ru.adaptionwheel.menu.TradeMenu.OFFER_X
                        && menu.slots.get(ru.adaptionwheel.menu.TradeMenu.OFFER_SLOT).y
                        == ru.adaptionwheel.menu.TradeMenu.OFFER_Y, Component.literal("the offering slot must sit where the screen draws its well, or the item renders"
                        + " outside its own square"));

        helper.assertTrue(menu.slots.get(ru.adaptionwheel.menu.TradeMenu.WHEEL_SLOT).x
                        == ru.adaptionwheel.menu.TradeMenu.WHEEL_X
                        && menu.slots.get(ru.adaptionwheel.menu.TradeMenu.WHEEL_SLOT).y
                        == ru.adaptionwheel.menu.TradeMenu.WHEEL_Y, Component.literal("the wheel slot must sit where the screen draws its well and its cross"));

        helper.assertTrue(menu.slots.get(size - 1).y
                        == ru.adaptionwheel.menu.TradeMenu.INV_Y + 58, Component.literal("the hotbar must end at inventory Y plus 58; anything else means a quick-move"
                        + " bound is about to index past the slot list"));

        helper.assertTrue(ru.adaptionwheel.menu.TradeMenu.BUTTON_Y + ru.adaptionwheel.menu.TradeMenu.BUTTON_H
                        <= ru.adaptionwheel.menu.TradeMenu.INV_Y, Component.literal("the custom controls must finish above the player's own inventory, or they are drawn"
                        + " underneath it"));
        helper.assertTrue(ru.adaptionwheel.menu.TradeMenu.LIST_Y + ru.adaptionwheel.menu.TradeMenu.LIST_H
                        <= ru.adaptionwheel.menu.TradeMenu.BUTTON_Y, Component.literal("the candidate list must finish above the button"));

        net.minecraft.world.item.ItemStack dirt =
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT);
        helper.assertTrue(menu.slots.get(ru.adaptionwheel.menu.TradeMenu.OFFER_SLOT).mayPlace(dirt), Component.literal("the offering slot must accept any stack; what it buys is decided by the recipe"));
        helper.assertFalse(menu.slots.get(ru.adaptionwheel.menu.TradeMenu.WHEEL_SLOT).mayPlace(dirt), Component.literal("the wheel slot must reject anything that is not a wheel"));
        helper.assertTrue(menu.slots.get(ru.adaptionwheel.menu.TradeMenu.WHEEL_SLOT).mayPlace(
                        new net.minecraft.world.item.ItemStack(ru.adaptionwheel.item.ModItems.MAHORAGA_WHEEL.get())), Component.literal("and must accept the wheel"));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aNullRecipeSellsNothing(GameTestHelper helper) {
        helper.assertTrue(DomainExchange.recipeFor(net.minecraft.world.item.ItemStack.EMPTY) == null, Component.literal("an empty slot is not an offering"));
        helper.assertTrue(DomainExchange.recipeFor(new net.minecraft.world.item.ItemStack(Items.DIRT)) == null, Component.literal("dirt is not an offering, and must read as null rather than as an empty recipe"));
        helper.assertTrue(DomainExchange.candidates(empty(), null).isEmpty(), Component.literal("a null recipe must give an empty pool, not a crash"));
        helper.succeed();
    }
}
