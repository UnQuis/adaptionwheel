package ru.adaptionwheel.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import ru.adaptionwheel.AdaptionWheel;

public final class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, AdaptionWheel.MODID);

    public static final RegistryObject<Item> MAHORAGA_WHEEL_WOOD =
            ITEMS.register("mahoraga_wheel_wood", () -> new Item(new Item.Properties()));

    public static final RegistryObject<MahoragaWheelItem> MAHORAGA_WHEEL =
            ITEMS.register("mahoraga_wheel", () -> new MahoragaWheelItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<AllAdaptionItem> ALL_ADAPTION =
            ITEMS.register("all_adaption", () -> new AllAdaptionItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<SwordOfExterminationItem> SWORD_OF_EXTERMINATION =
            ITEMS.register("sword_of_extermination", () ->
                    new SwordOfExterminationItem(Tiers.NETHERITE, new Item.Properties()
                            .stacksTo(1)
                            .rarity(Rarity.EPIC)
                            .fireResistant()));

    private ModItems() {
    }
}
