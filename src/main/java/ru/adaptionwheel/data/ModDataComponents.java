package ru.adaptionwheel.data;

import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/**
 * 1.20.4 has no Data Components. The wheel's three component payloads live as NBT on the stack,
 * encoded through their existing Codecs so the on-disk shape stays one definition.
 */
public final class ModDataComponents {

    private static final String WHEEL_DATA_KEY = "adaptionwheel_wheel_data";
    private static final String SWORD_MODE_KEY = "adaptionwheel_cursed";
    private static final String WHEEL_SKIN_KEY = "adaptionwheel_skin";

    public static WheelData getWheel(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(WHEEL_DATA_KEY, Tag.TAG_COMPOUND)) {
            return null;
        }
        DataResult<WheelData> result = WheelData.CODEC.parse(NbtOps.INSTANCE, tag.getCompound(WHEEL_DATA_KEY));
        return result.result().orElse(null);
    }

    public static boolean hasWheel(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(WHEEL_DATA_KEY, Tag.TAG_COMPOUND);
    }

    public static void setWheel(ItemStack stack, WheelData data) {
        if (data == null) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(WHEEL_DATA_KEY);
            }
            return;
        }
        DataResult<Tag> encoded = WheelData.CODEC.encodeStart(NbtOps.INSTANCE, data);
        Tag tag = encoded.result().orElse(null);
        if (tag instanceof CompoundTag compound) {
            stack.getOrCreateTag().put(WHEEL_DATA_KEY, compound);
        }
    }

    public static boolean swordCursed(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(SWORD_MODE_KEY);
    }

    public static void setSwordCursed(ItemStack stack, boolean cursed) {
        if (cursed) {
            stack.getOrCreateTag().putBoolean(SWORD_MODE_KEY, true);
        } else {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(SWORD_MODE_KEY);
            }
        }
    }

    public static String skin(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? null : tag.getString(WHEEL_SKIN_KEY);
    }

    public static void setSkin(ItemStack stack, String skin) {
        if (skin == null || skin.isEmpty()) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(WHEEL_SKIN_KEY);
            }
            return;
        }
        stack.getOrCreateTag().putString(WHEEL_SKIN_KEY, skin);
    }

    private ModDataComponents() {
    }
}
