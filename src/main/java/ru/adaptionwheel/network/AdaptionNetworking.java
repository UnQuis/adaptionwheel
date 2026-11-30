package ru.adaptionwheel.network;

import ru.adaptionwheel.client.ClientAdaption;

/** Payload registration; called once from the mod constructor via {@link AWNetwork#registerAll()}. */
public final class AdaptionNetworking {

    public static void register() {
        AWNetwork.registerClient(AdaptionSyncPayload.class, AdaptionSyncPayload.STREAM_CODEC, ClientAdaption::onSync);
        AWNetwork.registerClient(FistProgressPayload.class, FistProgressPayload.STREAM_CODEC, FistProgressPayload::apply);
        AWNetwork.registerClient(CombatFistProgressPayload.class, CombatFistProgressPayload.STREAM_CODEC, CombatFistProgressPayload::apply);
        AWNetwork.registerClient(TaskProgressPayload.class, TaskProgressPayload.STREAM_CODEC, TaskProgressPayload::apply);
        AWNetwork.registerClient(TradeSyncPayload.class, TradeSyncPayload.STREAM_CODEC, TradeSyncPayload::apply);
        AWNetwork.registerClient(RiftImpactPayload.class, RiftImpactPayload.STREAM_CODEC, RiftImpactPayload::apply);
        AWNetwork.registerClient(SlashCutPayload.class, SlashCutPayload.STREAM_CODEC,
                p -> ru.adaptionwheel.client.SlashCutEffectRenderer.onCut(p));
        AWNetwork.registerClient(DiveImpactPayload.class, DiveImpactPayload.STREAM_CODEC, DiveImpactPayload::apply);
        AWNetwork.registerClient(AbilityCooldownPayload.class, AbilityCooldownPayload.STREAM_CODEC, AbilityCooldownPayload::apply);
        AWNetwork.registerClient(CacheSyncPayload.class, CacheSyncPayload.STREAM_CODEC, CacheSyncPayload::apply);
        AWNetwork.registerClient(TimeWarpStatePayload.class, TimeWarpStatePayload.STREAM_CODEC,
                p -> ru.adaptionwheel.client.TimeWarpClient.onState(p));
        AWNetwork.registerClient(TimeWarpHitPayload.class, TimeWarpHitPayload.STREAM_CODEC, TimeWarpHitPayload::apply);
        AWNetwork.registerClient(ExistenceCinematicPayload.class, ExistenceCinematicPayload.STREAM_CODEC,
                p -> ru.adaptionwheel.client.ExistenceCinematicFX.start(p));

        AWNetwork.registerServer(TradeActionPayload.class, TradeActionPayload.STREAM_CODEC, TradeActionPayload::handle);
        AWNetwork.registerServer(FireSlashPayload.class, FireSlashPayload.STREAM_CODEC, FireSlashPayload::handle);
        AWNetwork.registerServer(FistInstabreakPayload.class, FistInstabreakPayload.STREAM_CODEC, FistInstabreakPayload::handle);
        AWNetwork.registerServer(OpenCachePayload.class, OpenCachePayload.STREAM_CODEC, OpenCachePayload::handle);
        AWNetwork.registerServer(AbilityActivatePayload.class, AbilityActivatePayload.STREAM_CODEC, AbilityActivatePayload::handle);
        AWNetwork.registerServer(SelectAbilityPayload.class, SelectAbilityPayload.STREAM_CODEC, SelectAbilityPayload::handle);
        AWNetwork.registerServer(ToggleAdaptationPayload.class, ToggleAdaptationPayload.STREAM_CODEC, ToggleAdaptationPayload::handle);
        AWNetwork.registerServer(SetSkinPayload.class, SetSkinPayload.STREAM_CODEC, SetSkinPayload::handle);
        AWNetwork.registerServer(CacheClickPayload.class, CacheClickPayload.STREAM_CODEC, CacheClickPayload::handle);
    }

    private AdaptionNetworking() { }
}
