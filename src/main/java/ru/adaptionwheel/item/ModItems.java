package ru.adaptionwheel.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.adaptionwheel.AdaptionWheel;

public final class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AdaptionWheel.MODID);

    public static final DeferredItem<Item> MAHORAGA_WHEEL_WOOD =
            ITEMS.register("mahoraga_wheel_wood", id -> new Item(props(id)));

    public static final DeferredItem<MahoragaWheelItem> MAHORAGA_WHEEL =
            ITEMS.register("mahoraga_wheel", id -> new MahoragaWheelItem(props(id).stacksTo(1)));

    public static final DeferredItem<AllAdaptionItem> ALL_ADAPTION =
            ITEMS.register("all_adaption", id -> new AllAdaptionItem(props(id).stacksTo(1)));

    public static final DeferredItem<SwordOfExterminationItem> SWORD_OF_EXTERMINATION =
            ITEMS.register("sword_of_extermination", id ->
                    new SwordOfExterminationItem(ToolMaterial.NETHERITE, props(id)
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
                    .fireResistant()
                    .component(DataComponents.UNBREAKABLE, new Unbreakable(true))));

    private ModItems() {
    }
    private static Item.Properties props(ResourceLocation id) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
    }

}
