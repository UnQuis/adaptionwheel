package ru.adaptionwheel.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.ClientAdaption;

@EventBusSubscriber(modid = AdaptionWheel.MODID, bus = EventBusSubscriber.Bus.MOD)
public class AdaptionNetworking {

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(AdaptionSyncPayload.TYPE, AdaptionSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientAdaption.onSync(payload)));
        registrar.playToClient(FistProgressPayload.TYPE, FistProgressPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> FistProgressPayload.apply(payload)));
        registrar.playToClient(CombatFistProgressPayload.TYPE, CombatFistProgressPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> CombatFistProgressPayload.apply(payload)));
        registrar.playToClient(TaskProgressPayload.TYPE, TaskProgressPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> TaskProgressPayload.apply(payload)));
        registrar.playToClient(TradeSyncPayload.TYPE, TradeSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> TradeSyncPayload.apply(payload)));
        registrar.playToClient(RiftImpactPayload.TYPE, RiftImpactPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> RiftImpactPayload.apply(payload)));
        registrar.playToClient(SlashCutPayload.TYPE, SlashCutPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> ru.adaptionwheel.client.SlashCutEffectRenderer.onCut(payload)));
        registrar.playToClient(DiveImpactPayload.TYPE, DiveImpactPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> DiveImpactPayload.apply(payload)));
        registrar.playToClient(AbilityCooldownPayload.TYPE, AbilityCooldownPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> AbilityCooldownPayload.apply(payload)));
        registrar.playToClient(CacheSyncPayload.TYPE, CacheSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> CacheSyncPayload.apply(payload)));
        registrar.playToClient(TimeWarpStatePayload.TYPE, TimeWarpStatePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ru.adaptionwheel.client.TimeWarpClient.onState(payload)));
        registrar.playToClient(TimeWarpHitPayload.TYPE, TimeWarpHitPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> TimeWarpHitPayload.apply(payload)));
        registrar.playToClient(ExistenceCinematicPayload.TYPE, ExistenceCinematicPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ru.adaptionwheel.client.ExistenceCinematicFX.start(payload)));
        registrar.playToServer(TradeActionPayload.TYPE, TradeActionPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        TradeActionPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player())));
        registrar.playToServer(FireSlashPayload.TYPE, FireSlashPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        FireSlashPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player())));
        registrar.playToServer(FistInstabreakPayload.TYPE, FistInstabreakPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        FistInstabreakPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player())));
        registrar.playToServer(OpenCachePayload.TYPE, OpenCachePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        OpenCachePayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player())));
        registrar.playToServer(AbilityActivatePayload.TYPE, AbilityActivatePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        AbilityActivatePayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player())));
        registrar.playToServer(SelectAbilityPayload.TYPE, SelectAbilityPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        SelectAbilityPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player())));
        registrar.playToServer(ToggleAdaptationPayload.TYPE, ToggleAdaptationPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        ToggleAdaptationPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player())));
        registrar.playToServer(SetSkinPayload.TYPE, SetSkinPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        SetSkinPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player())));
        registrar.playToServer(CacheClickPayload.TYPE, CacheClickPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        CacheClickPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player())));
    }
}
