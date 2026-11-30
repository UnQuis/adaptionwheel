package ru.adaptionwheel.compat;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.data.ModDataComponents;
import ru.adaptionwheel.data.WheelData;

import java.util.function.Supplier;

/** NBT-backed replacement for the 1.20.5+ ItemStack data components. */
public final class StackData {
    private static final String WHEEL_DATA = "adaptionwheel:wheel_data";
    private static final String SWORD_MODE = "adaptionwheel:sword_mode";
    private static final String WHEEL_SKIN = "adaptionwheel:wheel_skin";
    private static final String EMPTY_STACK = "adaptionwheel:empty";

    private static String tagName(ComponentKey<?> key) {
        if (key == ModDataComponents.WHEEL_DATA) return WHEEL_DATA;
        if (key == ModDataComponents.SWORD_MODE) return SWORD_MODE;
        if (key == ModDataComponents.WHEEL_SKIN) return WHEEL_SKIN;
        return key.name();
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(ItemStack stack, ComponentKey<T> key) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(tagName(key))) return null;
        if (key == ModDataComponents.WHEEL_DATA) {
            Tag nbt = tag.get(tagName(key));
            return (T) WheelData.CODEC.parse(NbtOps.INSTANCE, nbt).result()
                    .orElse(WheelData.EMPTY);
        }
        if (key == ModDataComponents.SWORD_MODE) return (T) Boolean.valueOf(tag.getBoolean(tagName(key)));
        if (key == ModDataComponents.WHEEL_SKIN) return (T) tag.getString(tagName(key));
        return null;
    }

    public static <T> T getOrDefault(ItemStack stack, ComponentKey<T> key, T fallback) {
        T value = get(stack, key);
        return value != null ? value : fallback;
    }

    @SuppressWarnings("unchecked")
    public static <T> void set(ItemStack stack, ComponentKey<T> key, T value) {
        CompoundTag tag = stack.getOrCreateTag();
        if (value == null) {
            tag.remove(tagName(key));
            return;
        }
        if (key == ModDataComponents.WHEEL_DATA) {
            WheelData data = (WheelData) value;
            Tag encoded = WheelData.CODEC.encodeStart(NbtOps.INSTANCE, data).result().orElse(new CompoundTag());
            tag.put(tagName(key), encoded);
        } else if (key == ModDataComponents.SWORD_MODE) {
            tag.putBoolean(tagName(key), (Boolean) value);
        } else if (key == ModDataComponents.WHEEL_SKIN) {
            tag.putString(tagName(key), (String) value);
        }
    }

    public static <T> boolean has(ItemStack stack, ComponentKey<T> key) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(tagName(key));
    }

    public static <T> void remove(ItemStack stack, ComponentKey<T> key) {
        CompoundTag tag = stack.getTag();
        if (tag != null) tag.remove(tagName(key));
    }

    private StackData() { }
}
