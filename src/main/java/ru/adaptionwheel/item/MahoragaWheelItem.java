package ru.adaptionwheel.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import ru.adaptionwheel.data.ModDataComponents;
import ru.adaptionwheel.data.WheelData;

import java.util.List;

public class MahoragaWheelItem extends Item {

    public static final String WHEEL_SLOT = "wheel";

    public static boolean isWheel(net.minecraft.world.item.ItemStack stack) {
        return stack != null && (stack.is(ModItems.MAHORAGA_WHEEL.get())
                || stack.is(ModItems.MAHORAGA_WHEEL_WOOD.get()));
    }

    /**
     * The wheel in an entity's dedicated Curios slot, or null.
     *
     * <p>Read the slot directly instead of {@code findFirstCurio}/{@code isEquipped}: Curios caches
     * those answers for the current game tick, so equipping and unequipping in the same tick (a
     * command, a swap, a mob dying) leaves every wearer check stale until the next tick. The
     * dedicated slot is the only place this item can legally be worn anyway.
     */
    public static ItemStack equippedWheel(LivingEntity entity) {
        if (entity == null) {
            return null;
        }
        // No Curios runtime in this smoke/dev setup: wheel is worn in off-hand or carried.
        if (isWheel(entity.getOffhandItem())) {
            return entity.getOffhandItem();
        }
        if (entity instanceof net.minecraft.world.entity.player.Player player) {
            var inv = player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                if (isWheel(inv.getItem(i))) return inv.getItem(i);
            }
            return null;
        }
        return isWheel(entity.getMainHandItem()) ? entity.getMainHandItem() : null;
    }

    public MahoragaWheelItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("item.adaptionwheel.mahoraga_wheel.tooltip").withStyle(ChatFormatting.GOLD));
        tooltipComponents.add(Component.translatable("item.adaptionwheel.mahoraga_wheel.tooltip2").withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("item.adaptionwheel.mahoraga_wheel.tooltip3").withStyle(ChatFormatting.DARK_GRAY));
        tooltipComponents.add(Component.translatable("item.adaptionwheel.mahoraga_wheel.tooltip5").withStyle(ChatFormatting.GRAY));
        WheelData wd = ru.adaptionwheel.data.ModDataComponents.getWheelData(stack);
        if (wd != null) {
            int count = wd.adaptCount();
            if (count > 0) {
                tooltipComponents.add(Component.translatable("item.adaptionwheel.mahoraga_wheel.adaptations", count)
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }

        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            net.minecraft.client.KeyMapping menu = ru.adaptionwheel.client.AdaptionKeybinds.OPEN_SCREEN_KEY;
            if (menu != null) {
                tooltipComponents.add(Component.translatable(
                                "item.adaptionwheel.mahoraga_wheel.tooltip4",
                                menu.getTranslatedKeyMessage())
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }
}
