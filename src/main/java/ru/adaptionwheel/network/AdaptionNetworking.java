package ru.adaptionwheel.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
import net.neoforged.neoforge.network.registration.IPayloadRegistrar;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.ClientAdaption;

@EventBusSubscriber(modid = AdaptionWheel.MODID, bus = EventBusSubscriber.Bus.MOD)
public class AdaptionNetworking {

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlerEvent event) {
        final IPayloadRegistrar registrar = event.registrar(AdaptionWheel.MODID);
        registrar.play(AdaptionSyncPayload.ID, AdaptionSyncPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> ClientAdaption.onSync(payload))));
        registrar.play(FistProgressPayload.ID, FistProgressPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> FistProgressPayload.apply(payload))));
        registrar.play(CombatFistProgressPayload.ID, CombatFistProgressPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> CombatFistProgressPayload.apply(payload))));
        registrar.play(TaskProgressPayload.ID, TaskProgressPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> TaskProgressPayload.apply(payload))));
        registrar.play(TradeSyncPayload.ID, TradeSyncPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> TradeSyncPayload.apply(payload))));
        registrar.play(RiftImpactPayload.ID, RiftImpactPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> RiftImpactPayload.apply(payload))));
        registrar.play(SlashCutPayload.ID, SlashCutPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(
                        () -> ru.adaptionwheel.client.SlashCutEffectRenderer.onCut(payload))));
        registrar.play(DiveImpactPayload.ID, DiveImpactPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> DiveImpactPayload.apply(payload))));
        registrar.play(AbilityCooldownPayload.ID, AbilityCooldownPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> AbilityCooldownPayload.apply(payload))));
        registrar.play(CacheSyncPayload.ID, CacheSyncPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> CacheSyncPayload.apply(payload))));
        registrar.play(TimeWarpStatePayload.ID, TimeWarpStatePayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> ru.adaptionwheel.client.TimeWarpClient.onState(payload))));
        registrar.play(TimeWarpHitPayload.ID, TimeWarpHitPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> TimeWarpHitPayload.apply(payload))));
        registrar.play(ExistenceCinematicPayload.ID, ExistenceCinematicPayload::decode, handler -> handler.client((payload, context) -> context.workHandler().execute(() -> ru.adaptionwheel.client.ExistenceCinematicFX.start(payload))));
        registrar.play(TradeActionPayload.ID, TradeActionPayload::decode, handler -> handler.server((payload, context) -> context.workHandler().execute(() ->
                        TradeActionPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player().orElse(null)))));
        registrar.play(FireSlashPayload.ID, FireSlashPayload::decode, handler -> handler.server((payload, context) -> context.workHandler().execute(() ->
                        FireSlashPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player().orElse(null)))));
        registrar.play(FistInstabreakPayload.ID, FistInstabreakPayload::decode, handler -> handler.server((payload, context) -> context.workHandler().execute(() ->
                        FistInstabreakPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player().orElse(null)))));
        registrar.play(OpenCachePayload.ID, OpenCachePayload::decode, handler -> handler.server((payload, context) -> context.workHandler().execute(() ->
                        OpenCachePayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player().orElse(null)))));
        registrar.play(AbilityActivatePayload.ID, AbilityActivatePayload::decode, handler -> handler.server((payload, context) -> context.workHandler().execute(() ->
                        AbilityActivatePayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player().orElse(null)))));
        registrar.play(SelectAbilityPayload.ID, SelectAbilityPayload::decode, handler -> handler.server((payload, context) -> context.workHandler().execute(() ->
                        SelectAbilityPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player().orElse(null)))));
        registrar.play(ToggleAdaptationPayload.ID, ToggleAdaptationPayload::decode, handler -> handler.server((payload, context) -> context.workHandler().execute(() ->
                        ToggleAdaptationPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player().orElse(null)))));
        registrar.play(SetSkinPayload.ID, SetSkinPayload::decode, handler -> handler.server((payload, context) -> context.workHandler().execute(() ->
                        SetSkinPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player().orElse(null)))));
        registrar.play(CacheClickPayload.ID, CacheClickPayload::decode, handler -> handler.server((payload, context) -> context.workHandler().execute(() ->
                        CacheClickPayload.handle(payload, (net.minecraft.server.level.ServerPlayer) context.player().orElse(null)))));
    }
}
