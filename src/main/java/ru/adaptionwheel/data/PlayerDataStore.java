package ru.adaptionwheel.data;

import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import ru.adaptionwheel.AdaptionWheel;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory replacement for NeoForge's Attachment system (added after 1.20.2).
 * Player data is persisted into the vanilla player NBT on save/load.
 */
@Mod.EventBusSubscriber(modid = AdaptionWheel.MODID)
public final class PlayerDataStore {
    private static final Map<UUID, PlayerAdaption> DATA = new ConcurrentHashMap<>();

    public static PlayerAdaption get(Entity entity) {
        return DATA.computeIfAbsent(entity.getUUID(), u -> new PlayerAdaption());
    }

    public static void put(UUID uuid, PlayerAdaption data) {
        DATA.put(uuid, data);
    }

    public static void remove(UUID uuid) {
        DATA.remove(uuid);
    }

    @SubscribeEvent
    public static void onSave(PlayerEvent.SaveToFile event) {
        java.util.UUID uuid = java.util.UUID.fromString(event.getPlayerUUID());
        PlayerAdaption data = DATA.get(uuid);
        if (data == null) return;
        DataResult<Tag> encoded = PlayerAdaption.CODEC.encodeStart(NbtOps.INSTANCE, data);
        encoded.result().ifPresent(tag -> {
            if (tag instanceof CompoundTag compound) {
                try {
                    net.minecraft.nbt.NbtIo.writeCompressed(compound, event.getPlayerFile("adaptionwheel.nbt"));
                } catch (java.io.IOException ignored) {
                }
            }
        });
    }

    @SubscribeEvent
    public static void onLoad(PlayerEvent.LoadFromFile event) {
        java.io.File file = event.getPlayerFile("adaptionwheel.nbt");
        if (!file.exists()) return;
        try {
            CompoundTag tag = net.minecraft.nbt.NbtIo.readCompressed(file);
            PlayerAdaption.CODEC.parse(NbtOps.INSTANCE, tag).result().ifPresent(
                    data -> DATA.put(java.util.UUID.fromString(event.getPlayerUUID()), data));
        } catch (java.io.IOException ignored) {
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        PlayerAdaption original = DATA.get(event.getOriginal().getUUID());
        if (original != null && event.isWasDeath()) {
            DATA.put(event.getEntity().getUUID(), original);
        }
    }

    private PlayerDataStore() { }
}
