package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWPacket;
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

    

    public static AdaptionSyncPayload decode(FriendlyByteBuf buf) {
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

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.wearingWheel);
                        buf.writeBoolean(this.adversityActive);
                        buf.writeVarInt(this.adaptedCount);
                        buf.writeVarInt(this.adversityTimer);
                        buf.writeVarInt(this.adversityCooldownTimer);
                        buf.writeFloat(this.wheelRotation);
                        buf.writeVarInt(this.tasks.size());
                        for (AdaptionTask task : this.tasks) {
                            buf.writeUtf(task.concept);
                            buf.writeVarInt(task.timer);
                            buf.writeVarInt(task.maxTimer);
                        }
                        buf.writeVarInt(this.levels.size());
                        this.levels.forEach((key, value) -> {
                            buf.writeUtf(key);
                            buf.writeVarInt(value);
                        });
                        buf.writeVarInt(this.adapted.size());
                        for (String concept : this.adapted) {
                            buf.writeUtf(concept);
                        }
                        buf.writeVarInt(this.history.size());
                        for (String entry : this.history) {
                            buf.writeUtf(entry);
                        }

                        buf.writeVarInt(this.existenceProgress.size());
                        this.existenceProgress.forEach((key, value) -> {
                            buf.writeUtf(key);
                            buf.writeVarInt(value);
                        });
                        buf.writeVarInt(this.existenceThreshold);
                        buf.writeBoolean(this.instabreakActive);
                        buf.writeBoolean(this.instabreakUnlocked);
                        buf.writeVarInt(this.fistProgressDone);
                        buf.writeVarInt(this.fistProgressTotal);
                        buf.writeVarInt(this.combatFistDone);
                        buf.writeVarInt(this.combatFistTotal);
                        buf.writeVarInt(this.disabled.size());
                        for (String concept : this.disabled) {
                            buf.writeUtf(concept);
                        }
                        buf.writeVarInt(this.abilities.size());
                        for (String id : this.abilities) {
                            buf.writeUtf(id);
                        }
                        buf.writeUtf(this.selectedAbility() == null ? "" : this.selectedAbility());
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }


    public static void sendTo(ServerPlayer player, AdaptionSyncPayload payload) {
        AWPacket.sendToPlayer(player, payload);
    }
}
