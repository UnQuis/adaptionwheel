package ru.adaptionwheel.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.ClientAdaption;

public class AdaptionNetworking {
    public static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AdaptionWheel.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);


    /** NeoForge 20.x has no sendToPlayersNear; the server owns the player list. */
    public static void sendToPlayersNear(net.minecraft.server.level.ServerLevel level,
                                         net.minecraft.world.phys.Vec3 centre, double radius,
                                         Object payload) {
        double r2 = radius * radius;
        for (net.minecraft.server.level.ServerPlayer player : level.players()) {
            if (player.distanceToSqr(centre) <= r2) {
                CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), payload);
            }
        }
    }

    private static int nextId = 0;

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(AdaptionSyncPayload.class, id++).encoder((payload, buf) -> AdaptionSyncPayload.encode(payload, buf))
                .decoder(AdaptionSyncPayload::decode)
                .consumerMainThread((p, c) -> ClientAdaption.onSync(p)).add();
        CHANNEL.messageBuilder(FistProgressPayload.class, id++).encoder((payload, buf) -> FistProgressPayload.encode(payload, buf))
                .decoder(FistProgressPayload::decode)
                .consumerMainThread((p, c) -> FistProgressPayload.apply(p)).add();
        CHANNEL.messageBuilder(CombatFistProgressPayload.class, id++).encoder((payload, buf) -> CombatFistProgressPayload.encode(payload, buf))
                .decoder(CombatFistProgressPayload::decode)
                .consumerMainThread((p, c) -> CombatFistProgressPayload.apply(p)).add();
        CHANNEL.messageBuilder(TaskProgressPayload.class, id++).encoder((payload, buf) -> TaskProgressPayload.encode(payload, buf))
                .decoder(TaskProgressPayload::decode)
                .consumerMainThread((p, c) -> TaskProgressPayload.apply(p)).add();
        CHANNEL.messageBuilder(TradeSyncPayload.class, id++).encoder((payload, buf) -> TradeSyncPayload.encode(payload, buf))
                .decoder(TradeSyncPayload::decode)
                .consumerMainThread((p, c) -> TradeSyncPayload.apply(p)).add();
        CHANNEL.messageBuilder(RiftImpactPayload.class, id++).encoder((payload, buf) -> RiftImpactPayload.encode(payload, buf))
                .decoder(RiftImpactPayload::decode)
                .consumerMainThread((p, c) -> RiftImpactPayload.apply(p)).add();
        CHANNEL.messageBuilder(SlashCutPayload.class, id++).encoder((payload, buf) -> SlashCutPayload.encode(payload, buf))
                .decoder(SlashCutPayload::decode)
                .consumerMainThread((p, c) -> ru.adaptionwheel.client.SlashCutEffectRenderer.onCut(p)).add();
        CHANNEL.messageBuilder(DiveImpactPayload.class, id++).encoder((payload, buf) -> DiveImpactPayload.encode(payload, buf))
                .decoder(DiveImpactPayload::decode)
                .consumerMainThread((p, c) -> DiveImpactPayload.apply(p)).add();
        CHANNEL.messageBuilder(AbilityCooldownPayload.class, id++).encoder((payload, buf) -> AbilityCooldownPayload.encode(payload, buf))
                .decoder(AbilityCooldownPayload::decode)
                .consumerMainThread((p, c) -> AbilityCooldownPayload.apply(p)).add();
        CHANNEL.messageBuilder(CacheSyncPayload.class, id++).encoder((payload, buf) -> CacheSyncPayload.encode(payload, buf))
                .decoder(CacheSyncPayload::decode)
                .consumerMainThread((p, c) -> CacheSyncPayload.apply(p)).add();
        CHANNEL.messageBuilder(TimeWarpStatePayload.class, id++).encoder((payload, buf) -> TimeWarpStatePayload.encode(payload, buf))
                .decoder(TimeWarpStatePayload::decode)
                .consumerMainThread((p, c) -> ru.adaptionwheel.client.TimeWarpClient.onState(p)).add();
        CHANNEL.messageBuilder(TimeWarpHitPayload.class, id++).encoder((payload, buf) -> TimeWarpHitPayload.encode(payload, buf))
                .decoder(TimeWarpHitPayload::decode)
                .consumerMainThread((p, c) -> TimeWarpHitPayload.apply(p)).add();
        CHANNEL.messageBuilder(ExistenceCinematicPayload.class, id++).encoder((payload, buf) -> ExistenceCinematicPayload.encode(payload, buf))
                .decoder(ExistenceCinematicPayload::decode)
                .consumerMainThread((p, c) -> ru.adaptionwheel.client.ExistenceCinematicFX.start(p)).add();
        CHANNEL.messageBuilder(TradeActionPayload.class, id++).encoder((payload, buf) -> TradeActionPayload.encode(payload, buf))
                .decoder(TradeActionPayload::decode)
                .consumerMainThread((p, c) -> TradeActionPayload.handle(p, (net.minecraft.server.level.ServerPlayer) c.get().getSender())).add();
        CHANNEL.messageBuilder(FireSlashPayload.class, id++).encoder((payload, buf) -> FireSlashPayload.encode(payload, buf))
                .decoder(FireSlashPayload::decode)
                .consumerMainThread((p, c) -> FireSlashPayload.handle(p, (net.minecraft.server.level.ServerPlayer) c.get().getSender())).add();
        CHANNEL.messageBuilder(FistInstabreakPayload.class, id++).encoder((payload, buf) -> FistInstabreakPayload.encode(payload, buf))
                .decoder(FistInstabreakPayload::decode)
                .consumerMainThread((p, c) -> FistInstabreakPayload.handle(p, (net.minecraft.server.level.ServerPlayer) c.get().getSender())).add();
        CHANNEL.messageBuilder(OpenCachePayload.class, id++).encoder((payload, buf) -> OpenCachePayload.encode(payload, buf))
                .decoder(OpenCachePayload::decode)
                .consumerMainThread((p, c) -> OpenCachePayload.handle(p, (net.minecraft.server.level.ServerPlayer) c.get().getSender())).add();
        CHANNEL.messageBuilder(AbilityActivatePayload.class, id++).encoder((payload, buf) -> AbilityActivatePayload.encode(payload, buf))
                .decoder(AbilityActivatePayload::decode)
                .consumerMainThread((p, c) -> AbilityActivatePayload.handle(p, (net.minecraft.server.level.ServerPlayer) c.get().getSender())).add();
        CHANNEL.messageBuilder(SelectAbilityPayload.class, id++).encoder((payload, buf) -> SelectAbilityPayload.encode(payload, buf))
                .decoder(SelectAbilityPayload::decode)
                .consumerMainThread((p, c) -> SelectAbilityPayload.handle(p, (net.minecraft.server.level.ServerPlayer) c.get().getSender())).add();
        CHANNEL.messageBuilder(ToggleAdaptationPayload.class, id++).encoder((payload, buf) -> ToggleAdaptationPayload.encode(payload, buf))
                .decoder(ToggleAdaptationPayload::decode)
                .consumerMainThread((p, c) -> ToggleAdaptationPayload.handle(p, (net.minecraft.server.level.ServerPlayer) c.get().getSender())).add();
        CHANNEL.messageBuilder(SetSkinPayload.class, id++).encoder((payload, buf) -> SetSkinPayload.encode(payload, buf))
                .decoder(SetSkinPayload::decode)
                .consumerMainThread((p, c) -> SetSkinPayload.handle(p, (net.minecraft.server.level.ServerPlayer) c.get().getSender())).add();
        CHANNEL.messageBuilder(CacheClickPayload.class, id++).encoder((payload, buf) -> CacheClickPayload.encode(payload, buf))
                .decoder(CacheClickPayload::decode)
                .consumerMainThread((p, c) -> CacheClickPayload.handle(p, (net.minecraft.server.level.ServerPlayer) c.get().getSender())).add();
    }
}
