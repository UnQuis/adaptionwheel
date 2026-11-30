package ru.adaptionwheel.data;

import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 1.20.x has no data attachments; the player's persistent NBT is the storage and this is the cache.
 * Written back every player tick and on logout, so a restart does not lose earned progress.
 */
public final class AttachmentTypes {
    private static final String KEY = "adaptionwheel:adaption";
    private static final Map<UUID, PlayerAdaption> CACHE = new HashMap<>();

    public static PlayerAdaption get(Entity entity) {
        PlayerAdaption existing = CACHE.get(entity.getUUID());
        if (existing != null) return existing;
        PlayerAdaption loaded = new PlayerAdaption();
        CompoundTag tag = entity.getPersistentData();
        if (tag.contains(KEY, Tag.TAG_COMPOUND)) {
            PlayerAdaption parsed = PlayerAdaption.CODEC.parse(NbtOps.INSTANCE, tag.getCompound(KEY))
                    .result().orElse(null);
            if (parsed != null) loaded = parsed;
        }
        CACHE.put(entity.getUUID(), loaded);
        return loaded;
    }

    public static void save(Entity entity) {
        PlayerAdaption data = CACHE.get(entity.getUUID());
        if (data == null) return;
        DataResult<Tag> encoded = PlayerAdaption.CODEC.encodeStart(NbtOps.INSTANCE, data);
        Tag tag = encoded.result().orElse(null);
        if (tag instanceof CompoundTag compound) entity.getPersistentData().put(KEY, compound);
    }

    public static void forget(Entity entity) {
        save(entity);
        CACHE.remove(entity.getUUID());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        if (event.phase == net.minecraftforge.event.TickEvent.Phase.END) save(event.player);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        forget(event.getEntity());
    }

    private AttachmentTypes() {
    }
}
