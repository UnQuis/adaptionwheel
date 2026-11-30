package ru.adaptionwheel.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.data.AdaptionTask;
import ru.adaptionwheel.data.PlayerAdaption;
import ru.adaptionwheel.network.AdaptionSyncPayload;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT)
public final class ClientAdaption {

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    public static boolean wearingWheel;
    public static boolean adversityActive;
    public static int adaptedCount;
    public static int adversityTimer;
    public static int adversityCooldownTimer;
    public static float wheelRotation;
    public static final List<AdaptionTask> TASKS = new ArrayList<>();
    public static final Map<String, Integer> LEVELS = new HashMap<>();
    public static final Set<String> ADAPTED = new HashSet<>();
    public static final List<String> HISTORY = new ArrayList<>();

    public static final Map<String, Integer> EXISTENCE_PROGRESS = new HashMap<>();

    public static final Set<String> DISABLED = new HashSet<>();

    /**
     * Ability ids the server says this player may use right now.
     *
     * <p>Sent with the sync rather than derived here. The mirror can lag a grant, a switch or a
     * wheel swap by up to a second, and a HUD card drawn from it advertised a key the server then
     * refused — the ability appeared "even without the adaptations".
     */
    public static final Set<String> ABILITIES = new HashSet<>();

    /** The ability in the single slot, as chosen on the server. Empty until the first sync. */
    public static String selectedAbility = "";

    public static int existenceThreshold;

    public static boolean instabreakActive;
    public static boolean instabreakUnlocked;

    public static int fistProgressDone;
    public static int fistProgressTotal;

    public static int combatFistProgressDone;
    public static int combatFistProgressTotal;
    public static int combatFistProgressTier = -1;

    private static long syncedAtGameTime;
    /**
     * The clock the task bars extrapolate from, deliberately NOT {@link #syncedAtGameTime}.
     *
     * <p>Adversity and the analyses are both smoothed by subtracting the ticks elapsed since their
     * last update, but they are updated by different packets at different rates. Sharing one clock
     * means whichever payload arrives resets both, and whichever field that payload did not carry
     * jumps backwards — a task-only push would have sent the adversity bar back up to a full second.
     * Two clocks, each advanced only by the payload that carries that field.
     */
    private static long tasksSyncedAtGameTime;

    public static long adversityTriggeredAtGameTime = Long.MIN_VALUE;

    private ClientAdaption() {
    }

    public static void clear() {
        wearingWheel = false;
        adversityActive = false;
        adaptedCount = 0;
        adversityTimer = 0;
        adversityCooldownTimer = 0;
        wheelRotation = 0.0F;
        TASKS.clear();
        LEVELS.clear();
        ADAPTED.clear();
        HISTORY.clear();
        EXISTENCE_PROGRESS.clear();
        DISABLED.clear();
        existenceThreshold = 0;
        instabreakActive = false;
        instabreakUnlocked = false;
        fistProgressDone = 0;
        fistProgressTotal = 0;
        combatFistProgressDone = 0;
        combatFistProgressTotal = 0;
        combatFistProgressTier = -1;
        syncedAtGameTime = currentGameTime();
        tasksSyncedAtGameTime = syncedAtGameTime;
        adversityTriggeredAtGameTime = Long.MIN_VALUE;
        ClientCooldowns.clear();
        ClientCache.clear();
        ABILITIES.clear();
        selectedAbility = "";
    }

    public static void onSync(AdaptionSyncPayload payload) {
        if (payload.adversityActive() && !adversityActive) {
            adversityTriggeredAtGameTime = currentGameTime();
        }
        wearingWheel = payload.wearingWheel();
        adversityActive = payload.adversityActive();
        adaptedCount = payload.adaptedCount();
        adversityTimer = payload.adversityTimer();
        adversityCooldownTimer = payload.adversityCooldownTimer();
        wheelRotation = payload.wheelRotation();
        TASKS.clear();
        TASKS.addAll(payload.tasks());
        LEVELS.clear();
        LEVELS.putAll(payload.levels());
        ADAPTED.clear();
        ADAPTED.addAll(payload.adapted());
        HISTORY.clear();
        HISTORY.addAll(payload.history());
        EXISTENCE_PROGRESS.clear();
        EXISTENCE_PROGRESS.putAll(payload.existenceProgress());
        DISABLED.clear();
        DISABLED.addAll(payload.disabled());
        ABILITIES.clear();
        ABILITIES.addAll(payload.abilities());
        selectedAbility = payload.selectedAbility() == null ? "" : payload.selectedAbility();
        existenceThreshold = payload.existenceThreshold();
        instabreakActive = payload.instabreakActive();
        instabreakUnlocked = payload.instabreakUnlocked();
        fistProgressDone = payload.fistProgressDone();
        fistProgressTotal = payload.fistProgressTotal();
        combatFistProgressDone = payload.combatFistDone();
        combatFistProgressTotal = payload.combatFistTotal();
        // The stage comes from the levels map, not the payload, so it survives a relog even if a
        // build ever stops sending it: a stage is granted once and never withdrawn.
        combatFistProgressTier = combatFistTier();
        syncedAtGameTime = currentGameTime();
        tasksSyncedAtGameTime = syncedAtGameTime;
    }

    public static boolean isAdapted(String concept) {
        return ADAPTED.contains(concept);
    }

    public static boolean active(String concept) {
        return isEnabled(concept) && isAdapted(concept);
    }

    /**
     * The stored level regardless of the off switch.
     *
     * <p>Exists so "have I unlocked this" can be asked without also asking "is it switched on".
     * The HUD row is the one caller that needs the split: the switch stops the effect, it does not
     * un-discover the stage, and reading {@code levelOrZero} there hid the row when it was turned
     * off.
     */
    public static int level(String concept) {
        return LEVELS.getOrDefault(concept, 0);
    }

    public static int levelOrZero(String concept) {
        return isEnabled(concept) ? LEVELS.getOrDefault(concept, 0) : 0;
    }

    public static boolean hasAbility(String id) {
        return ABILITIES.contains(id);
    }

    public static boolean isEnabled(String concept) {
        return !DISABLED.contains(concept);
    }

    public static int fistTier() {
        if (!wearingWheel || !ADAPTED.contains(ru.adaptionwheel.category.Concepts.MUTATION_FIST)) {
            return -1;
        }
        return ru.adaptionwheel.category.FistTiers.reachTier(
                tier -> LEVELS.getOrDefault(ru.adaptionwheel.category.FistTiers.concept(tier), 0));
    }

    /**
     * The stage the punching fist is training, or -1 before the first bare-handed hostile kill.
     *
     * <p>Unlike {@link #fistTier()} this is the HIGHEST stage with levels, not the next unlocked one.
     * The breaking fist pays for REACHING a stage, so a maxed wooden fist already gives stone speed;
     * the punching fist pays for what was trained, and maxing wood must not start paying out of stone
     * before stone has a single level.
     */
    public static int combatFistTier() {
        if (!wearingWheel) {
            return -1;
        }
        int granted = -1;
        for (int tier = 0; tier < ru.adaptionwheel.category.CombatFistTiers.TIER_COUNT; tier++) {
            // level(), NOT levelOrZero(). This answers "has the player ever unlocked this stage",
            // which is permanent, so it must not consult the off switch: reading levelOrZero here
            // made the HUD row vanish the moment the adaptation was switched off, which is exactly
            // backwards -- the switch stops the effect, it does not un-discover the stage. Every
            // effect site asks active() instead; this one deliberately does not.
            if (level(ru.adaptionwheel.category.CombatFistTiers.concept(tier)) > 0) {
                granted = tier;
            }
        }
        if (granted >= 0
                && level(ru.adaptionwheel.category.CombatFistTiers.concept(granted))
                        >= PlayerAdaption.MAX_LEVEL
                && granted + 1 < ru.adaptionwheel.category.CombatFistTiers.TIER_COUNT) {
            // The mirror of MartialArts.trainingTier: a maxed stage hands the next one the kills, and
            // the row has to name the stage the server is actually counting towards.
            return granted + 1;
        }
        return granted;
    }

    public static float taskProgress(AdaptionTask task) {
        int elapsed = progressElapsedTicks();
        int remaining = Math.max(0, task.timer - elapsed);
        return 1f - (float) remaining / Math.max(1, task.maxTimer);
    }

    public static float adversityProgress() {
        int elapsed = elapsedTicksSinceSync();
        int remaining = Math.max(0, adversityTimer - elapsed);
        return 1f - (float) remaining / ru.adaptionwheel.AdaptionTimings.ADVERSITY_TICKS;
    }

    public static int smoothedAdversityTimer() {
        return Math.max(0, adversityTimer - elapsedTicksSinceSync());
    }

    public static long gameTime() {
        return currentGameTime();
    }

    /**
     * How far a boss analysis has banked, straight from the last push.
     *
     * <p>Deliberately NOT extrapolated, unlike {@link #taskProgress(AdaptionTask)}. An analysis counts
     * down at a constant rate whatever the player does, so adding the elapsed ticks predicts it
     * correctly between syncs. These counters do not: {@code accumulateBossCombat} only ticks them
     * while the boss is inside the proximity radius. Extrapolating therefore assumes a rate the server
     * does not have, so the moment the player walked away from -- or killed -- the boss, the bar kept
     * climbing on its own until it crossed the threshold, the row hid itself, and the two payloads
     * resetting the shared clock at different rates made it flicker across that boundary.
     *
     * <p>A counter with no rate has nothing to extrapolate from, so it is read as sent.
     */
    public static float existenceProgress(String bossPath) {
        Integer ticks = EXISTENCE_PROGRESS.get(bossPath);
        if (ticks == null || existenceThreshold <= 0) {
            return 0f;
        }
        return Math.min(1f, (float) ticks / existenceThreshold);
    }

    private static int progressElapsedTicks() {
        long current = currentGameTime();
        return adversityActive ? 0 : (int) Math.max(0L, current - tasksSyncedAtGameTime);
    }

    /**
     * Applies a tasks-only push: the running analyses and the boss counters, both of which this mod
     * smooths by extrapolation, so it advances their clock and nothing else.
     */
    public static void applyTaskProgress(List<AdaptionTask> tasks,
                                         java.util.Map<String, Integer> existenceProgress) {
        TASKS.clear();
        TASKS.addAll(tasks);
        EXISTENCE_PROGRESS.clear();
        EXISTENCE_PROGRESS.putAll(existenceProgress);
        tasksSyncedAtGameTime = currentGameTime();
    }

    private static int elapsedTicksSinceSync() {
        long current = currentGameTime();
        return (int) Math.max(0L, current - syncedAtGameTime);
    }

    private static long currentGameTime() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        return mc.level != null ? mc.level.getGameTime() : syncedAtGameTime;
    }
}
