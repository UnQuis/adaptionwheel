package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import ru.adaptionwheel.network.AWPacket;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.config.AdaptionConfig;

/**
 * Server -&gt; client: a mob was cut by a cursed slash, with the geometry of the cut plane.
 *
 * <p>The cut is server-authoritative: the target is removed there, and every client rebuilds the
 * two halves locally from this packet. Nothing about the halves is persisted or sent back.
 */
public record SlashCutPayload(int entityId, Vec3 point, Vec3 normal, Vec3 sweep, int ownerId)
        implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "slash_cut");

    

    public static SlashCutPayload decode(FriendlyByteBuf buf) {
        return new SlashCutPayload(buf.readVarInt(), buf.readVec3(), buf.readVec3(), buf.readVec3(),
                            buf.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
                        buf.writeVec3(this.point);
                        buf.writeVec3(this.normal);
                        buf.writeVec3(this.sweep);
                        buf.writeVarInt(this.ownerId);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }


    public static void sendNear(ServerLevel level, Vec3 at, SlashCutPayload payload) {
        double radius = Math.max(0.0, AdaptionConfig.SLASH_CUT_NOTIFY_RADIUS.get());
        double radiusSq = radius * radius;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(at) <= radiusSq) {
                AWPacket.sendToPlayer(player, payload);
            }
        }
    }

}
