package ru.adaptionwheel.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public final class AdaptionConfig {

    /**
     * The Lv8 invulnerability window, in ticks.
     *
     * <p>Ten is half a second, chosen because it must be <i>shorter than a melee attack interval</i>
     * rather than merely shorter than the original's six seconds: a window at or past ~20 ticks
     * re-arms before it can lapse, which turns the Lv8 capstone into permanent immunity to that
     * damage category instead of a reduction.
     */
    public static final int DEFAULT_LV8_IFRAMES_TICKS = 10;

    /**
     * What {@link #DEFAULT_LV8_IFRAMES_TICKS} was briefly shipped as.
     *
     * <p>NeoForge's config tracker only ever writes the default into a file that lacks a value, and
     * it keeps any value that is already there. Changing a default therefore does nothing for the
     * installs that generated a file while the old default was current, so this one had to be
     * migrated rather than merely corrected -- see
     * {@link ru.adaptionwheel.config.ConfigMigration#migrateLegacyLv8IFrames(int)}.
     */
    public static final int LEGACY_LV8_IFRAMES_TICKS = 40;

    /**
     * Corrects a stored Lv8 window left over from the old default.
     *
     * <p>Only that exact value is rewritten. Any other number was chosen by the player and is left
     * alone, and {@code 0} still means "no i-frames at Lv8".
     */
    public static int migrateLegacyLv8IFrames(int stored) {
        return stored == LEGACY_LV8_IFRAMES_TICKS ? DEFAULT_LV8_IFRAMES_TICKS : stored;
    }

    private static final double[] DEFENSE_REDUCTION = {5, 10, 15, 20, 25, 30, 45, 60};
    private static final double[] DEFENSE_HEAL_RATIO = {0, 0, 0, 0, 10, 15, 30, 50};
    private static final double[] INJURE_HEAL_SPEED = {1, 2, 3, 4, 6, 8, 10, 15};
    private static final double[] OFFENSE_DAMAGE_BONUS = {2, 3, 5, 7, 9, 10, 13, 15};
    private static final double[] OFFENSE_CRIT = {5, 10, 15, 20, 25, 30, 35, 50};
    private static final double[] OFFENSE_ARMOR_PEN = {12, 25, 37, 50, 62, 75, 87, 100};
    private static final double[] DROP_RATE_INCREASE = {100, 300, 500, 1000, 1500, 3000, 5000, 10000};
    private static final double[] DROP_RATE_KILLS = {1, 5, 10, 30, 100, 300, 500, 1000};

    private static final double[] DEFAULT_FIST_TIER_COST = {1.0, 1.5, 2.5, 4.0, 5.0};

    private static final double[] DEFAULT_FIST_DAMAGE_TIER_KILL_COST = {1.0, 2.0, 3.5, 6.0, 10.0};

    private static final double[] DEFAULT_FIST_DAMAGE_TIER_MULTIPLIER = {1.0, 2.0, 4.0, 8.0, 16.0};

    public static final ForgeConfigSpec.ConfigValue<Integer> MAX_SIMULTANEOUS_ADAPTATIONS;
    public static final ForgeConfigSpec.ConfigValue<Integer> ADAPTATION_HEAL_AMOUNT;
    public static final ForgeConfigSpec.ConfigValue<Boolean> RESET_ADAPTATIONS_ON_DEATH;
    public static final ForgeConfigSpec.ConfigValue<Boolean> KEEP_DATA_ON_UNEQUIP;

    public static final ForgeConfigSpec.ConfigValue<Double> ENV_ANALYSIS_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Double> DEBUFF_ANALYSIS_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Double> DEFENSE_ANALYSIS_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Double> DEFENSE_ACCELERATION_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Double> OFFENSE_ANALYSIS_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Double> OFFENSE_ACCELERATION_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Double> ADVERSITY_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Double> EXISTENCE_REQUIRED_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Double> EXISTENCE_PROXIMITY_BLOCKS;
    public static final ForgeConfigSpec.ConfigValue<Double> FALL_ANALYSIS_SECONDS;

    /**
     * Horizontal fraction of water pace while swimming in lava with {@code Env_Lava}.
     * Vertical control is left exactly at water strength: lava used to have no usable rise at
     * all, so "slower than water" must apply to the part that was already fine.
     */
    public static final ForgeConfigSpec.ConfigValue<Double> LAVA_SWIM_SPEED_SCALE;

    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_DEFENSE;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_OFFENSE;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_ENVIRONMENT;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_DEBUFF;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_ADVERSITY;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_EXISTENCE;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_LOOT;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_CHAOS_GUARDIAN;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_MOVEMENT;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_MINING;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_COMBAT;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_PERCEPTION;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_MUTATION_AQUATIC;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_MUTATION_IMPACT;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_MUTATION_SEA_EYE;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_MUTATION_FLIGHT;
    public static final ForgeConfigSpec.DoubleValue FLIGHT_ALTITUDE;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_INVENTORY_ADAPTATION;
    public static final ForgeConfigSpec.DoubleValue INVENTORY_ADAPTATION_SECONDS;


    public static final ForgeConfigSpec.ConfigValue<Boolean> BRAZIER_HEAL_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> BRAZIER_HEAL_PER_SECOND;
    public static final ForgeConfigSpec.ConfigValue<Boolean> TOTEM_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Integer> TOTEM_ACCELERATION_TICKS;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ALTAR_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ALTAR_TRADE_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> TRADE_COST_GROWTH;
    public static final ForgeConfigSpec.ConfigValue<Integer> TRADE_MAX_ITEMS;
    public static final ForgeConfigSpec.ConfigValue<Integer> TRADE_MAX_XP;

    public static final ForgeConfigSpec.ConfigValue<Boolean> TRANSFER_ENABLED;

    public static final ForgeConfigSpec.ConfigValue<Boolean> RESONANCE_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> RESONANCE_BLOCKS;
    public static final ForgeConfigSpec.ConfigValue<Boolean> RESONANCE_PARTICLES;

    public static final ForgeConfigSpec.ConfigValue<Boolean> SHEDDING_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Integer> SHEDDING_RELEASE_BASE_TICKS;
    public static final ForgeConfigSpec.ConfigValue<Integer> SHEDDING_RELEASE_TICKS_PER_LEVEL;
    public static final ForgeConfigSpec.ConfigValue<Double> SHEDDING_REATTACH_TIMER_FACTOR;

    public static final ForgeConfigSpec.ConfigValue<Boolean> FIST_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Boolean> FIST_DAMAGE_ENABLED;
    public static final ForgeConfigSpec.DoubleValue FIST_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue FIST_DAMAGE_PER_LEVEL;
    public static final ForgeConfigSpec.DoubleValue FIST_DAMAGE_PER_ADAPTATION;
    public static final ForgeConfigSpec.DoubleValue FIST_DAMAGE_FIRST_KILLS;
    public static final ForgeConfigSpec.DoubleValue FIST_DAMAGE_KILL_GROWTH;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> FIST_DAMAGE_TIER_KILL_COST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> FIST_DAMAGE_TIER_MULTIPLIER;
    public static final ForgeConfigSpec.ConfigValue<Boolean> FIST_HARVEST_WITHOUT_TOOL;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> FIST_TIER_COST_MULTIPLIER;
    public static final ForgeConfigSpec.ConfigValue<Double> FIST_SPEED_SCALE;
    public static final ForgeConfigSpec.ConfigValue<Integer> FIST_FIRST_LEVEL_BLOCKS;
    public static final ForgeConfigSpec.ConfigValue<Double> FIST_LEVEL_COST_GROWTH;
    public static final ForgeConfigSpec.ConfigValue<Boolean> FIST_INSTABREAK_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> FIST_INSTABREAK_SPEED;
    public static final ForgeConfigSpec.ConfigValue<Boolean> FIST_INSTABREAK_DEFAULT_ON;
    public static final ForgeConfigSpec.ConfigValue<Boolean> FIST_LUCK_ENABLED;

    public static final ForgeConfigSpec.ConfigValue<Boolean> DARKNESS_LIGHTMAP_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> DARKNESS_LIGHTMAP_FLOOR;

    public static final ForgeConfigSpec.ConfigValue<Boolean> DIMENSION_IMPACT_FRAME_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Integer> DIMENSION_IMPACT_STYLE;
    public static final ForgeConfigSpec.ConfigValue<Integer> DIMENSION_IMPACT_MODE;
    public static final ForgeConfigSpec.ConfigValue<Double> DIMENSION_IMPACT_STRENGTH;
    public static final ForgeConfigSpec.ConfigValue<Double> DIMENSION_IMPACT_ABERRATION;
    public static final ForgeConfigSpec.ConfigValue<Double> DIMENSION_IMPACT_ZOOM;
    public static final ForgeConfigSpec.ConfigValue<Boolean> DIMENSION_IMPACT_SHAKE_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> DIMENSION_IMPACT_SHAKE_STRENGTH;
    public static final ForgeConfigSpec.ConfigValue<Boolean> DIMENSION_IMPACT_FLASH_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Integer> DIMENSION_IMPACT_FLASH_FRAMES;
    public static final ForgeConfigSpec.ConfigValue<Double> DIMENSION_IMPACT_FLASH_MS;
    public static final ForgeConfigSpec.ConfigValue<Double> DIMENSION_IMPACT_FLASH_STRENGTH;
    public static final ForgeConfigSpec.ConfigValue<Boolean> DIMENSION_IMPACT_TEXTURE_MASKS;
    public static final ForgeConfigSpec.ConfigValue<Boolean> DIMENSION_IMPACT_TEXTURE_STRETCH;
    public static final ForgeConfigSpec.ConfigValue<Boolean> DIMENSION_IMPACT_TEXTURE_SMOOTH_INVERT;
    public static final ForgeConfigSpec.ConfigValue<Boolean> DIMENSION_IMPACT_FOV_PUNCH_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> DIMENSION_IMPACT_FOV_PUNCH_STRENGTH;
    public static final ForgeConfigSpec.ConfigValue<Boolean> EXISTENCE_CINEMATIC_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Boolean> TIME_WARP_FILTER;

    

    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> MINING_SPEED_LEVELS;

    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> COOLDOWN_RECOVERY_LEVELS;

    public static final ForgeConfigSpec.ConfigValue<Double> IMPACT_STOMP_MIN_FALL;
    public static final ForgeConfigSpec.ConfigValue<Double> IMPACT_STOMP_DAMAGE_PER_BLOCK;
    public static final ForgeConfigSpec.ConfigValue<Double> IMPACT_STOMP_RADIUS;

    public static final ForgeConfigSpec.ConfigValue<Double> AQUATIC_SWIM_SPEED_BONUS;

    public static final ForgeConfigSpec.ConfigValue<Boolean> DIVE_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> DIVE_RADIUS;
    public static final ForgeConfigSpec.ConfigValue<Double> DIVE_DAMAGE;
    public static final ForgeConfigSpec.ConfigValue<Double> DIVE_SPEED;
    public static final ForgeConfigSpec.ConfigValue<Double> DIVE_MIN_FALL;
    public static final ForgeConfigSpec.ConfigValue<Integer> DIVE_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.ConfigValue<Integer> DIVE_MAX_BLOCKS;

    public static final ForgeConfigSpec.ConfigValue<Boolean> TIME_WARP_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> TIME_WARP_SPEED;
    public static final ForgeConfigSpec.ConfigValue<Double> TIME_WARP_RADIUS;
    public static final ForgeConfigSpec.ConfigValue<Integer> TIME_WARP_DURATION_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Integer> TIME_WARP_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Boolean> TIME_WARP_PLAYERS;

    public static final ForgeConfigSpec.ConfigValue<Double> SLASH_CUT_FRAC_MIN;
    public static final ForgeConfigSpec.ConfigValue<Double> SLASH_CUT_FRAC_MAX;
    public static final ForgeConfigSpec.ConfigValue<Double> SLASH_CUT_SCRATCH_DAMAGE;
    public static final ForgeConfigSpec.ConfigValue<Integer> SLASH_CUT_SCRATCH_FIRE_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<Integer> SLASH_CUT_SCRATCH_THROTTLE_TICKS;
    public static final ForgeConfigSpec.ConfigValue<Double> SLASH_CUT_NOTIFY_RADIUS;

    public static final ForgeConfigSpec.ConfigValue<Boolean> SKILL_ISSUE_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> SKILL_ISSUE_RADIUS;
    public static final ForgeConfigSpec.ConfigValue<Double> SKILL_ISSUE_STRENGTH;
    public static final ForgeConfigSpec.ConfigValue<Double> SKILL_ISSUE_MAX_DISTANCE;

    public static final ForgeConfigSpec.ConfigValue<Boolean> DIMENSION_DESTROY_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Integer> DIMENSION_DESTROY_PERCENT;

    public static final ForgeConfigSpec.ConfigValue<Integer> CONTACT_IMMUNITY_LEVEL;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> CONTACT_PROTECTION_LEVELS;

    public static final ForgeConfigSpec.ConfigValue<Boolean> INSTANT_STARVE;
    public static final ForgeConfigSpec.ConfigValue<Integer> STARVE_HUNGER_FLOOR;
    public static final ForgeConfigSpec.ConfigValue<Boolean> RAPID_FALL_ANALYSIS;
    public static final ForgeConfigSpec.ConfigValue<Integer> VOICE_VOLUME;

    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> DEFENSE_REDUCTION_LEVELS;
    public static final ForgeConfigSpec.ConfigValue<Boolean> FULL_IMMUNITY_AT_MAX;
    public static final ForgeConfigSpec.ConfigValue<Boolean> FULL_IMMUNITY_MIGRATION_DONE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> DEFENSE_HEAL_RATIO_LEVELS;
    public static final ForgeConfigSpec.ConfigValue<Integer> DEFENSE_LV8_IFRAMES_TICKS;
    public static final ForgeConfigSpec.ConfigValue<Integer> EXISTENCE_REFLECT_IFRAMES_TICKS;
    public static final ForgeConfigSpec.ConfigValue<Boolean> LV8_IFRAMES_MIGRATION_DONE;

    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> REGEN_SPEED_LEVELS;
    public static final ForgeConfigSpec.ConfigValue<Double> REGEN_HP_THRESHOLD;
    public static final ForgeConfigSpec.ConfigValue<Boolean> THERMAL_REGEN_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> THERMAL_REGEN_HP_PER_SECOND;

    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> OFFENSE_DAMAGE_LEVELS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> OFFENSE_CRIT_LEVELS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> OFFENSE_ARMOR_PEN_LEVELS;
    public static final ForgeConfigSpec.ConfigValue<Double> DIMENSION_SLASH_HP_PERCENT;
    public static final ForgeConfigSpec.ConfigValue<Double> DIMENSION_SLASH_CHANCE;

    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> LOOT_BONUS_LEVELS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> LOOT_KILL_THRESHOLDS;

    public static final ForgeConfigSpec.ConfigValue<Double> BONUS_DAMAGE_PCT;
    public static final ForgeConfigSpec.ConfigValue<Double> BONUS_CRIT_PCT;
    public static final ForgeConfigSpec.ConfigValue<Double> BONUS_HP_PCT;
    public static final ForgeConfigSpec.ConfigValue<Double> BONUS_ARMOR_FLAT;

    public static final ForgeConfigSpec.ConfigValue<Double> EXISTENCE_REFLECT_MULTIPLIER;

    public static final ForgeConfigSpec.ConfigValue<Boolean> HUD_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ABILITY_HUD_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Double> HUD_SCALE;
    public static final ForgeConfigSpec.ConfigValue<Integer> HUD_OFFSET_X;
    public static final ForgeConfigSpec.ConfigValue<Integer> HUD_OFFSET_Y;
    public static final ForgeConfigSpec.ConfigValue<Integer> HUD_OPACITY;
    public static final ForgeConfigSpec.ConfigValue<Boolean> WHEEL_ABOVE_HEAD;
    public static final ForgeConfigSpec.ConfigValue<Double> WHEEL_SIZE;
    public static final ForgeConfigSpec.ConfigValue<Boolean> WHEEL_SHADER_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<Boolean> ENABLE_WHEEL_PARTICLES;

    public static final ForgeConfigSpec SERVER_SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;

    static {
        ForgeConfigSpec.Builder s = new ForgeConfigSpec.Builder();

        s.comment("--- Wheel of Adaptation: Core ---").push("core");

        MAX_SIMULTANEOUS_ADAPTATIONS = s
                .comment("How many analysis processes can run at the same time.")
                .defineInRange("maxConcurrentAnalysis", 5, 1, 20);
        ADAPTATION_HEAL_AMOUNT = s
                .comment("HP restored each time an adaptation finishes.")
                .defineInRange("healOnComplete", 50, 0, 500);
        RESET_ADAPTATIONS_ON_DEATH = s
                .comment("Wipe all stored adaptations when the wearer dies.")
                .define("clearOnDeath", false);
        KEEP_DATA_ON_UNEQUIP = s
                .comment("Preserve progress on the item itself so it carries over when re-equipped.")
                .define("persistOnItem", true);

        s.pop();

        s.comment("--- Analysis Speed ---").push("timing");

        ENV_ANALYSIS_SECONDS = s
                .comment("Seconds of exposure needed to decode an environmental hazard.")
                .defineInRange("envAnalysisTime", 3.0, 0.1, 300.0);
        DEBUFF_ANALYSIS_SECONDS = s
                .comment("Seconds of exposure needed to decode a status effect.")
                .defineInRange("debuffAnalysisTime", 3.0, 0.1, 300.0);
        DEFENSE_ANALYSIS_SECONDS = s
                .comment("Base seconds to decode a new damage type after first contact.")
                .defineInRange("defenseAnalysisTime", 8.0, 0.1, 300.0);
        DEFENSE_ACCELERATION_SECONDS = s
                .comment("Seconds shaved off a running defense analysis each time the player is hit again.")
                .defineInRange("defenseHitAcceleration", 1.0, 0.0, 60.0);
        OFFENSE_ANALYSIS_SECONDS = s
                .comment("Base seconds to decode a mob's offensive pattern.")
                .defineInRange("offenseAnalysisTime", 8.0, 0.1, 300.0);
        OFFENSE_ACCELERATION_SECONDS = s
                .comment("Seconds shaved off offense analysis per hit landed on the target.")
                .defineInRange("offenseHitAcceleration", 1.0, 0.0, 60.0);
        ADVERSITY_COOLDOWN_SECONDS = s
                .comment("Minimum seconds between two Adversity triggers.")
                .defineInRange("adversityCooldown", 30.0, 1.0, 600.0);
        EXISTENCE_REQUIRED_SECONDS = s
                .comment("Seconds of sustained boss combat after the first hit (deal or receive) before existence adaptation completes.",
                        "Intentionally much slower than a full Lv8 offense analysis (~3 min at defaults).")
                .defineInRange("existenceRequiredSeconds", 240.0, 5.0, 36000.0);
        EXISTENCE_PROXIMITY_BLOCKS = s
                .comment("How close an adapted-progress boss has to stay for its existence timer to keep running.",
                        "Large arenas (e.g. Draconic Evolution's Chaos Guardian) may need a bigger radius.")
                .defineInRange("existenceProximityBlocks", 96.0, 16.0, 512.0);
        FALL_ANALYSIS_SECONDS = s
                .comment("Seconds of fall exposure before the fall adaptation finishes.")
                .defineInRange("fallAnalysisTime", 3.0, 0.1, 300.0);

        s.pop();

        s.comment("--- Environment Adaptations ---").push("environment");

        LAVA_SWIM_SPEED_SCALE = s
                .comment("Env_Lava makes lava behave like water, only slower.",
                        "This is the horizontal share of water pace while swimming: 0.8 means",
                        "four fifths of the speed and the same responsiveness. Vertical control",
                        "(holding jump to rise, sneaking to sink) is deliberately NOT scaled --",
                        "lava previously had almost no usable rise at all, so there is nothing",
                        "to slow down there. 1.0 would make lava exactly as fast as water.")
                .defineInRange("lavaSwimSpeedScale", 0.8D, 0.2D, 1.0D);

        s.pop();

        s.comment("--- Module Toggles ---").push("modules");

        ENABLE_DEFENSE = s.comment("Decode incoming damage patterns for reduction.").define("defense", true);
        ENABLE_OFFENSE = s.comment("Decode mob weaknesses for bonus damage and armor penetration.").define("offense", true);
        ENABLE_ENVIRONMENT = s.comment("Decode hazards like lava, drowning, void, darkness, ice, etc.").define("environment", true);
        ENABLE_DEBUFF = s.comment("Decode harmful status effects for immunity.").define("debuff", true);
        ENABLE_ADVERSITY = s.comment("Allow the Adversity mechanism (survive lethal blow → mass analysis).").define("adversity", true);
        ENABLE_EXISTENCE = s.comment("Allow existence adaptation against bosses (full immunity to boss + attacks).").define("existence", true);
        ENABLE_LOOT = s.comment("Decode drop tables of mobs for extra loot rolls.").define("loot", true);
        ENABLE_CHAOS_GUARDIAN = s.comment("Draconic Evolution compat: dedicated adaptation to the Chaos Guardian and all its attacks.",
                        "Once Existence_ChaosGuardian is decoded: full immunity to the guardian, its parts,",
                        "fireballs, laser (including the charged twin beam that normally bypasses damage events),",
                        "summoned guardian withers and crystals. Also enables reflection and minion inheritance.")
                .define("chaosGuardian", true);
        ENABLE_MOVEMENT = s.comment("Decode movement restrictions imposed by blocks:",
                        "soul sand, honey block, powder snow, sweet berry bushes and bubble columns.",
                        "Exposure starts the usual analysis task; completion removes the restriction.")
                .define("movement", true);
        ENABLE_MINING = s.comment("Decode mining labor: breaking blocks trains a permanent mining speed bonus (Lv1-8).")
                .define("mining", true);
        ENABLE_COMBAT = s.comment("Decode combat discomforts: the 1.9 attack cooldown penalty",
                        "(leveled reduction, MAX ignores it) and axe shield-disabling (one-time immunity).")
                .define("combat", true);
        ENABLE_PERCEPTION = s.comment("Decode perception limitations: steady gaze removes the hurt-camera shake.")
                .define("perception", true);

        s.pop();


        s.comment("--- Ritual Blocks ---").push("ritual");
        BRAZIER_HEAL_ENABLED = s.comment("The Adaptation Brazier heals a wheel-wearer standing",
                        "within 5 blocks. A flat amount per second per brazier, so a field of them",
                        "is worth more than one but never more than is missing.")
                .define("brazierHealEnabled", true);
        BRAZIER_HEAL_PER_SECOND = s.defineInRange("brazierHealPerSecond", 0.5D, 0.0D, 20.0D);
        TOTEM_ENABLED = s.comment("The Wheel Totem advances the analyses already running for a",
                        "wheel-wearer within 6 blocks. It grants nothing, so it is worth nothing to",
                        "a player with nothing to analyse.")
                .define("totemEnabled", true);
        TOTEM_ACCELERATION_TICKS = s.defineInRange("totemAccelerationTicks", 20, 0, 400);
        ALTAR_ENABLED = s.comment("The Resonance Altar adds one rung to a wheel-wearer's Resonance",
                        "within 8 blocks. It raises the rung rather than widening the search, so",
                        "stacking altars cannot stand in for other players.")
                .define("altarEnabled", true);
        ALTAR_TRADE_ENABLED = s.comment("Right-clicking the altar opens a trade: put an offering",
                        "item in the upper slot and the wheel in the other, and it offers what that",
                        "item opens up. Two kinds of offering, one list: an item on the stone's",
                        "former price list buys the adaptation it names (ru.adaptionwheel.server.",
                        "DomainExchange), and a mob's own drop buys that mob's adaptations -- the",
                        "ability to hurt it, and the ability to take more from it (data/adaptionwheel/",
                        "domain_altar/<mob_path>.json). The item is the price, plus experience",
                        "levels, and an adaptation the wheel has already finished is not offered at",
                        "all. This is the altar's trade, so it is switched off on its own; the",
                        "resonance aura above is a separate switch.")
                .define("altarTradeEnabled", true);
        TRADE_COST_GROWTH = s.comment("One purchase is ONE level of an adaptation, not the whole",
                        "thing, so an adaptation that goes to level 8 is bought eight times. This is",
                        "what each of those purchases costs more than the last: the price of a level",
                        "is multiplied by this, once per level already held, so 2.0 doubles it. The",
                        "floor is the first level's own price -- one item for a mob's drop, or the",
                        "recipe's price -- and the ladder by kind is 1/2/3/4 experience levels.",
                        "Growth stops at the two caps below, which is what keeps the last levels",
                        "reachable instead of astronomically priced.")
                .defineInRange("tradeCostGrowth", 2.0D, 1.0D, 8.0D);
        TRADE_MAX_ITEMS = s.comment("Ceiling on the item side of one purchase's price.")
                .defineInRange("tradeMaxItems", 32, 1, 64);
        TRADE_MAX_XP = s.comment("Ceiling on the experience side of one purchase's price, in",
                        "whole levels -- the same integer vanilla stores, so part of a level has",
                        "nowhere to live and is never charged.")
                .defineInRange("tradeMaxXp", 30, 1, 128);
        s.pop();

        s.comment("--- Adaptation Transfer ---").push("transfer");
        TRANSFER_ENABLED = s.comment("Right-clicking another player with the wheel in hand hands",
                        "them your most developed adaptation that they do not have. Repeated",
                        "clicks walk down your own list. Nothing is invented: what they gain is",
                        "exactly what you gave up, at the same level.")
                .define("enabled", true);
        s.pop();

        s.comment("--- Resonance ---").push("resonance");
        RESONANCE_ENABLED = s.comment("Adapted players within range strengthen each other. The buff",
                        "rung counts OTHER wheel-wearers nearby and saturates at its maximum, so a",
                        "large group is not proportionally stronger than a small one.")
                .define("enabled", true);
        RESONANCE_BLOCKS = s.comment("Radius in blocks")
                .defineInRange("blocks", 12.0D, 2.0D, 64.0D);
        RESONANCE_PARTICLES = s.comment("Draw a small burst at a wearer's feet when their rung rises")
                .define("particles", true);
        s.pop();

        s.comment("--- Shedding ---").push("shedding");
        SHEDDING_ENABLED = s.comment("A player may deliberately shed (give up) one of their adaptations",
                        "for a Wild Release burst. Nothing is lost for good: the concept becomes",
                        "re-analysable immediately, and at a fraction of the original time, because",
                        "the wheel remembers what it already worked out. Shedding is a swap, not a price.",
                        "Deliberately there is no downside anywhere in this feature: the point of the",
                        "wheel is that it can do anything, so acting on it must never be a trap.")
                .define("enabled", true);
        SHEDDING_RELEASE_BASE_TICKS = s.comment("Wild Release duration at level 1, in ticks")
                .defineInRange("releaseBaseTicks", 200, 20, 12000);
        SHEDDING_RELEASE_TICKS_PER_LEVEL = s.comment("Extra Wild Release ticks per level of a shed",
                        "leveled adaptation")
                .defineInRange("releaseTicksPerLevel", 40, 0, 1200);
        SHEDDING_REATTACH_TIMER_FACTOR = s.comment("How much of the original analysis time a re-shed",
                        "concept costs the second time, as a fraction. 0.35 means it re-adapts in",
                        "about a third of the time; 1.0 would make shedding pointless.")
                .defineInRange("reattachTimerFactor", 0.35D, 0.05D, 1.0D);
        s.pop();

        s.comment("--- Discomfort Scaling ---").push("discomfortScaling");

        MINING_SPEED_LEVELS = s.comment("Mining speed bonus % at each Mine_Labor level (1-8).",
                        "Early levels are deliberately strong enough to feel (a bare +5 % read as 'not working').")
                .defineList("miningSpeedPct", doubleList(new double[]{15, 30, 50, 75, 105, 140, 185, 240}), AdaptionConfig::isDouble);
        COOLDOWN_RECOVERY_LEVELS = s.comment("Share of the attack-cooldown damage penalty removed per Combat_Cooldown level.",
                        "100 = fully ignore the cooldown; values are % of the missing charge restored.",
                        "Only visible while attacking BELOW full charge (full swings have no penalty to remove).")
                .defineList("cooldownRecoveryPct", doubleList(new double[]{25, 42, 56, 70, 82, 91, 97, 100}), AdaptionConfig::isDouble);

        s.pop();

        s.comment("--- Combo Mutations ---").push("mutations");

        ENABLE_MUTATION_AQUATIC = s.comment("Aquatic Mastery: unlocked by Env_Liquid + Env_Drowning.",
                        "Grants a large permanent swim speed boost and faster underwater mining.")
                .define("aquaticMastery", true);
        ENABLE_MUTATION_IMPACT = s.comment("Impact Mastery: unlocked by Env_FallDamage + Env_Knockback.",
                        "Landing from great heights unleashes a damaging shockwave.")
                .define("impactMastery", true);
        IMPACT_STOMP_MIN_FALL = s.comment("Minimum fall distance (blocks) to trigger the Impact shockwave.",
                        "This is a hard floor: no synergy lowers it, so a stomp always means a real fall.")
                .defineInRange("impactMinFallDistance", 7.0, 1.0, 200.0);
        IMPACT_STOMP_DAMAGE_PER_BLOCK = s.comment("Shockwave damage per block fallen above the threshold.")
                .defineInRange("impactDamagePerBlock", 2.0, 0.0, 100.0);
        IMPACT_STOMP_RADIUS = s.comment("Shockwave radius in blocks.")
                .defineInRange("impactRadius", 3.5, 1.0, 32.0);
        AQUATIC_SWIM_SPEED_BONUS = s.comment("Swim acceleration bonus added by Aquatic Mastery.",
                        "This replaces Env_Liquid's smaller bonus instead of stacking with it.",
                        "Keep this small: it multiplies vanilla's water acceleration on top of the",
                        "water-efficiency and movement-speed bonuses, so 0.2 is already roughly a",
                        "maxed wheel swimming as fast as it sprints on land.")
                .defineInRange("aquaticSwimSpeedBonus", 0.20, 0.0, 0.35);
        ENABLE_MUTATION_SEA_EYE = s.comment("Sea Eye: unlocked by Env_Liquid + Env_Drowning + Env_Lava.",
                        "Removes the liquid fog the camera reports: clear sight underwater, in lava",
                        "and in any modded liquid whose fog comes from the same camera query.")
                .define("seaEye", true);
        ENABLE_MUTATION_FLIGHT = s.comment("Flight: unlocked at altitude 310+ together with Contact_phantom Lv.8",
                        "and an adaptation to levitation. Grants creative-style flight.")
                .define("flight", true);
        FLIGHT_ALTITUDE = s.comment("Minimum Y (blocks) the wheel must have reached for Flight.")
                .defineInRange("flightAltitude", 310.0, 1.0, 4096.0);

        ENABLE_INVENTORY_ADAPTATION = s.comment("Inventory adaptation: fill every one of the 36 slots plus",
                        "the offhand to earn a 50 slot personal cache (key: the mod's cache key).",
                        "The extra slots are their OWN storage, never the vanilla inventory array,",
                        "so nothing you are carrying can be overwritten by them.")
                .define("inventoryAdaptation", true);
        INVENTORY_ADAPTATION_SECONDS = s.comment("Seconds of a full inventory for the analysis to finish.")
                .defineInRange("inventoryAnalysisSeconds", 60.0, 1.0, 3600.0);

        s.comment("--- Martial Arts (the punching fist, five material stages) ---").push("fistDamage");
        FIST_DAMAGE_ENABLED = s.comment("Martial Arts: unlocked by killing a hostile mob with a bare",
                        "hand -- a KILL, with the last blow landed by the hand and nothing in it that adds",
                        "attack damage. Every level is trained the same way, and the stages run",
                        "wood > stone > iron > diamond > netherite, 8 levels each, a stage opening",
                        "only when the previous one is maxed. The bonus is ADDED to a weapon's damage",
                        "rather than replacing it, so a Sword of Extermination stacks on top.")
                .define("enabled", true);
        FIST_DAMAGE_FIRST_KILLS = s.comment("Bare-handed hostile kills for level 1 of the first stage.")
                .defineInRange("firstLevelKills", 3.0, 1.0, 10000.0);
        FIST_DAMAGE_KILL_GROWTH = s.comment("Each level costs this multiple more kills than the last.")
                .defineInRange("levelCostGrowth", 1.6, 1.0, 10.0);
        FIST_DAMAGE_TIER_KILL_COST = s.comment("Per-stage kill cost multiplier, Wood > Stone > Iron >",
                        "Diamond > Netherite. Must have exactly one entry per stage; a wrong-length",
                        "list is ignored and the defaults are used instead.")
                .defineList("tierKillCost", doubleList(DEFAULT_FIST_DAMAGE_TIER_KILL_COST),
                        AdaptionConfig::isDouble);
        FIST_DAMAGE_TIER_MULTIPLIER = s.comment("Per-stage damage multiplier, same order. This is what makes",
                        "the later stages hit for dramatically more than the early ones.")
                .defineList("tierDamageMultiplier",
                        doubleList(DEFAULT_FIST_DAMAGE_TIER_MULTIPLIER),
                        AdaptionConfig::isDouble);
        FIST_DAMAGE_BASE = s.comment("Flat bonus damage of a level-1 punch, before the stage multiplier.")
                .defineInRange("baseDamage", 1.0, 0.0, 1000.0);
        FIST_DAMAGE_PER_LEVEL = s.comment("Bonus damage added per level above the first.")
                .defineInRange("damagePerLevel", 0.75, 0.0, 1000.0);
        FIST_DAMAGE_PER_ADAPTATION = s.comment("The fist also scales with how much the wheel knows: each",
                        "adaptation adds this fraction of the whole bonus.",
                        "This used to be 0.04, which made the adapt count almost decorative: even at",
                        "150 adaptations that is only x7, below Diamond's x8 stage multiplier and less",
                        "than half of Netherite's x16. So the thing that scales with how much you have",
                        "adapted was weaker than a single material tier, which is backwards.",
                        "At 0.15 the curve lands where it should: x10 at 60 adaptations (between",
                        "Diamond and Netherite) and x16 at 100, i.e. a well-developed wheel reaches",
                        "Netherite by breadth rather than by 40 bare-handed kills.").comment()
                .defineInRange("damagePerAdaptation", 0.15, 0.0, 10.0);
        // Closed HERE, where the section is defined. It used to stay open, so fistMastery,
        // skillIssue and dimensionDestroy were all written one level too deep
        // (mutations.fistDamage.fistMastery.*) and the tracker could not find the keys at the
        // documented paths, silently resetting whatever the player had set there.
        s.pop();

        s.comment("--- Fist Mastery (Mutation_Fist: adaptation to breaking) ---").push("fistMastery");
        FIST_ENABLED = s.comment("Fist Mastery: max Mine_Labor and break a stone block bare-handed to",
                        "unlock a tool-less fist. The fist then advances through five materials",
                        "(Wood > Stone > Iron > Diamond > Netherite), 8 levels each.")
                .define("enabled", true);
        FIST_HARVEST_WITHOUT_TOOL = s.comment("Let the fist actually collect the blocks it breaks.",
                        "Off = the fist only mines faster but tool-gated blocks still drop nothing.")
                .define("harvestWithoutTool", true);
        FIST_FIRST_LEVEL_BLOCKS = s.comment("Blocks of the current tier's own material needed for its first level.")
                .defineInRange("firstLevelBlocks", 10, 1, 100000);
        FIST_LEVEL_COST_GROWTH = s.comment("Cost growth per level inside a tier (cost *= this each level).")
                .defineInRange("levelCostGrowth", 1.35, 1.0, 10.0);
        FIST_TIER_COST_MULTIPLIER = s.comment("Per-tier cost multiplier, Wood > Stone > Iron >",
                        "Diamond > Netherite. This is what makes each new material progressively",
                        "harder to reach on top of its blocks being rarer and slower to break.",
                        "Must have exactly one entry per material; a wrong-length list is ignored.")
                .defineList("tierCostMultiplier", doubleList(DEFAULT_FIST_TIER_COST),
                        AdaptionConfig::isDouble);
        FIST_SPEED_SCALE = s.comment("Multiplier on the vanilla tool speed the fist copies.",
                        "Each tier mines as fast as the pickaxe of the same material (wooden 2x,",
                        "stone 4x, iron 6x, diamond 8x, netherite 9x in 1.21.1) — those",
                        "numbers are READ from the items at runtime, not copied here. 1.0 = exact",
                        "parity; raise it to make the fist outrun its tool equivalent.")
                .defineInRange("fistSpeedScale", 1.0, 0.1, 20.0);
        FIST_INSTABREAK_ENABLED = s.comment("Netherite level 8 grants Instabreak: every breakable block is",
                        "removed in a single tick. Toggled in game with the Instabreak keybind.")
                .define("instabreakEnabled", true);
        FIST_INSTABREAK_SPEED = s.comment("Mining speed used while Instabreak is active. Must exceed the",
                        "hardest block's destroy speed by a wide margin (obsidian is 50).",
                        "Vanilla blocks with destroy speed -1, such as bedrock, stay unbreakable.")
                .defineInRange("instabreakSpeed", 20000.0, 100.0, 1000000.0);
        FIST_INSTABREAK_DEFAULT_ON = s.comment("Whether Instabreak starts switched on the moment it is unlocked.")
                .define("instabreakDefaultOn", false);
        FIST_LUCK_ENABLED = s.comment("The fist's luck: every tier that much more of whatever an ore",
                        "drops, and the same multiple of its experience. Scales 1/2/3/5/10x by tier",
                        "(wood/stone/iron/diamond/netherite) and applies only to the blocks in the",
                        "adaptionwheel:fist_luck block tag, which ships holding #minecraft:ores.",
                        "Wood and stone are untouched, so stone farming stays where vanilla left it.")
                .define("luckEnabled", true);
        s.pop();

        s.comment("--- Skill Issue (Combat_SkillIssue) ---").push("skillIssue");
        SKILL_ISSUE_ENABLED = s.comment("Skill Issue: projectiles from adapted bows/crossbows/tridents gently home in,",
                        "but ONLY onto entities whose bodies lie close to the arrow's flight path.",
                        "Shooting into empty space stays completely untouched - no target near the path, no correction.")
                .define("enabled", true);
        SKILL_ISSUE_RADIUS = s.comment("How far (blocks) an entity may sit from the flight path to be catchable.",
                        "'Close' counts after subtracting the entity's own half-width.")
                .defineInRange("radius", 2.0, 0.5, 8.0);
        SKILL_ISSUE_STRENGTH = s.comment("Steering blend per tick: 0 = vanilla flight, 1 = instant lock-on.",
                        "Values around 0.4-0.5 convert a near-miss within a couple of blocks of travel.")
                .defineInRange("strength", 0.45, 0.05, 1.0);
        SKILL_ISSUE_MAX_DISTANCE = s.comment("Maximum distance (blocks) ahead along the path where targets are considered.")
                .defineInRange("maxDistance", 16.0, 2.0, 64.0);
        s.pop();

        s.comment("--- Dimension Destroy (transcendence ultimate) ---").push("dimensionDestroy");
        DIMENSION_DESTROY_ENABLED = s.comment("Port of the original mod's Dimension Destroy: past the adaptation",
                        "threshold, Sword of Extermination swings tear three spatial rifts that sever",
                        "up to five lives each outright. Players are never targeted.")
                .define("enabled", true);
        DIMENSION_DESTROY_PERCENT = s.comment(
                        "Share of all adaptations, in percent, required to unlock Dimension Destroy.",
                        "Counted against everything the All Adaptation item can grant: the registry,",
                        "every harmful status effect, and Contact_/Offense_NPC_/Drop_NPC_/Existence_",
                        "for every living entity, modded ones included -- so the requirement scales",
                        "with the world's content. 80 means four fifths of everything that exists.",
                        "A fixed count was the old shape and vanilla 1.21.1 has 331 concepts in total,",
                        "so its default of 450 sat above the ceiling: the feature could not unlock.",
                        "100 requires literally everything; 1 unlocks on the first adaptation.")
                .defineInRange("requiredPercent", 80, 1, 100);
        s.pop();

        s.pop();

        s.comment("--- Dive (active ability) ---").push("dive");
        DIVE_ENABLED = s.comment("Dive: while flying or falling, press the ability key to slam straight",
                        "down. The landing carves a crater and damages everything around it.",
                        "Unlocked by adapting to fall damage or by the Flight mutation.")
                .define("enabled", true);
        DIVE_RADIUS = s.comment("Crater radius in blocks. The ability is designed around a 5-10 block",
                        "impact, so the default sits in the middle of that band.")
                .defineInRange("radius", 6.0, 5.0, 10.0);
        DIVE_DAMAGE = s.comment("Damage dealt to each living entity other than the diver inside the radius.")
                .defineInRange("damage", 8.0, 0.0, 1000.0);
        DIVE_SPEED = s.comment("Downward speed held for the whole dive, in blocks per tick.",
                        "Vanilla terminal velocity is about 3.9 blocks/tick, so anything at or below",
                        "that is not a slam at all — it is falling. The default is roughly 1.5x",
                        "terminal velocity.")
                .defineInRange("speed", 6.0, 0.5, 12.0);
        DIVE_MIN_FALL = s.comment("Minimum accumulated fall distance that allows a dive when Flight is not",
                        "active. It stops a player from triggering the crater from a one-block hop.")
                .defineInRange("minFall", 3.0, 1.0, 64.0);
        DIVE_COOLDOWN_TICKS = s.comment("Cooldown between dives, in ticks (20 ticks = one second).")
                .defineInRange("cooldownTicks", 100, 0, 2400);
        DIVE_MAX_BLOCKS = s.comment("Hard cap on blocks removed by one landing. It protects large",
                        "radii and modded soft blocks from turning a single dive into a chunk-sized",
                        "hole; blocks are taken nearest-first, so a capped crater stays round.")
                .defineInRange("maxBlocks", 1500, 1, 4096);
        s.pop();

        s.comment("--- Time Warp (active ability) ---").push("timeWarp");
        TIME_WARP_ENABLED = s.comment("Time Warp: decimate entity ticks inside a sphere around the",
                        "wearer while the wearer moves normally. Activated with the existing R key.")
                .define("enabled", true);
        TIME_WARP_SPEED = s.comment("World speed inside the sphere. 0.2 means entities tick once",
                        "every five server ticks. The zone owner is always excluded.")
                .defineInRange("speed", 0.2, 0.05, 1.0);
        TIME_WARP_RADIUS = s.comment("Radius of the slowed sphere, in blocks.")
                .defineInRange("radius", 64.0, 4.0, 256.0);
        TIME_WARP_DURATION_SECONDS = s.comment("How long one zone lasts, in seconds.")
                .defineInRange("durationSeconds", 120, 1, 1200);
        TIME_WARP_COOLDOWN_SECONDS = s.comment("Cooldown after a zone ends, in seconds.")
                .defineInRange("cooldownSeconds", 10, 0, 600);
        TIME_WARP_PLAYERS = s.comment("Whether other players inside the sphere are slowed too.",
                        "The owner is excluded either way; off by default so PvP pacing is unchanged.")
                .define("slowPlayers", false);
        s.pop();

        s.comment("--- Slash Cut (cursed sword slices mobs during the sweep) ---").push("slashCut");
        SLASH_CUT_FRAC_MIN = s.comment("Minimum fraction of a mob's swept depth at which a cut lands.",
                        "Outside this band the sweep only scratches and ignites the target.")
                .defineInRange("fractionMin", 0.15, 0.0, 0.5);
        SLASH_CUT_FRAC_MAX = s.comment("Maximum fraction of a mob's swept depth at which a cut lands.")
                .defineInRange("fractionMax", 0.85, 0.5, 1.0);
        SLASH_CUT_SCRATCH_DAMAGE = s.comment("Damage dealt by a slash that misses the cutting band.")
                .defineInRange("scratchDamage", 4.0, 0.0, 100.0);
        SLASH_CUT_SCRATCH_FIRE_SECONDS = s.comment("Seconds of fire applied with a scratch cut.")
                .defineInRange("scratchFireSeconds", 4, 0, 60);
        SLASH_CUT_SCRATCH_THROTTLE_TICKS = s.comment("Minimum ticks between scratches on one mob.")
                .defineInRange("scratchThrottleTicks", 10, 0, 200);
        SLASH_CUT_NOTIFY_RADIUS = s.comment("Radius in blocks within which clients receive the cut geometry.")
                .defineInRange("notifyRadius", 192.0, 16.0, 512.0);
        s.pop();

        s.comment("--- Contact Defense ---").push("contactDefense");

        CONTACT_IMMUNITY_LEVEL = s
                .comment("An EARLIER contact level at which the player gains TOTAL immunity to that mob",
                        "(no damage, no red flash). A COMPLETED Contact_<mob> adaptation (level 8) is",
                        "ALWAYS total immunity to that one mob, regardless of this knob and regardless",
                        "of defenseScaling.fullImmunityAtMax: one harmless mob cannot starve any other",
                        "ladder of training damage, so the per-mob part ships always on. This knob only",
                        "cuts the same immunity in earlier: 1..7. 0 keeps it at the completed rung.",
                        "Category-wide Type_* defences (Mob Attacks included) stay on the reduction",
                        "table at level 8 while fullImmunityAtMax is false.")
                .defineInRange("immunityLevel", 0, 0, 64);
        CONTACT_PROTECTION_LEVELS = s
                .comment("Damage reduction % applied per contact level (1-8).",
                        "These are checked BEFORE the immunity level — so even without immunity,",
                        "high-level contact adaptations still provide meaningful protection.")
                .defineList("protectionPerLevel", doubleList(DEFENSE_REDUCTION), AdaptionConfig::isDouble);

        s.pop();

        s.comment("--- Shortcuts ---").push("shortcuts");

        INSTANT_STARVE = s
                .comment("Decode starvation immediately on first tick and refill hunger to full.")
                .define("instantStarve", true);
        STARVE_HUNGER_FLOOR = s
                .comment("Once adapted to hunger (Env_Starve), the hunger bar never drains below",
                        "this value (10 = half the bar, five drumsticks). Unlike the old full",
                        "refill this does NOT block eating: the bar is only lifted while it is",
                        "under the floor, so any food can still be eaten for its buffs and",
                        "saturation. 0 disables the floor entirely.")
                .defineInRange("starveHungerFloor", 10, 0, 20);
        RAPID_FALL_ANALYSIS = s
                .comment("Use a short dedicated timer for fall analysis instead of the generic env timer.")
                .define("rapidFall", true);
        VOICE_VOLUME = s
                .comment("Adaptation sound volume (0 = silent, 100 = max).")
                .defineInRange("voiceVolume", 100, 0, 100);
        ENABLE_WHEEL_PARTICLES = s
                .comment("Sparkle particles around the wheel above the head (denser while analyzing).")
                .define("wheelParticles", true);

        s.pop();

        s.comment("--- Defense Scaling (Lv1-8) ---").push("defenseScaling");

        DEFENSE_REDUCTION_LEVELS = s
                .comment("Flat damage reduction % at each defense level against that damage type.",
                        "This is the curve on the way to full adaptation, not the finished state:",
                        "see fullImmunityAtMax below.")
                .defineList("reductionPct", doubleList(DEFENSE_REDUCTION), AdaptionConfig::isDouble);
        FULL_IMMUNITY_AT_MAX = s
                .comment("At Lv8 of a damage type, or of a Contact_<mob> adaptation, this switch",
                        "nullifies the hit outright: no damage, no red flash, no knockback. It shipped",
                        "as the default, and it made a maxed Mob Attacks (Type_MOB) an ABSOLUTE",
                        "immunity -- no mob could ever hurt the wearer again, the Contact_<mob>",
                        "ladders could no longer train, and progression stopped. That report is why",
                        "the default is now false.",
                        "With it off, level 8 is the final state of the reduction table (60 %), the",
                        "Lv5+ lifesteal still applies and every landed hit grants the short Lv8",
                        "i-frames (see lv8IFramesTicks). Damage still arrives, so the contact and",
                        "offence ladders keep training past level 8.",
                        "Set it back to true if you want the old nullification capstone.",
                        "ALWAYS-ON exceptions, outside this switch: a completed Contact_<mob> is",
                        "total immunity to that one mob, and completed Projectiles (Type_Projectile)",
                        "and Miscellaneous (Type_Other) are total immunity to their whole category.",
                        "The one-time Env_* adaptations (fall, drowning, starvation, suffocation, void,",
                        "thorns) are already full immunity and are unaffected by this switch.",
                        "Lava is deliberately NOT covered by Env_Fire: it belongs to the one-time",
                        "Env_Lava adaptation, and the fire/lava split is load-bearing.",
                        "Damage that bypasses invulnerability (the /kill command) is never nullified.")
                .define("fullImmunityAtMax", false);
        FULL_IMMUNITY_MIGRATION_DONE = s
                .comment("Internal. Records that the fullImmunityAtMax value an install generated",
                        "while true was the shipped default has been corrected to false once, so a",
                        "player who deliberately turns it back on afterwards keeps it. Do not edit.")
                .define("fullImmunityMigrated", false);
        DEFENSE_HEAL_RATIO_LEVELS = s
                .comment("At Lv5+ a fraction of incoming damage is converted to healing.",
                        "Values are % of damage absorbed.")
                .defineList("lifestealPct", doubleList(DEFENSE_HEAL_RATIO), AdaptionConfig::isDouble);

        DEFENSE_LV8_IFRAMES_TICKS = s
                .comment("At Lv8 of a damage type you gain invulnerability after every hit.",
                        "Used when fullImmunityAtMax is false, which is now the default: a maxed",
                        "adaptation reduces damage by its table entry and every hit that lands",
                        "grants this window. With fullImmunityAtMax on, a maxed adaptation cancels",
                        "the hit outright, so there is nothing to grant i-frames for.",
                        "The original sets immuneTime = 120, which is 2 SECONDS there because Terraria",
                        "runs at 60 ticks a second. This used to be 120 here too, which is 6 seconds at",
                        "Minecraft's 20 -- a 3x mistranslation, and a brutal one: a mob in melee range",
                        "swings about every 20 ticks, so a 6 second window re-armed on each landed hit",
                        "left you permanently immune to that whole damage category, which is what",
                        "left mobs standing next to me unable to hurt me at all.",
                        "40 ticks is 2 seconds, i.e. the original's own value converted.",
                        "Note the original's own value does NOT survive that reasoning: its 120",
                        "Terraria ticks is 2 seconds, and a melee mob swings about every 20 ticks",
                        "there too, so in the original an Lv8 capstone is effectively immunity to that",
                        "damage category rather than i-frames. That was reported as a bug -- mobs",
                        "standing next to the player could not hurt them at all -- so when the table",
                        "is the only defence the default here is deliberately 10 ticks, half a second,",
                        "which is short enough to lapse between two melee swings and so actually",
                        "reduces damage instead of erasing it. Raise it to 40 for the original's",
                        "exact two seconds if you want that.")
                .defineInRange("lv8IFramesTicks", DEFAULT_LV8_IFRAMES_TICKS, 0, 1200);
        EXISTENCE_REFLECT_IFRAMES_TICKS = s
                .comment("I-frames granted by reflecting a boss's hit back at it.",
                        "The original grants max(immuneTime, 2) -- two Terraria ticks, about 33ms, which",
                        "is nothing at all; the reflection is meant to deny the boss its attack, not to",
                        "shield the player. This was 10 Minecraft ticks (half a second), which was doing",
                        "the job of a cooldown with the wrong tool.")
                .defineInRange("existenceReflectIFramesTicks", 1, 0, 200);
        LV8_IFRAMES_MIGRATION_DONE = s
                .comment("Internal. Records that the legacy lv8IFramesTicks value has been corrected",
                        "once, so a player who deliberately asks for 40 keeps it. Do not edit.")
                .define("lv8IFramesMigrated", false);

        s.pop();

        s.comment("--- Regeneration ---").push("regeneration");

        REGEN_HP_THRESHOLD = s
                .comment("Below this % of max HP the wheel begins injury analysis.")
                .defineInRange("hpThresholdPct", 50.0, 1.0, 100.0);
        THERMAL_REGEN_ENABLED = s
                .comment("Thermal Mastery mutation: heat-scaled regeneration (requires Env_Fire + Env_Lava).")
                .define("thermalRegenEnabled", true);
        THERMAL_REGEN_HP_PER_SECOND = s
                .comment("HP per second while standing in lava (scaled down by the heat factor in weaker heat).")
                .defineInRange("thermalRegenHpPerSecond", 2.0, 0.0, 100.0);
        REGEN_SPEED_LEVELS = s
                .comment("HP regenerated per second at each injury level.")
                .defineList("hpPerSecond", doubleList(INJURE_HEAL_SPEED), AdaptionConfig::isDouble);

        s.pop();

        s.comment("--- Offense Scaling (Lv1-8) ---").push("offenseScaling");

        OFFENSE_DAMAGE_LEVELS = s
                .comment("Flat bonus damage added per offense level.")
                .defineList("flatDamageBonus", doubleList(OFFENSE_DAMAGE_BONUS), AdaptionConfig::isDouble);
        OFFENSE_CRIT_LEVELS = s
                .comment("Crit chance % added per offense level.")
                .defineList("critChancePct", doubleList(OFFENSE_CRIT), AdaptionConfig::isDouble);
        OFFENSE_ARMOR_PEN_LEVELS = s
                .comment("Armor penetration % per offense level.")
                .defineList("armorPenPct", doubleList(OFFENSE_ARMOR_PEN), AdaptionConfig::isDouble);
        DIMENSION_SLASH_HP_PERCENT = s
                .comment("Bonus damage as % of target max HP when Dimension Slash triggers (Lv8 offense).")
                .defineInRange("dimensionSlashHpPct", 7.0, 0.0, 100.0);
        DIMENSION_SLASH_CHANCE = s
                .comment("Probability % for Dimension Slash to activate per hit at Lv8 offense.")
                .defineInRange("dimensionSlashChancePct", 6.0, 0.0, 100.0);

        s.pop();

        s.comment("--- Loot Scaling (Lv1-8) ---").push("lootScaling");

        LOOT_BONUS_LEVELS = s
                .comment("Extra loot roll multiplier % at each drop level.",
                        "100 = one extra roll, 1000 = ten extra rolls, etc.")
                .defineList("extraRollPct", doubleList(DROP_RATE_INCREASE), AdaptionConfig::isDouble);
        LOOT_KILL_THRESHOLDS = s
                .comment("Total kills of a mob required to reach each drop level.")
                .defineList("killThresholds", doubleList(DROP_RATE_KILLS), AdaptionConfig::isDouble);

        s.pop();

        s.comment("--- Cumulative Bonuses ---").push("cumulativeBonuses");

        BONUS_DAMAGE_PCT = s
                .comment("% damage bonus multiplied by the total number of completed adaptations.")
                .defineInRange("damagePctPerAdaptation", 0.5, 0.0, 100.0);
        BONUS_CRIT_PCT = s
                .comment("% crit bonus multiplied by the total number of completed adaptations.")
                .defineInRange("critPctPerAdaptation", 0.5, 0.0, 100.0);
        BONUS_HP_PCT = s
                .comment("% max HP bonus multiplied by the total number of completed adaptations.")
                .defineInRange("hpPctPerAdaptation", 0.5, 0.0, 100.0);
        BONUS_ARMOR_FLAT = s
                .comment("Flat armor points added per completed adaptation.")
                .defineInRange("armorPerAdaptation", 0.5, 0.0, 100.0);

        s.pop();

        s.comment("--- Existence Reflection ---").push("existenceReflection");

        EXISTENCE_REFLECT_MULTIPLIER = s
                .comment("Reflected damage multiplier applied to an adapted boss that touches the wearer",
                        "(the original mod reflects contact hits at 3x).")
                .defineInRange("reflectMultiplier", 3.0, 0.0, 100.0);

        s.pop();

        SERVER_SPEC = s.build();

        ForgeConfigSpec.Builder c = new ForgeConfigSpec.Builder();

        c.comment("--- Visual Settings ---").push("visual");

        TIME_WARP_FILTER = c.comment(
                        "Screen grade while the player stands inside a running Time Warp zone: the",
                        "frame is tinted icy and lifted with a pale cyan glow. Position-based, so",
                        "it comes on when you step in and leaves when you step out, for any zone.",
                        "Client-side only, so it works the same in singleplayer and on a server.",
                        "Purely visual.")
                .define("timeWarpScreenFilter", true);

        HUD_ENABLED = c.define("showAnalysisHud", true);
        ABILITY_HUD_ENABLED = c.comment("Show the active-ability card beside the hotbar once abilities exist.")
                .define("showAbilityHud", true);
        HUD_SCALE = c.defineInRange("hudScale", 0.8, 0.25, 3.0);
        HUD_OFFSET_X = c.defineInRange("hudOffsetX", -8, -500, 500);
        HUD_OFFSET_Y = c.defineInRange("hudOffsetY", 8, -500, 500);
        HUD_OPACITY = c.defineInRange("hudOpacity", 100, 5, 100);
        WHEEL_ABOVE_HEAD = c.define("renderWheelAboveHead", true);
        WHEEL_SIZE = c.defineInRange("wheelModelScale", 0.45, 0.1, 2.0);
        WHEEL_SHADER_ENABLED = c.comment(
                        "Draw the wheel with its own PBR metal shader, which reflects the sky, the sun",
                        "and the glowing blocks around it. Off falls back to the old per-vertex",
                        "lighting: the wheel still lights and still glows when adapted to darkness,",
                        "but it cannot reflect anything. Takes effect on the next frame.",
                        "The shader is one draw call per wheel with the environment evaluated per",
                        "pixel, so this is also the switch to reach for on a very weak GPU.")
                .define("wheelMetalShader", true);

        c.comment("--- Adaptation to Darkness (Env_Darkness) ---").push("darkness");
        DARKNESS_LIGHTMAP_ENABLED = c.comment("Light the wearer's surroundings by lifting the light map.",
                        "Written on the frame the game already rebuilds the map, so it is steady:",
                        "no duration to run out and nothing to flicker. Replaces the night vision",
                        "effect, which blinked out and back once per refresh window.")
                .define("darknessLightmapEnabled", true);
        DARKNESS_LIGHTMAP_FLOOR = c.comment("How bright the darkest areas become. 1.0 is flat white and",
                        "washes out all shading; 0.7 reads as night vision. Anything above this",
                        "floor keeps its own brightness, so torches still read as brighter.")
                .defineInRange("darknessLightmapFloor", 0.72, 0.0, 1.0);
        c.pop();

        c.comment("--- Dimension Destroy impact frame ---").push("dimensionImpactFrame");
        DIMENSION_IMPACT_FRAME_ENABLED = c.comment("Play a manga two-tone impact frame over the whole",
                        "screen when the wearer's own spatial rifts go out. Client-side only, and",
                        "only for rifts this player fired.")
                .define("dimensionImpactFrameEnabled", true);
        DIMENSION_IMPACT_STYLE = c.comment("Impact-frame palette, ported from the variants in TheShootingStar:",
                        "  0 = void ink (the original default)",
                        "  1 = crimson, black/red with a hot orange accent",
                        "  2 = azure, navy/cyan with a white-cyan accent",
                        "  3 = gold, near-black/gold with a white-gold accent",
                        "  4 = spectral, deep violet with a cyan/violet accent",
                        "  5 = negative, inverted white/black with a red accent",
                        "  6 = ember, charcoal with an orange-white accent",
                        "The palette applies to the paper/ink frame, the burst accents and the",
                        "alternating flash together, so the whole effect stays one object.")
                .defineInRange("dimensionImpactStyle", 0, 0, 6);
        DIMENSION_IMPACT_MODE = c.comment("Structure of the frame, independent of the palette:",
                        "  0 = standard two-tone with midtone screentone",
                        "  1 = line art: clean paper with inked silhouettes only",
                        "  2 = halftone: the screentone becomes the image, with larger dots")
                .defineInRange("dimensionImpactMode", 0, 0, 2);
        DIMENSION_IMPACT_STRENGTH = c.comment("How far the frame replaces the picture: 0 leaves the",
                        "world alone and only the chromatic aberration remains, 1 is fully drawn.")
                .defineInRange("dimensionImpactStrength", 1.0, 0.0, 1.5);
        DIMENSION_IMPACT_ZOOM = c.comment("Radial zoom blur at the opening of the frame, as a fraction of",
                        "screen distance. The original's ZoomBlur setting; 0 disables it and leaves",
                        "the chromatic aberration as the only lens distortion.")
                .defineInRange("dimensionImpactZoom", 0.55, 0.0, 1.5);
        DIMENSION_IMPACT_ABERRATION = c.comment("Radial red/blue split. The split grows with the square",
                        "of the distance from the centre of the screen, so the middle holds still.",
                        "0 disables it and leaves a plain two-tone frame.")
                .defineInRange("dimensionImpactAberration", 1.0, 0.0, 4.0);
        DIMENSION_IMPACT_SHAKE_ENABLED = c.comment("Shake the camera on the same clock as the frame.",
                        "Shares the panel's envelope exactly, so it cannot outlive it, and 0 turns",
                        "it off entirely if camera motion bothers you.")
                .define("dimensionImpactShakeEnabled", true);
        DIMENSION_IMPACT_SHAKE_STRENGTH = c.comment("Peak camera shake in degrees at full strength.",
                        "Around 1.5 is a firm punch; past 3 starts to fight the player's aim.")
                .defineInRange("dimensionImpactShakeStrength", 1.6, 0.0, 6.0);
        DIMENSION_IMPACT_FLASH_ENABLED = c.comment("Anime flash: alternate white and black over the whole",
                        "screen at the very start of the frame, on top of the two-tone panel. This is",
                        "the original mod's own mechanic (its option is called 'flash' and its",
                        "defaults are 2 frames over 100 ms).",
                        "",
                        "OFF by default. What it draws is a FULL-SCREEN white/black alternation,",
                        "and at the defaults below that is 5 full-field luminance reversals in",
                        "250 ms = 20 Hz, squarely inside the 3-25 Hz band where flicker provokes",
                        "photosensitive migraine. Frames and Ms are COUPLED through frames/Ms:",
                        "changing one alone does not lengthen the effect, it changes which effect",
                        "you get. To keep the flash but drop the strobe, set frames = 1 -- the",
                        "index is then always 0, so it is a single white pulse with no alternation",
                        "at all, whatever Ms says. Any value above 1 alternates.")
                .define("dimensionImpactFlashEnabled", false);
        DIMENSION_IMPACT_FLASH_FRAMES = c.comment("How many flashes the sequence contains. THE RATE IS",
                        "frames / durationMs and the two are coupled — change one without the other",
                        "and you get a different effect, not a longer one:",
                        "  more frames, same duration -> faster, up to a strobe;",
                        "  fewer frames, longer      -> slower, and it stops being a strobe at all",
                        "    and becomes a lingering white wash, which reads as a faded screen.",
                        "The defaults below are exactly 20 fps, the original mod's rate, held for",
                        "2.5x as long. To double the length, double BOTH numbers.")
                .defineInRange("dimensionImpactFlashFrames", 5, 1, 24);
        DIMENSION_IMPACT_FLASH_MS = c.comment("Total length of the flash sequence in ms, so each frame",
                        "holds durationMs/frames. The original mod used 100 ms for 2 frames, which is",
                        "the same 20 fps. Keep this well under the frame's 450 ms or the flash stops",
                        "being punctuation in front of the panel and becomes the event instead.")
                .defineInRange("dimensionImpactFlashMs", 250.0, 10.0, 400.0);
        DIMENSION_IMPACT_FLASH_STRENGTH = c.comment("Peak opacity of the alternation. Both halves use it, so",
                        "0.75 gives a 75% white then 75% black. A weak black half reads as dirt on",
                        "the screen rather than as an impact.")
                .defineInRange("dimensionImpactFlashStrength", 0.75, 0.0, 1.0);
        DIMENSION_IMPACT_TEXTURE_MASKS = c.comment(
                        "Use optional frame_N.png black/white masks from impact-frames, impact_frames or",
                        "adaptionwheel:textures/effect/frame_N.png. The mask is a black/white image whose",
                        "white areas keep the threshold-converted scene and whose black areas select its",
                        "inverse, which is how the original mod composed its frames by hand. Missing",
                        "masks leave the built-in procedural two-tone panel unchanged.")
                .define("dimensionImpactTextureMasks", true);
        DIMENSION_IMPACT_TEXTURE_STRETCH = c.comment(
                        "Stretch a frame mask to the screen; off preserves its aspect ratio and center-crops.")
                .define("dimensionImpactTextureStretch", false);
        DIMENSION_IMPACT_TEXTURE_SMOOTH_INVERT = c.comment(
                        "Blend mask luminance continuously between the paper/ink image and its inverse.",
                        "Off uses a hard black/white threshold, matching the original impact-frame shader.")
                .define("dimensionImpactTextureSmoothInvert", false);
        c.pop();
        DIMENSION_IMPACT_FOV_PUNCH_ENABLED = c.comment("Pull the FOV inward for the opening instant of the",
                        "frame, on the same clock as the panel. A narrowing lens on detonation reads as",
                        "the camera being yanked toward the rupture, rather than knocked back from it -",
                        "the 'something is being destroyed' register rather than the 'I got hit' one.",
                        "0 strength below has the same effect as disabling this.")
                .define("dimensionImpactFovPunchEnabled", true);
        DIMENSION_IMPACT_FOV_PUNCH_STRENGTH = c.comment("How much the FOV narrows at peak strength, as a",
                        "fraction of the current FOV. 0.12 is a firm but brief pull; past 0.3 starts to",
                        "feel like a zoom rather than a punch.")
                .defineInRange("dimensionImpactFovPunchStrength", 0.12, 0.0, 0.5);

        c.pop();

        c.comment("--- Existence cinematic ---").push("existenceCinematic");
        EXISTENCE_CINEMATIC_ENABLED = c.comment("Play the 9-second reward sequence once the existence",
                        "analysis bar fills. Purely cosmetic — the adaptation itself is granted",
                        "server-side the moment the bar fills, so disconnecting mid-sequence does",
                        "not cost you the reward. This is the original's cinematic, which is what",
                        "played instead of an instant grant; the bar and this are additive.")
                .define("existenceCinematicEnabled", true);
        c.pop();

        CLIENT_SPEC = c.build();
    }

    private static List<? extends Double> doubleList(double[] values) {
        return java.util.stream.DoubleStream.of(values).boxed().toList();
    }

    private static boolean isDouble(Object o) {
        return o instanceof Double;
    }

    public static double defenseReduction(int level) {
        return table(DEFENSE_REDUCTION_LEVELS, level, DEFENSE_REDUCTION);
    }

    public static double contactProtection(int level) {
        return table(CONTACT_PROTECTION_LEVELS, level, DEFENSE_REDUCTION);
    }

    public static double miningSpeedBonus(int level) {
        return table(MINING_SPEED_LEVELS, level, new double[]{15, 30, 50, 75, 105, 140, 185, 240});
    }

    public static double cooldownRecovery(int level) {
        return table(COOLDOWN_RECOVERY_LEVELS, level, new double[]{25, 42, 56, 70, 82, 91, 97, 100});
    }

    public static double fistTierCost(int tier) {
        java.util.List<? extends Double> configured = FIST_TIER_COST_MULTIPLIER.get();
        if (configured == null || configured.size() != ru.adaptionwheel.category.FistTiers.TIER_COUNT) {
            repairTierCostTable(configured == null ? -1 : configured.size());
            configured = FIST_TIER_COST_MULTIPLIER.get();
        }
        return listValue(FIST_TIER_COST_MULTIPLIER, tier, DEFAULT_FIST_TIER_COST);
    }

    private static void repairTierCostTable(int actualLength) {
        if (tierCostRepaired) {
            return;
        }
        tierCostRepaired = true;
        org.slf4j.LoggerFactory.getLogger(AdaptionConfig.class).warn(
                "adaptionwheel: mutations.fistMastery.tierCostMultiplier had {} entries but there are {} "
                        + "fist materials; resetting it to the defaults. Any custom per-material "
                        + "multipliers there have been discarded.",
                actualLength, ru.adaptionwheel.category.FistTiers.TIER_COUNT);
        FIST_TIER_COST_MULTIPLIER.set(doubleList(DEFAULT_FIST_TIER_COST));
    }

    private static boolean tierCostRepaired;

    public static int fistBlocksForNextLevel(int tier, int currentLevel) {
        double base = Math.max(1, FIST_FIRST_LEVEL_BLOCKS.get());
        double growth = Math.max(1.0, FIST_LEVEL_COST_GROWTH.get());
        double cost = base * Math.pow(growth, Math.max(0, currentLevel - 1)) * fistTierCost(tier);
        return Math.max(1, (int) Math.round(cost));
    }

    public static int fistKillsForNextLevel(int tier, int currentLevel) {
        double base = Math.max(1.0, FIST_DAMAGE_FIRST_KILLS.get());
        double growth = Math.max(1.0, FIST_DAMAGE_KILL_GROWTH.get());
        double cost = base * Math.pow(growth, Math.max(0, currentLevel - 1))
                * listValue(FIST_DAMAGE_TIER_KILL_COST, tier, DEFAULT_FIST_DAMAGE_TIER_KILL_COST);
        return Math.max(1, (int) Math.round(cost));
    }

    public static float fistDamageTierMultiplier(int tier) {
        return (float) listValue(FIST_DAMAGE_TIER_MULTIPLIER, tier, DEFAULT_FIST_DAMAGE_TIER_MULTIPLIER);
    }

    public static double defenseHealRatio(int level) {
        return table(DEFENSE_HEAL_RATIO_LEVELS, level, DEFENSE_HEAL_RATIO);
    }

    public static double regenSpeed(int level) {
        return table(REGEN_SPEED_LEVELS, level, INJURE_HEAL_SPEED);
    }

    public static double offenseDamageBonus(int level) {
        return table(OFFENSE_DAMAGE_LEVELS, level, OFFENSE_DAMAGE_BONUS);
    }

    public static double offenseCrit(int level) {
        return table(OFFENSE_CRIT_LEVELS, level, OFFENSE_CRIT);
    }

    public static double offenseArmorPen(int level) {
        return table(OFFENSE_ARMOR_PEN_LEVELS, level, OFFENSE_ARMOR_PEN);
    }

    public static double lootBonus(int level) {
        return table(LOOT_BONUS_LEVELS, level, DROP_RATE_INCREASE);
    }

    public static double lootKills(int level) {
        return table(LOOT_KILL_THRESHOLDS, level, DROP_RATE_KILLS);
    }

    public static int dropLevelFromKills(int kills) {
        int level = 0;
        for (int lv = 1; lv <= 8; lv++) {
            if (kills >= lootKills(lv)) {
                level = lv;
            }
        }
        return level;
    }

    private static double table(ForgeConfigSpec.ConfigValue<List<? extends Double>> config, int level, double[] fallback) {
        if (level < 1) {
            return 0;
        }
        return listValue(config, level - 1, fallback);
    }

    private static double listValue(ForgeConfigSpec.ConfigValue<List<? extends Double>> config, int index, double[] fallback) {
        if (index < 0) {
            return 0;
        }
        List<? extends Double> values = config.get();
        if (values == null || values.isEmpty()) {
            return fallback == null ? 0 : fallback[Math.min(index, fallback.length - 1)];
        }
        return values.get(Math.min(index, values.size() - 1));
    }

    private AdaptionConfig() {
    }
}
