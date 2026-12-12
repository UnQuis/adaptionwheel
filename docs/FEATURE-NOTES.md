# Feature notes (extracted from AGENTS.md)

## The six features added after the wheel awakening work

All six exist on **both** branches (`1.21.1` and `26.3`) and are configured, not hard-coded.

- **Adaptations can be switched off from the panel.** `PlayerAdaption.disabled` (a `Set<String>`) is the whole
  mechanism, and it rides inside `Extras` — see the codec trap below. The client's mirror is
  `ClientAdaption.DISABLED`. The switch is a small `fill()`-drawn switch on every row of
  `client/AdaptationWheelScreen.java`, clicked through `ToggleAdaptationPayload` (client→server intent only; the
  server rejects a concept the player does not have and is the only thing that mutates the set).
  **The deliberate split is the whole design**: `isAdapted`/`level` keep reporting what is *stored*, and only
  `active`/`levelOrZero` (both on `PlayerAdaption`) are what effects read. Anything else would make turning an
  adaptation off look like never having had it — and `DomainExchange.isFinished` would then sell it to the
  altar again, which is the exact thing a switch is supposed to prevent. Every effect site asks
  `data.active(...)`/`data.levelOrZero(...)`: the `Env_*` immunity blocks in `onAttack`/`onHurt`, the reduction
  loop, `applyOffense`, `applyEnvEffects`, `applyStats`, the debuff-denial loop, `MartialArts.bonus`,
  `adaptedExistenceTarget`, and `tickFlight` (which **revokes** `mayfly` again). `startTask` and
  `startOrAccelerate` both refuse to start or accelerate a disabled concept, so a disabled adaptation does not
  re-analyse either. `AdaptionHud` greys the row and prints `[OFF]`.
  **`active()` is only valid for ONE-TIME concepts — never call it on a leveled one.** `applyGrant` puts leveled
  concepts (`Type_*`, `Mine_Labor`, the fists' `Fist_*` stages, …) only in the `levels` map and never in the
  `adapted` set, so `active(Fist_Diamond)` is *always* false no matter the level. The server-side fist-speed gate
  ("same split as FistLuck") used exactly that accessor: the server silently returned hand speed while the raw
  client mined at fist speed, and every break snapped back in place (the client-faster-than-server shape). When
  the same gate was later mirrored to the client, the speed died on both sides instead — both fixes false, zero
  reverts, zero speed, a clean report of "dirt no longer breaks instantly". A reach-derived stage must gate on
  **`isEnabled(concept(tier))`**, not `active()` and not `levelOrZero(...) > 0` — `currentTier` already encodes
  reach, and a freshly-unlocked stage legitimately sits at level 0 (maxing Wood *is* why Stone speed applies).
  Pinned by `DisableTests.aLeveledStageIsGatedByIsEnabledNotActive`.
  **The client mirror needs the same two accessors or the switch is half a switch.** This was shipped broken and
  the server half hid it: the switch worked, the switch showed, the switch stopped the damage reduction — and the
  darkness lightmap kept lifting the lightmap anyway. `ClientAdaption` now carries `active`/`levelOrZero`
  identical to `PlayerAdaption`, and every client-side effect gate reads those: `client/DarknessLightmap`
  (`Env_Darkness`), `client/SeaEyeFog` (`Mutation_SeaEye`), `client/ClientSurfaceHandler` (`Env_Lava`),
  `mixin/HurtCamMixin` (`Percep_SteadyGaze`), the cache key in `client/AdaptionScreenOpener`
  (`Env_Inventory`), and `ClientChecks.has`/`level`, which is what every mixin reaches the movement
  adaptations through (`Move_*`, `Mutation_Aquatic`, `Combat_ShieldLock`, `Mine_Labor`, the fist). **A new
  client-side effect must ask `active`/`levelOrZero`, never `isAdapted`/`ADAPTED`** — the mirror is the only
  place that knows about the switch, and reading the raw set is what made the switch look broken.
  The one deliberate exception is `client/AdaptationWheelScreen`, which reads `ADAPTED`/`LEVELS` raw on purpose:
  the panel has to *display* a disabled adaptation, greyed and marked `[OFF]`.
- **The panel's domain tabs are a vertical rail**, because twelve domains plus `ALL` never fit in one row at
  any panel width. The rail is `tabX`/`tabW` wide, has its own `tabScroll` (the mouse wheel over the rail
  scrolls it, and a 1 px track is drawn when it overflows), and the list shifts right of it. The rail exists in
  both the two-column and single-column layouts; only the wheel card is dropped when the window is narrow.
  Both the tabs and the row switches are plain `Rect` records tested through the same click path, so they
  needed no widget. One trap worth keeping: a tab or row switch is **rejected when its box falls outside the
  scissor viewport**, or a half-scrolled control would be clickable where nothing is drawn.
- **Sea Eye** (`Mutation_SeaEye`, one-time SPECIAL): `Env_Liquid` + `Env_Drowning` + `Env_Lava`. It removes
  liquid fog. The rule lives once in `client/SeaEyeFog.suppresses(FogType)`; the mixins only translate the
  answer. **1.21.1 asks the camera for fog in two places** — `FogRenderer.setupColor` (colour) and
  `FogRenderer.setupFog` (distances) — so there are two `@Redirect`s on
  `Camera#getFluidInCamera()Lnet/minecraft/world/level/material/FogType;`, returning `FogType.NONE`.
  **26.3 has exactly one private `FogRenderer.getFogType(Camera)`** feeding both `setupFog` and
  `computeFogColor`, so there is a single `@Inject` at its HEAD returning `FogType.ATMOSPHERIC` (which is also
  what that method itself synthesises from `NONE`). Neither branch touches `Camera#getFluidInCamera` itself:
  `Camera.modifyFovBasedOnDeathOrFluid` and `GameRenderer.getFov` read it too, and "no fog" must not become "no
  underwater FOV narrowing". `POWDER_SNOW` is passed through — the mutation is about liquids.
  Returning the game's own "no fog" value is also the mod-compatible answer: whatever a mod did to make its
  fluid foggy, it did it by making the camera report it.
- **Flight** (`Mutation_Flight`, one-time SPECIAL): Y ≥ `flightAltitude` (310) **and** `Contact_minecraft:phantom`
  at max level **and** an adaptation to `Debuff_minecraft:levitation`. `tickFlight` sets
  `abilities.mayfly` and calls **`player.onUpdateAbilities()`** — not a hand-built
  `ClientboundPlayerAbilitiesPacket`, because that is vanilla's own choke point and survives API churn. It runs
  every tick and never touches a creative or spectator player.
  **`mayfly` is not "flight" — `mayfly` is permission to flight, and the second flag is the flight.**
  The grant used to set `mayfly = true` and `flying = false`, which reads correct in a save file and does
  nothing in the game: `mayfly` only *arms* vanilla's double-tap-to-fly, and the client then does
  `if (onGround && flying && !isAlwaysFlying) flying = false`, so a player standing anywhere never leaves the
  ground. **Both flags must be set** — that is what vanilla's creative mode does, and what IMDS's
  `WaaProcedures.godMode` does (`mayfly`, `flying`, `instabuild`, `onUpdateAbilities()`), which was the
  reference for how to turn flight on at all. The rule now lives in
  `server/FlightAbility.apply(Abilities, boolean)`, which sets both and **returns whether anything changed**,
  so `tickFlight` only sends `ClientboundPlayerAbilitiesPacket` on a real transition instead of every tick;
  the repair also covers the half-armed state (`mayfly` true, `flying` false), which is exactly what the old
  code left behind. Pinned by `FlightAbilityTests` (both flags, no packet on an unchanged state, half-armed
  state repaired) — a plain `new Abilities()` is all it needs, so none of this requires the mock player that
  Curios makes unusable in gametests.
  **Flight was unreachable for a while because equipping the wheel ERASED it, and the erasure was invisible.**
  `WheelData.loadInto` used to `clear()` every collection before copying the wheel item's `wheel_data` over
  them, so `loadFromItem` on the equip transition was a **replace, not a load**: anything living only in the
  player attachment was destroyed with no message. An adaptation granted while the wheel was off therefore
  survived right up to the equip and was then gone — so `Mutation_Flight` was granted, reported success, wiped
  on the next tick that the slot was filled, and `tickFlight` then found it unadapted **with all three of its
  preconditions wiped alongside it**, which is unrecoverable: nothing left to re-grant from. That is the shape
  to recognise — a feature that "was granted" and then does nothing. `loadInto` is now a **merge**: levels and
  kill counts take the higher value (a hand-over must not walk a concept backwards), sets union, history
  dedupes, and a running analysis is kept rather than added twice, because two tasks for one concept would
  complete the same adaptation and pay out twice. Pinned by `equippingKeepsWhatThePlayerAlreadyHad` and
  `loadingNeverLowersAConceptOrDuplicatesATask`. **`/adaptionwheel debug flight [player]` prints every gate
  `tickFlight` reads** — worn, adapted, enabled, gamemode, `mayfly`/`flying`, all three preconditions — plus
  whether the attachment and the wheel item disagree, and ends with the one line naming the blocking condition.
- **Martial Arts** (`Combat_FistWood` … `Combat_FistNetherite`, **leveled**, COMBAT domain — deliberately *not*
  under `Fist_`, which belongs to the mining tiers and is walked by index): renamed from Hard Fist without
  touching those stored keys or the `fistDamage` config section, so existing ladders survive. Trained by hits
  with a bare hand or with any item that adds no attack damage, and by kills. `server/MartialArts.java` holds the formula
  `(base + perLevel × level) × (1 + perAdaptation × adaptCount)`. Two decisions: the bonus is **added** in
  `LivingDamageEvent.Pre` (`applyFistDamage`) **before** `applyOffense`, so the per-mob offense bonus, the crit
  and the adapt-count multiplier all scale the punch instead of the punch being computed outside them — and
  with a weapon in hand the sum lands on top of the weapon, which is what was asked for. "Adds no attack
  damage" is **`FistTiers.dealsExtraAttackDamage`**, which was made `public` for this: the definition of "bare
  hand" must not exist twice.
- **Inventory adaptation** (`Env_Inventory`, one-time ENVIRONMENT): all 36 slots *and* the offhand filled starts
  the analysis (`CacheService.inventoryIsFull`); the reward is a **54-slot personal cache** of its own, opened
  with `V` (`AdaptionKeybinds.OPEN_CACHE_KEY`) through `OpenCachePayload`, which re-checks server-side.
  **Why it is a separate container and not a longer `Inventory`**: the two reference mods settle this by their
  source. `Funwayguy/InfiniteInvo`'s `BigInventoryPlayer extends InventoryPlayer` allocates
  `mainInventory = new ItemStack[invoSize + 9]` and copies only the first 36 — the four armour slots and the
  offhand live at indices ≥ 36 and get overwritten by ordinary items, and the whole thing only works by
  *replacing* `player.inventory` with the subclass. `Lothrazar/OverpoweredInventory` (a fork of it) fixed exactly
  that by **not** subclassing: the vanilla inventory is untouched and the extra slots are a separate
  player-persisted `IInventory` with its own container and GUI. Ours follows OverpoweredInventory.
  `CacheMenu` therefore holds a `SimpleContainer` view and writes it back into `PlayerAdaption.cache` on
  **every `broadcastChanges` and on `removed`**, so an open container cannot lose a stack to a crash or a
  logout. `pad()` normalises the list to exactly `SLOTS` without touching the contents (pinned by a test).
  **It is 54, not 50, and the reason is the picture**: nine columns by six rows is a full rectangle, while
  fifty slots left four empty cells in the bottom-right corner of the panel that every player reads as
  slots that failed to render. `SLOTS == COLUMNS * ROWS` is pinned by a test for that reason.

- **The cache is part of the inventory, and it follows you into every other container.** Pressing the
  inventory key while `Env_Inventory` is active opens `CacheScreen` — a full `InventoryMenu` replica
  (result, 4 craft, 4 armour, 36 + hotbar, offhand, recipe book) with the cache extension drawn under it, so
  the player sees 100 slots instead of 46. Inside a chest, a furnace or a crafting table, `CacheOverlay`
  draws the same extension under the *open* panel instead. **Real `Slot`s in those menus are not possible
  in one place** — every menu type builds its own slot list, so it would be a mixin per container — so the
  extension is client-drawn and the clicks are a payload: `CacheClickPayload(index, button, shift)` →
  `CacheService.click`, which performs pick-up/place/merge/split/swap/shift-to-inventory against
  `menu.getCarried()` and then `broadcastChanges()` (which is what syncs the carried stack; `setCarried`
  alone does not). The client mirror is `ClientCache`, refreshed by `CacheContainerSync` on
  `PlayerContainerEvent.Open` — a container opening is exactly when the overlay is about to be drawn, so
  there is no timer and no per-tick traffic. Three things make the overlay possible and each is load
  bearing: `AbstractContainerScreenAccess` reads the panel's box (and can move `topPos`); the cache goes
  **beside** the panel first and only drops below it — lifting the panel — when neither side fits, because
  moving `topPos` means fighting every screen that positions itself from it, and one of them disagreeing is
  a broken screen; `CachePanelClickMixin` makes `hasClickedOutside`
  answer false over the extension, or the first drag across it would **throw** the carried stack into the
  world; and the whole overlay is skipped in `CacheScreen`, which has real slots for the same cells.
- **The cache extension is drawn, not blitted, and that is why it exists as `client/CachePanel`.** A
  generated PNG was the first attempt and it shipped broken twice: a hand-drawn version had **four** slot
  rows inside a panel sized for six plus a stray black band, and the "fixed" generated one then rendered
  stretched because it was 176×128 while the blit assumed 256×256. Both were invisible to every check,
  because the layout constants stayed self-consistent — only the image disagreed. `CachePanel` now paints
  vanilla's own frame out of `fill()` calls (white 2px top/left bevel, `555555` right/bottom, `C6C6C6`
  body) and takes its slots from the game's own `container/slot` sprite, so the panel and the menu's real
  slots are computed from one set of constants. `drawJoined` is the variant used when it hangs under
  another panel: vanilla ends a section with a `555555` line, so a bright bevel there would read as a
  second window stacked on the first.
  Two 1.21.1 traps are worth keeping, because both render something rather than failing:
  **`GuiGraphics.blit(ResourceLocation, x, y, u, v, w, h)` normalises UVs against 256×256** regardless of
  the actual image, so any other size must use the nine-argument overload with the real texture size (a
  176-wide texture through the short overload samples 69% of its width and stretches it — six of nine
  columns, 3½ of six rows, which is exactly how it looked); and **`minecraft:container/slot` is a GUI
  sprite, not a texture path** — `blit` binds a file that does not exist and draws garbage, `blitSprite`
  is the call that finds it. `CacheLayoutTests.theSlotSpritesStayInsideTheFrame` now pins the sprite grid
  against the frame instead of reading a PNG header.
- **`CacheService.data()` returned a brand-new empty attachment on every client-side call.** It fell back
  to `new PlayerAdaption()` for anything that was not a `ServerPlayer`, so the overlay's reads were
  always empty and any write was into a list nothing persisted — one of the ways the extra inventory could
  look wiped. It reads `player.getData(AttachmentTypes.ADAPTION.get())` now, on both sides, and the
  attachment API hands out the same instance to every caller.
- **Synergies now do something that scales.** Every one of the ten already had an effect, but all of them were
  flat, and the two whose requirements are terminal (GOLIATH, ASTRAL_MINE) had nothing left to scale with.
  `SynergyEffects.refresh` now also stores a per-player `strength` per synergy: `1 + 3 × progress`, where
  `progress` is the mean completion of that synergy's own *leveled* requirements, falling back to
  `min(1, adaptCount / 60)` when it has none. Every effect multiplies by it. `Unseen` scaled by distance
  (`36 × strength`, so "mobs lose track of you" gets truer), and Goliath's "cooks what it touches" is an
  on-hit ignite that shares one `ignite()` helper with Ashwalker — `Math.max` of the two, never an overwrite.

### Two traps from this work that will bite again

- **`RecordCodecBuilder.group` accepts at most 16 components.** `PlayerAdaption` was already at 16, so
  `disabled` and `cache` went into a nested `data/Extras.java` record and the attachment gained exactly one
  component. That record is a `Codec` on 1.21.1 (`RecordCodecBuilder.create`) but on 26.3
  `PlayerAdaption` is built with `mapCodec`, whose `group()` only accepts `MapCodec` components — so `Extras`
  exposes a plain `Codec` on both branches and the attachment uses `Extras.CODEC.optionalFieldOf(...)`.
- **26.3 spells `FogType`'s "no fog" answer `ATMOSPHERIC`, 1.21.1 spells it `NONE`,** and only 1.21.1 has the
  two-call-site fog shape. Copying a mixin between the branches compiles nowhere; `SeaEyeFog` is the shared part
  and nothing else is.

### The three follow-ups: All Adaptation, the inventory files, and the punching fist

All three are on **both** branches and configured, not hard-coded.

- **The All Adaptation item granted everything except the things added most recently.** It reported
  success and left the player unadapted, which is the worst shape a bug can have: no error, no
  message, and the only evidence is noticing a concept is absent. The cause was structural rather
  than a typo — `grantAllAdaptations` carried a **hand-written copy** of the core concept list, so
  `Env_Inventory`, `Mutation_SeaEye`, `Mutation_Flight` and the five fist stages were simply not in
  it. **It now iterates `AdaptationRegistry.allDefinitions()`**, which already answers "which concepts
  exist and does this one have levels", so a concept registered anywhere is granted by construction
  and a future one needs no edit here at all. Only the two families that are minted at runtime and so
  cannot be registered — debuffs and the per-entity `Contact_`/`Offense_`/`Drop_NPC_`/`Existence_`
  keys — are still walked explicitly, over the live registries. The registry is descriptive and
  adding a definition still changes nothing about storage or sync; this just means the item reads it
  rather than duplicating it.
- **The per-mob half of that grant was dead too, and the cause was a method that looks like exactly
  the right one.** The entity pass filtered with
  `LivingEntity.class.isAssignableFrom(type.getBaseClass())`, and in 1.21.1 `EntityType#getBaseClass()`
  is `EntityTypeTest`'s default implementation that returns `Entity.class` for **every** registered
  type — vanilla and modded alike (checked in the recompiled bytecode; NeoForge's patch does not touch
  it). The predicate was therefore false for all of them, the loop granted no `Contact_`,
  `Offense_NPC_` or `Drop_NPC_` row at all, and the item looked like it only knew the ~60 registered
  concepts. `AdaptionEvents.isLivingType` answers with the spawn category instead — every category
  except `MISC` is a mob — and probes `MISC` with an actual `type.create(level)`, which is what keeps
  living `MISC` types (the armour stand, and a modded mob that picked `MISC`) working;
  `EntityType.PLAYER` is special-cased because it cannot be created. A full grant is **331** concepts
  with vanilla only (327 per-mob and registry concepts plus four boss `Existence_` ones) and grows by
  three per modded mob, so "400+" is not reachable on 1.21.1's 82 living types — 331 *is* everything
  that exists there. Nothing logged the silent version: the item reported success both times.
- **The same silence hid a second half of that bug: debuff keys had two live spellings.** The
  runtime minted `Debuff_<path>` from `ResourceLocation.getPath()`, which **drops the namespace**,
  while flight's gate and the altar named `Debuff_minecraft:levitation`. So the item granted levitation
  denial under a key nothing ever asked about — eating it did not enable flight — and both spellings
  sat in real save data. `getPath()` is wrong for a third reason: `othermod:poison` and
  `minecraft:poison` both mint `Debuff_poison`, so two mods shipping the same effect path silently
  shared one adaptation, and `ResourceLocation.tryParse` rejects a string with no colon, so the bare
  key could not resolve a display name either and fell through to a raw lowercase literal.
  **`Concepts.debuff` now normalises once** — always namespaced, resolving a bare path against the
  effect registry (`minecraft` wins a tie) — so every call site is correct by construction rather than
  by being remembered. `debuffId`/`debuff(Holder<MobEffect>)` are the runtime entry points.
  `data/LegacyConcepts` renames the old spelling on disk, and it must run on **both** load paths:
  the attachment *and* the wheel item's component, because `loadInto` merges the item's stored keys
  back in on every equip and would otherwise undo the attachment's migration on the next one. One
  rule, two call sites — `Fist_Copper` → `Fist_Iron` and the flat `Combat_FistDamage` →
  `Combat_FistWood` renames moved there too.
- **The punching fist is now a material ladder, wood → stone → iron → diamond → netherite**, eight
  levels a stage, a stage opening only when the previous one is maxed — deliberately the shape of
  `FistTiers`, because that is the shape the player already learned. `category/CombatFistTiers.java`
  is the table; `server/MartialArts.java` is the ladder. **Unlock and every level are earned the same
  way: kill a hostile mob bare-handed to death** — a KILL, last blow landed by the hand, nothing in
  it that adds attack damage (`!FistTiers.dealsExtraAttackDamage`, the same single definition of
  "bare hand" the breaking fist uses). That is the mining fist's gate applied to something no
  normal player does, and a kill rather than a hit so the ladder cannot be farmed on cows.
- **The fist's bonus sums every trained stage rather than reading the highest one, and that is not a
  style choice.** A stage's own `(base + perLevel x level)` times its material multiplier is *smaller
  at level 1 than the material below it is at max* — wooden Lv.8 is 7.0 while stone Lv.1 is 3.5 — so
  keying off the highest stage pays out **less** the moment a player advances, which is backwards for
  a reward. Summing is monotonic in both level and stage: training can never lose damage, and the
  later materials still dominate because they carry the larger multipliers. Measured with the default
  tables before writing the code, not tuned by feel.
- **`CombatFistTiers.reachTier` would have been the wrong helper here even though it looks right.** It
  answers "which stage is *unlocked*", so a maxed wooden fist reports **stone**, and stone at level 0
  pays nothing. The breaking fist wants that semantic — maxing wood *is* why you get stone speed — but
  the punching fist pays for what was trained, so `MartialArts.currentTier` is the highest stage with
  levels, and `ClientAdaption.combatFistTier()` mirrors it. Two helpers with different meanings is
  the shape to expect whenever a ladder is read both as capability and as progress.
- **Two fists, two HUD rows and two payloads.** `FistProgressPayload` feeds a row gated on and named
  after the *breaking* fist's tier, so sending the punching fist's counters through it drew the wrong
  fist's row and drew it at all for a player who never unlocked that one. `CombatFistProgressPayload`
  carries `done/total/tier`; the tier is in the packet because maxing a stage hands over to the next,
  and leaving the finished stage's numbers up would freeze the bar at its last fill. Kill progress is
  pushed **per kill**, not on the 1 Hz sync, or a kill is invisible for up to a second.
- **Config `fistDamage`** replaced `analysisSeconds` (a wall-clock timer fit for "hits or kills") with
  `firstLevelKills`, `levelCostGrowth` and two lists, `tierKillCost {1, 2, 3.5, 6, 10}` and
  `tierDamageMultiplier {1, 2, 4, 8, 16}`. **A `defineList` validator must be
  `AdaptionConfig::isDouble`, never a raw lambda** — the predicate's argument arrives as `Object`, so
  `o -> o >= 1.0` does not compile (`bad operand types for binary operator`), which is a rare case of
  the build catching a config mistake rather than hiding it.
- **`AllAdaptationTests` (9 tests)** pins all of it, because every guarantee here is silent otherwise:
  every registered concept is granted, the five that were missing are named one by one, a bare and a
  full debuff id mint the same key, the item's levitation key is the one flight asks for, the
  migration renames rather than dropping (including that the merging rules compose — copper 3 + iron 2
  must give iron 5, not iron 2), the living-type classifier is compared against actually creating
  every registered type (with the mod's own Disciple standing in for "modded" and the armour stand for
  the `MISC` probe), and a full grant must land above 300 concepts. 180 gametests pass.
- **`inventory_files/`** at the repo root holds read-only copies of the 54-slot cache's five files
  (`CacheMenu`, `CacheMenuProvider`, `CacheScreen`, `CacheService`, `OpenCachePayload`) for review.
  The live sources are the ones under `src/main/java/ru/adaptionwheel/`; these are a copy and will
  drift, so edit there.

### Flight could not be left, and the cache layout the player redrew

- **"Из режима полета нельзя выйти" — and the cause was the tick loop writing `flying = true`
  every tick.** Four vanilla sites, each individually reasonable, add up to the trap, and the fix is
  worth recording because the *obvious* reading of the code is wrong:
  - `LocalPlayer.aiStep` — double-tapping jump toggles `abilities.flying = !abilities.flying`, and
    the whole branch is guarded by `if (abilities.mayfly)`, so **permission alone is enough for the
    toggle**;
  - `LocalPlayer.aiStep` again — `if (onGround() && abilities.flying && !gameMode.isAlwaysFlying())
    abilities.flying = false;` clears it on landing;
  - `ServerGamePacketListenerImpl` — `player.getAbilities().flying = packet.isFlying() &&
    player.getAbilities().mayfly`, so the server **adopts** whichever the client sent;
  - `tickFlight` — which put it straight back on the next tick, authoritatively.
  So both ways out lasted exactly one tick. `FlightAbility.apply` now writes `flying` **once, on the
  permission transition**, and leaves it alone after — which is also why the `if (apply(...))` early
  return was so harmful: it fired *precisely* when the player had just turned flight off, and that
  is the corrective packet that put them back in the air.
  **`MultiPlayerGameMode.isAlwaysFlying()` means SPECTATOR** (`return localPlayerMode ==
  GameType.SPECTATOR`), not "the `flying` flag is set". Reading it the other way produces a confident
  and completely wrong diagnosis — that is where the earlier `flying = true` "fix" came from, and its
  javadoc asserted the false claim, which is what made the bug repeatable. **A wrong javadoc is a
  bug that reproduces itself; when a fix and its reasoning disagree, re-read the vanilla source
  rather than the comment you just wrote.**
- **The cache GUI's layout now comes from the player's own rewrite** (`inventory_files/` → live
  sources), and it fixed two real defects that nothing had caught:
  - **The offhand slot was removed, and it was never an offhand slot.**
    `new Slot(player.getInventory(), Inventory.getSelectionSize(), ...)` — `getSelectionSize()` is
    **45**, a *hotbar* slot; the offhand is `getSelectionSize() + getArmorSize()` = 49. With the new
    `playerSlotY` it also sat one row *below* the panel. Most container GUIs do not show the offhand,
    so dropping it is right rather than a regression.
  - **`moveItemStackTo`'s range is half-open `[index, end)`.** The call passed
    `slots.size() - playerBase` as `end`, so the upper bound was wrong by exactly the number of
    cache slots; it is now `slots.size()`.
  - `PANEL_HEIGHT` is **derived** (`HOTBAR_Y + SLOT + 7` = 223, was a literal 200) and
    `CacheScreen.inventoryLabelY` is `PLAYER_INV_Y - 11` instead of `imageHeight - 94`. The literal
    was correct only for the old height, so the two had to move together — which is the argument for
    deriving it.
  - **`CacheLayoutTests` (3 tests)** pins the arithmetic: every cache and player row inside the
    panel, and the hotbar separated by exactly `HOTBAR_GAP`. A slot drawn one row below the panel
    throws nothing and reports nothing, which is the whole reason the offhand slot survived; pure
    layout maths in a drawing routine is where a test earns its keep.
- **The Adaptation Temple was never broken — its template was 100% air, and nothing said so.**
  "It doesn't spawn on 1.21.1" reads like worldgen, and the placement genuinely was fine: the
  `structure_set` (`random_spread` 32/16, very dense), the biome tag, the `template_pool` and the
  `processors` reference all loaded. The temple was *placed*, 795 blocks of air wide, at the right
  place, at the right time. Two independent silent paths in `NbtUtils.readBlockState`, and each one
  returns air without a warning:
  - **The palette key is branch specific.** 1.21.1 does `tag.contains("Name", 8)`, 26.3 does
    `tag.read("id", BLOCK_NAME_CODEC)`. The template had been converted from 26.3 with the
    processor-list JSON rewritten correctly — `"block_state": {"Name": ...}` — but the **NBT
    palette kept `id`/`properties`**, so every entry missed and every block became air. A file that
    is one key away from working is also a file that loads cleanly.
  - **An id that does not exist on this branch is air too.** `minecraft:oxidized_lightning_rod` is
    not in 1.21.1 — the client jar has exactly **one** lightning rod, and the copper family around
    it arrived in a later update (26.3 has all eight plus `iron_chain`). So the rod is the one block
    whose *content* was also cross-branch, and it needed `minecraft:lightning_rod`; the
    `iron_chain` → `iron_bars` substitution the tool already made was the same fix one block earlier.
  - Its properties were already right for this branch (`type`, `shape`, `face`, `half`) —
    `BlockStateProperties.ATTACH_FACE` really is named `face` even though the constant is
    `ATTACH_FACE`. And an unknown property is a **third** silent path: `readBlockState` does
    `if (property != null)`, so a stale one is dropped rather than rejected. The template's
    `facing=up` on the rod came from 26.3, where the rod has a facing, and was being ignored.
  - **`TempleStructureTests` (2 tests)** pins it by loading the template through the server's own
    `StructureTemplateManager` and counting: no air, stone bricks present, altar present, rod
    present. Verified in both directions — with the old file restored they fail with
    *"the temple template resolved to 795 air blocks"*. 110 gametests pass. **A test that only ever
    passes proves nothing, so check that it fails on the broken input too.**
  - Rewriting NBT by hand needs a **type-preserving** reader/writer, and two bugs in a 100-line one
    were both silent: `d[name()] = payload(...)` in Python evaluates the *value* first, so the name
    and payload get swapped; and the root tag's own name (`""`, always present) is consumed on read
    and must be written back, or the whole file collapses to one byte. Prove the round trip is
    byte-identical before trusting the writer on the repo's file.
  - `StructureTemplate` **writes** `DataVersion` but never reads it, so 1.21.1's template claiming
    `5023` (a much newer Minecraft) was harmless — it is now `3955`, which is what
    `DetectedVersion` reports for this branch. Do not mistake that for the bug; the two air paths above are.
- **Unequipping the wheel did not take the effects with it, and the cause is that an attachment is
  only half of what a worn wheel grants.** `data.reset()` clears the persistence and nothing else, so
  anything the mod wrote *outside* the attachment simply stayed: **flight** is `Abilities.mayfly`, and
  `tickFlight` — the only thing that ever grants it — runs *only while the wheel is worn*, so an
  unequip left nothing able to take it away and the player kept flying, mid-air, indefinitely
  (unequipping mid-air is also the case that strands them highest, which is why that is the one that
  gets reported). **Synergy stat bonuses** are attribute modifiers: `SynergyEffects.forget` dropped
  its four bookkeeping maps but never removed the modifier, and it was called *only on logout*, so the
  bonus outlived the wheel. Both are revoked by one helper, `AdaptionEvents.revokeWearableState`,
  called from the unequip branch **and from the wheel-swap branch** — the swap is the same exposure,
  because `reset()` + `loadFromItem` hands the player a different wheel that may grant neither. It
  revokes unconditionally rather than "if the concept is still granted": right after `reset()`
  nothing is, and whatever the new wheel *does* grant is re-applied by the tick loop a tick later, so
  revoking first is correct and costs one abilities packet.
- **Wheel tiers were removed, but the wheel above the head kept growing — and the tiers were the
  problem, not the growth.** The gate was real (`startTask` refused a concept whose family was not
  yet revealed) and the thresholds were `12 / 35 / 75 / 140 / 240`, while **43 core concepts are
  available from tier 0**. So tier 1 arrived during routine early play and tier 2 with most of the
  core done — by which time the player had adapted to nothing that was actually gated. The label was
  fiction, the gate was harmless. Gone now: `WheelTier`, the `wheelTiers` config, the per-tier
  `statBonus` (which was +8% HP and +1.6 armour per tier, folded into the adapt-count bonus where it
  could not be perceived), the HUD tier readout, the tier announcement, `min_tier` on the advancement
  trigger, the five `tier_*` advancements **and the 23 advancements parented under them**, the
  shedding refusal that existed only to protect a tier, and the altar's "revealed families sort
  first". What survives is `1 + 0.55 * adaptCount / 60` on the wheel's scale, capped at 1.55, with a
  grey-to-gold tint — smooth, no thresholds, nothing to be told about, and it needs no packet because
  it is derived from `WheelData.adaptCount` off the item's own component. **Deleting the 5 tier
  advancements meant rewiring 23 others**, since a missing parent drops its whole subtree with one
  `ERROR Couldn't load advancements` line and no per-file reason; the rewire was verified to leave
  nothing parented to a deleted tier and no unresolvable parent.
- **The punching fist's HUD row is drawn only while there is something to train.** It appears once
  `combatFistTier()` has a stage and disappears when `combatFistProgressTotal` reaches 0 on the
  finished Netherite ladder; the old code kept the final row and drew a full bar under
  `100.0% MAX` with no next level to earn. The meter says **kills** rather than blocks
  (`Row.unit()`), because the breaking fist counts blocks and the punching fist counts kills and both
  used to say "blocks". The menu's Martial Arts ladder still shows the finished stages.
- **The two adaptation counters disagreed because one counted storage slots.** `PlayerAdaption.getAdaptCount()`
  summed `adapted.size()` and the number of positive `levels`, while the menu counted the union of the
  two sets. The All Adaptation item stores debuffs in both, so ~20 concepts were counted twice and the
  HUD read 503 against the menu's 483. It now counts `.distinct()` over both. Pinned by
  `AllAdaptationTests.aConceptStoredInBothSetsCountsOnce`.
- **Instabreak is a chip beside the hotbar, not an analysis row.** It used to sit under the HUD header,
  which disappeared whenever nothing was being analysed and kept an otherwise empty header alive when
  it was unlocked. It is now drawn in screen space at the hotbar's right edge (clamped on narrow
  screens), above the XP bar, and survives `showAnalysisHud=false`; the finished Martial Arts row is
  omitted instead of drawing `100.0% MAX`. The chip is hidden until `ClientAdaption.instabreakUnlocked`
  is true.
- **The fist counters reset on every rejoin, and the save was never lost — the counter was never in
  one.** "Netherite fist 20/166 blocks, log out, log back in, 0/166." `TIER_PROGRESS` (breaking) and
  `KILL_PROGRESS` (punching) were **static UUID-keyed maps**, and `forget()` clears those on logout,
  so each was correct for exactly one session and gone by the next. What made it read as *data loss*
  rather than as a resettable counter is the thing sitting next to it in the HUD: the level being
  counted toward **is** persisted, so the row showed a saved level beside an unsaved bar. A derived
  value the player can only earn by mining 166 blocks is not "derived" in the sense that justifies
  throwing it away. Both now live in `PlayerAdaption.progress`, a `Map<String,Integer>` on the
  `Extras` record — which is where it has to go, because `RecordCodecBuilder.group` caps at 16
  components and `PlayerAdaption` was already at the limit. Keyed per tier and per stage
  (`Extras.miningKey` / `punchingKey`) so the two fists cannot overwrite each other, and cleared by
  `reset()` so a wiped wheel is not one block from a level again. **Runtime-only stance (instabreak)
  and the UUID caches stay static** — those are genuinely derived and cheap to recompute; a counter
  is not.
- **`ProgressPersistenceTests` (4 tests)** covers the round trip, that the two fists use different
  keys, that `Extras` written before the field existed still parses **and comes back empty** (a
  default would silently award a level nobody mined for), and that `reset()` clears it. The
  round-trip test was **checked in both directions** — with the codec getter broken it fails — since
  a persistence test that passes either way is the one bug class that is invisible by construction.
  Written against `Extras.CODEC` rather than a hand-written literal for the whole record: the first
  attempt reported `No key adapted` for an unrelated missing field, which says nothing about the
  field under test.
- **Running analyses do NOT have this bug.** Tasks are in the persisted codec on **both** the
  attachment and the wheel item, and `onPlayerLogin` touches none of them, so a half-finished
  analysis resumes where it left off. Worth stating because "progress resets" invites the assumption
  that everything does.
- **The adaptation voice lagged the adaptation by ~200 ms because the recording opens with 330 ms of
  silence.** The older file had 24 ms. The sound was playing on time and starting late, so no amount
  of looking at the sound-playing call would have found it. Trimmed to 2.015 s at `-45dB`, peak
  unchanged, **no speech cut** — a threshold low enough to reach the quietest syllables would take
  them too. Measured with `silencedetect` on a decoded WAV rather than by ear, and the same trim is
  applied to both branches because the file is shared.
- **The off switch was a no-op for eight adaptations, and the cause is that `isAdapted` and `active`
  are a line apart and both return `boolean`.** `isAdapted` answers "do you HAVE this"; `active`
  answers "does it currently apply". An effect site that asks the first one keeps granting the
  effect while the panel shows the switch off. All eight were one-token mistakes: `FistMastery`
  (disabling `Mutation_Fist` left the breaking fist working), `SkillIssueHandler` (homing arrows),
  `SwordOfExterminationHandler` (rifts kept firing), the impact stomp, thermal regen, aquatic stats,
  lava swim, knockback immunity — plus **six grant sites** where a disabled mutation was granted
  again the moment its requirements were met, flight included (`tickFlight` re-granted itself and
  then read the grant as satisfied). Every one compiles, passes every existing test, and produces a
  switch that does nothing. `isAdapted` is still correct in ~9 places and the distinction is load
  bearing: the altar, shedding and the panel all read it, so it must keep answering "have it" —
  which is why a switch must not erase the adaptation. **`DisableTests` (4 tests)** pins the two
  accessors disagreeing, that a level survives being switched off (re-enabling must not drop the
  player back to 0), and that the disabled set round trips a save — its first version asserted a
  codec was non-null, which passes even if the set were dropped from the record, so it was rewritten
  as a real round trip. 109 gametests.
- **The punching fist's HUD row appears once training starts and disappears when the ladder is
  finished.** The gate is `ClientAdaption.combatFistTier()`, derived from the synced `LEVELS` map —
  **not** from `combatFistProgressTier`, which arrives on `CombatFistProgressPayload` and is cleared on
  logout, so gating on it would make the row vanish again on every relog. Deriving it from levels also
  makes "unlocked" the same condition the server used instead of a second one that can disagree. That
  exposed a gap: the punching fist's counters were **never in the 1 Hz sync at all** (the breaking
  fist's were), so after a relog the row came back with an empty bar until the player killed
  something. `AdaptionSyncPayload` now carries `combatFistDone`/`combatFistTotal` as the recovery
  path; the per-kill payload stays because that is what makes a kill show up immediately. A finished
  ladder has total 0 and no row; the permanent Instabreak chip near the hotbar carries that endgame
  state.
- **Two panel rows were both labelled "Starvation", "Drowning", "Suffocation" and "The Void" — one
  immunity and one resistance — and only the immunity one is gated.** `Env_Starve` cancels starve
  damage and refills the hunger bar; `Type_Starve` is a *damage reduction* in the generic loop.
  Turning off "Starvation" did nothing because the player turned off the wrong row, or because the
  reduction kept applying. All four pairs are now **"X immunity" / "X resistance"** in both
  languages, and an audit over every registered concept confirms **no duplicate display names
  remain**. Worth knowing that the check is cheap and mechanical: resolve every key the panel can
  list through `Concepts.displayName` and look for collisions — a mod with two mechanisms for one
  hazard will otherwise ship two identical labels.
- **Eight more effect sites read `data.level(...)` where they needed `levelOrZero`**, on top of the
  `isAdapted` sites already fixed: contact immunity, explosion resistance, the Chaos Guardian
  resistance, injury regen, reflection strength, and the block/kill counters for both fists. The
  counters mattered most — the bar filled **invisibly** while the adaptation was off and the level
  landed the moment it was switched back on.
- **`currentTier` had to be split, and it is the one place the two accessors genuinely disagree.**
  It answers "which stage did the player ever reach", which is permanent, so it stays on the raw
  level — otherwise switching off `Fist_Wood` makes the row vanish, which is exactly the bug already
  fixed for the punching fist. The two *effects* that consume it (`FistLuck`'s drop luck and
  `SurfaceAdaptations`' break speed) now apply the switch themselves. **A helper that answers
  "have I unlocked this" and a helper that answers "does it apply" cannot both be one method** when
  the row and the effect need different answers.
- **The punching fist was a five-stage ladder that read as one flat grind, for three separate
  reasons.** The ladder was always there (Wood > Stone > Iron > Diamond > Netherite, eight levels
  each), but (1) the tag rendered `Lv.8 > 9` -- a level the game cannot reach, because maxing a stage
  hands over to the next material at **level 1**; (2) the bar never showed that handover, so a new
  material looked identical to more of the same; and (3) **`damagePerAdaptation` was `0.04`, so the
  adapt count was decorative** -- 150 adaptations gave x7 while the *Diamond stage multiplier alone*
  is x8, and Netherite is x16. The thing that scales with how much you have adapted was weaker than
  one material tier, which is backwards. Now `0.15`: x10 at 60 adaptations, x16 at 100, so a
  well-developed wheel reaches Netherite by **breadth** rather than by forty bare-handed kills.
- **The bar goes two-tone only on the level where a stage actually hands over.** Half in the stage
  you just finished, half in the one you are training, gated on `level == 1` **and** the previous
  stage being maxed -- so it is a marker for crossing a material boundary and nothing else. Making it
  permanent would just have been a second colour scheme. Same rule on both fists, since they share
  the stage count (pinned by a test, because "stage N" meaning two different materials depending on
  which row you read is its own bug).
- **The bare-handed gate was reading the wrong thing entirely.** `MartialArts.trains` asked what was in
  the **hand at the moment of death**, not what dealt the damage -- so a bow, which carries no
  `ATTACK_DAMAGE` modifier, counted as bare-handed, and the item in hand at death is not necessarily
  the item that swung. It now takes the **`DamageSource`**: anything with a projectile as its direct
  entity is rejected (bow, crossbow, the sword's cursed slash, the Dimension Destroy rifts), a hand
  or a fish counts, and the Extermination Sword counts **only in positive-energy mode**. That sword
  is named explicitly because it is literally a piece of Mahoraga and is the one exception; its
  cursed mode is excluded twice over, since that damage arrives as the projectile the melee check
  has already rejected. The gate lives in `onFistKill` and nowhere else, so there is one place that
  decides whether a kill counts.
- **`CombatFistTests` (3 tests)** pins the five stages of eight, that adjacent stages have different
  colours, that maxing wood and having stone at 1 reports Stone while wood still reads as maxed, and
  that 100 adaptations reach the Netherite multiplier -- the last one is a guard on the config
  default, which is the part most likely to be quietly reverted.
- **Do not "fix" a mod shader's path from the vanilla decompile — NeoForge patches
  `ShaderInstance`, and it prepends `shaders/core/` itself.** `SHADER` is `adaptionwheel:slash` for a
  file at `assets/adaptionwheel/shaders/core/slash.json`, and the JSON's `"vertex": "adaptionwheel:slash"`
  is what resolves to the `.vsh`. The patch reads
  `ResourceLocation.fromNamespaceAndPath(ns, "shaders/core/" + path + ".json")` and applies the same
  shape to `getOrCreate`, which is why a namespaced value inside the JSON is legal even though
  vanilla's `isValidPath` allows only `[a-z0-9/._-]` and would reject the colon. Writing
  `adaptionwheel:shaders/core/slash` instead yields `shaders/core/shaders/core/slash.json` and a
  silently blank effect — no exception, no log line. **The vanilla decompile is not the runtime
  source**: `build/neoForm/.../decompile/output.jar` says the JSON is read verbatim and that the
  namespaced JSON values would throw, and both statements are wrong here. Check
  `patches/net/minecraft/client/renderer/ShaderInstance.java.patch` in the userdev jar before
  concluding anything about this class; it has now produced two confident, opposite, wrong readings.
  Worth knowing that `glslangValidator` wants `.vert`/`.frag` extensions, so copy the `.vsh`/`.fsh`
  aside before validating — Minecraft's GLSL is `#version 150` and all four stages here compile clean.
- **`inventory_files/` is now a mirror, not a source.** It was how the player handed over a rewrite;
  it is committed and kept identical to the live sources, but the live ones are authoritative and
  will move on.

---
