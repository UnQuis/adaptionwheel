package ru.adaptionwheel.item;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.adaptionwheel.AdaptionWheel;

import java.util.List;

public final class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AdaptionWheel.MODID);

    public static final DeferredItem<Item> MAHORAGA_WHEEL_WOOD =
            ITEMS.registerItem("mahoraga_wheel_wood", Item::new, new Item.Properties());

    public static final DeferredItem<MahoragaWheelItem> MAHORAGA_WHEEL =
            ITEMS.registerItem("mahoraga_wheel", p -> new MahoragaWheelItem(p.stacksTo(1)), new Item.Properties());

    public static final DeferredItem<AllAdaptionItem> ALL_ADAPTION =
            ITEMS.registerItem("all_adaption", p -> new AllAdaptionItem(p.stacksTo(1)), new Item.Properties());

    // ToolMaterial.applySwordProperties asks for the bootstrap registration lookup, which is
    // frozen by the time deferred items are built. Spell out the same netherite-sword values
    // with direct holders instead.
    public static final DeferredItem<SwordOfExterminationItem> SWORD_OF_EXTERMINATION =
            ITEMS.registerItem("sword_of_extermination", SwordOfExterminationItem::new,
                    new Item.Properties()
                            .stacksTo(1)
                            .rarity(Rarity.EPIC)
                            .fireResistant()
                            .durability(2031)
                            .attributes(ItemAttributeModifiers.builder()
                                    .add(Attributes.ATTACK_DAMAGE,
                                            new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 16.0,
                                                    AttributeModifier.Operation.ADD_VALUE),
                                            EquipmentSlotGroup.MAINHAND)
                                    .add(Attributes.ATTACK_SPEED,
                                            new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4,
                                                    AttributeModifier.Operation.ADD_VALUE),
                                            EquipmentSlotGroup.MAINHAND)
                                    .build())
                            .component(DataComponents.WEAPON, new Weapon(1))
                            .component(DataComponents.TOOL, new Tool(
                                    List.of(Tool.Rule.minesAndDrops(
                                            HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0F)),
                                    1.0F, 2, false))
                            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE));

    private ModItems() {
    }
}
