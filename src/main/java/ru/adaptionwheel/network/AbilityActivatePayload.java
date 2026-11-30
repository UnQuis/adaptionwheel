package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.server.AbilityDispatch;

/**
 * Client -&gt; server: the universal ability key was pressed.
 *
 * <p>No ability id is sent. One key drives the single slot, and the server decides which ability
 * that currently is from the player's persisted selection — otherwise a stale client mirror could
 * activate the wrong one. All gates (wheel worn, adaptation present and enabled, cooldown) stay in
 * the server handler.
 */
public record AbilityActivatePayload() {

    public static final AbilityActivatePayload INSTANCE = new AbilityActivatePayload();


        public static void encode(AbilityActivatePayload payload, FriendlyByteBuf buf) {}

    public static AbilityActivatePayload decode(FriendlyByteBuf buf) {
        return INSTANCE;
    }



    public static void send() {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.sendToServer(INSTANCE);
    }

    public static void handle(AbilityActivatePayload payload, ServerPlayer player) {
        AbilityDispatch.activate(player);
    }
}
