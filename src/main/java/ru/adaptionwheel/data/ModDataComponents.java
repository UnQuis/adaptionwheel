package ru.adaptionwheel.data;

import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** 1.20.x item components are plain NBT on the stack; one place to read and write them. */
public final class ModDataComponents {
    private static final String WHEEL_DATA_KEY = "adaptionwheel:wheel_data";
    private static final String WHEEL_SKIN_KEY = "adaptionwheel:wheel_skin";
    private static final String SWORD_MODE_KEY = "adaptionwheel:sword_mode";

    public static WheelData getWheelData(ItemStack stack) {
        if (stack == null || stack.getTag() == null || !stack.getTag().contains(WHEEL_DATA_KEY, Tag.TAG_COMPOUND)) {
            return null;
        }
        return WheelData.CODEC.parse(NbtOps.INSTANCE, stack.getTag().getCompound(WHEEL_DATA_KEY))
                .result().orElse(null);
    }

    public static boolean hasWheelData(ItemStack stack) {
        return stack != null && stack.getTag() != null && stack.getTag().contains(WHEEL_DATA_KEY, Tag.TAG_COMPOUND);
    }

    public static void setWheelData(ItemStack stack, WheelData data) {
        if (data == null) {
            if (stack.getTag() != null) stack.getTag().remove(WHEEL_DATA_KEY);
            return;
        }
        DataResult<Tag> encoded = WheelData.CODEC.encodeStart(NbtOps.INSTANCE, data);
        Tag tag = encoded.result().orElse(null);
        if (tag instanceof CompoundTag compound) stack.getOrCreateTag().put(WHEEL_DATA_KEY, compound);
    }

    public static String getWheelSkin(ItemStack stack) {
        return stack != null && stack.getTag() != null && stack.getTag().contains(WHEEL_SKIN_KEY, Tag.TAG_STRING)
                ? stack.getTag().getString(WHEEL_SKIN_KEY) : null;
    }

    public static void setWheelSkin(ItemStack stack, String skin) {
        if (skin == null) {
            if (stack.getTag() != null) stack.getTag().remove(WHEEL_SKIN_KEY);
        } else {
            stack.getOrCreateTag().putString(WHEEL_SKIN_KEY, skin);
        }
    }

    public static boolean getSwordMode(ItemStack stack) {
        return stack != null && stack.getTag() != null && stack.getTag().getBoolean(SWORD_MODE_KEY);
    }

    public static void setSwordMode(ItemStack stack, boolean cursed) {
        stack.getOrCreateTag().putBoolean(SWORD_MODE_KEY, cursed);
    }

    /** 1.20.x identifies attribute modifiers by UUID; derive a stable one from the id. */
    public static java.util.UUID modifierId(net.minecraft.resources.ResourceLocation id) {
        return java.util.UUID.nameUUIDFromBytes(id.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private ModDataComponents() {
    }
}
