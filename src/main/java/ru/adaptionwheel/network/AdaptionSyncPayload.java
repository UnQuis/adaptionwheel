package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.data.AdaptionTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record AdaptionSyncPayload(
        boolean wearingWheel,
        boolean adversityActive,
        int adaptedCount,
        int adversityTimer,
        int adversityCooldownTimer,
        float wheelRotation,
        List<AdaptionTask> tasks,
        Map<String, Integer> levels,
        List<String> adapted,
        List<String> history,
        Map<String, Integer> existenceProgress,
        int existenceThreshold,
        boolean instabreakActive,
        boolean instabreakUnlocked,
        int fistProgressDone,
        int fistProgressTotal,
        int combatFistDone,
        int combatFistTotal,
        List<String> disabled,
        List<String> abilities,
        String selectedAbility
) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "adaption_sync");

    public static final StreamCodec<FriendlyByteBuf, AdaptionSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.wearingWheel);
                buf.writeBoolean(p.adversityActive);
                buf.writeVarInt(p.adaptedCount);
                buf.writeVarInt(p.adversityTimer);
                buf.writeVarInt(p.adversityCooldownTimer);
                buf.writeFloat(p.wheelRotation);
                buf.writeVarInt(p.tasks.size());
                for (AdaptionTask task : p.tasks) {
                    buf.writeUtf(task.concept);
                    buf.writeVarInt(task.timer);
                    buf.writeVarInt(task.maxTimer);
                }
                buf.writeVarInt(p.levels.size());
                p.levels.forEach((key, value) -> {
                    buf.writeUtf(key);
                    buf.writeVarInt(value);
                });
                buf.writeVarInt(p.adapted.size());
                for (String concept : p.adapted) {
                    buf.writeUtf(concept);
                }
                buf.writeVarInt(p.history.size());
                for (String entry : p.history) {
                    buf.writeUtf(entry);
                }

                buf.writeVarInt(p.existenceProgress.size());
                p.existenceProgress.forEach((key, value) -> {
                    buf.writeUtf(key);
                    buf.writeVarInt(value);
                });
                buf.writeVarInt(p.existenceThreshold);
                buf.writeBoolean(p.instabreakActive);
                buf.writeBoolean(p.instabreakUnlocked);
                buf.writeVarInt(p.fistProgressDone);
                buf.writeVarInt(p.fistProgressTotal);
                buf.writeVarInt(p.combatFistDone);
                buf.writeVarInt(p.combatFistTotal);
                buf.writeVarInt(p.disabled.size());
                for (String concept : p.disabled) {
                    buf.writeUtf(concept);
                }
                buf.writeVarInt(p.abilities.size());
                for (String id : p.abilities) {
                    buf.writeUtf(id);
                }
                buf.writeUtf(p.selectedAbility() == null ? "" : p.selectedAbility());
            },
            buf -> {
                boolean wearing = buf.readBoolean();
                boolean adversity = buf.readBoolean();
                int count = buf.readVarInt();
                int advTimer = buf.readVarInt();
                int advCooldown = buf.readVarInt();
                float rotation = buf.readFloat();
                List<AdaptionTask> tasks = new ArrayList<>();
                int taskCount = buf.readVarInt();
                for (int i = 0; i < taskCount; i++) {
                    tasks.add(new AdaptionTask(buf.readUtf(), buf.readVarInt(), buf.readVarInt()));
                }
                Map<String, Integer> levels = new HashMap<>();
                int levelCount = buf.readVarInt();
                for (int i = 0; i < levelCount; i++) {
                    levels.put(buf.readUtf(), buf.readVarInt());
                }
                List<String> adapted = new ArrayList<>();
                int adaptedListSize = buf.readVarInt();
                for (int i = 0; i < adaptedListSize; i++) {
                    adapted.add(buf.readUtf());
                }
                List<String> history = new ArrayList<>();
                int historyCount = buf.readVarInt();
                for (int i = 0; i < historyCount; i++) {
                    history.add(buf.readUtf());
                }
                Map<String, Integer> existenceProgress = new HashMap<>();
                int epCount = buf.readVarInt();
                for (int i = 0; i < epCount; i++) {
                    existenceProgress.put(buf.readUtf(), buf.readVarInt());
                }
                int existenceThreshold = buf.readVarInt();
                boolean instabreakActive = buf.readBoolean();
                boolean instabreakUnlocked = buf.readBoolean();
                int fistProgressDone = buf.readVarInt();
                int fistProgressTotal = buf.readVarInt();
                int combatFistDone = buf.readVarInt();
                int combatFistTotal = buf.readVarInt();
                List<String> disabled = new ArrayList<>();
                int disabledCount = buf.readVarInt();
                for (int i = 0; i < disabledCount; i++) {
                    disabled.add(buf.readUtf());
                }
                List<String> abilities = new ArrayList<>();
                int abilityCount = buf.readVarInt();
                for (int i = 0; i < abilityCount; i++) {
                    abilities.add(buf.readUtf());
                }
                String selectedAbility = buf.readUtf();
                return new AdaptionSyncPayload(wearing, adversity, count, advTimer, advCooldown,
                        rotation, tasks, levels, adapted, history, existenceProgress, existenceThreshold,
                        instabreakActive, instabreakUnlocked, fistProgressDone, fistProgressTotal,
                        combatFistDone, combatFistTotal, disabled, abilities, selectedAbility);
            }
    );
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static AdaptionSyncPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void sendTo(ServerPlayer player, AdaptionSyncPayload payload) {
        AWNetwork.sendToPlayer(player, payload);
    }
}
