package ru.adaptionwheel.compat;

import net.minecraft.network.FriendlyByteBuf;

/** The handful of ByteBufCodecs constants the mod uses. */
public final class ByteBufCodecs {
    public static final StreamCodec<FriendlyByteBuf, Boolean> BOOL = StreamCodec.of(
            FriendlyByteBuf::writeBoolean, FriendlyByteBuf::readBoolean);
    public static final StreamCodec<FriendlyByteBuf, Integer> VAR_INT = StreamCodec.of(
            FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt);
    public static final StreamCodec<FriendlyByteBuf, String> STRING_UTF8 = StreamCodec.of(
            (buf, s) -> buf.writeUtf(s, 32767), buf -> buf.readUtf(32767));

    private ByteBufCodecs() { }
}
