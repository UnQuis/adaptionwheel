package ru.adaptionwheel.test;
import net.minecraft.network.chat.Component;

import ru.adaptionwheel.compat.gametest.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Abilities;
import ru.adaptionwheel.compat.gametest.GameTestHolder;
import ru.adaptionwheel.compat.gametest.PrefixGameTestTemplate;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.server.FlightAbility;

@GameTestHolder(AdaptionWheel.MODID)
@PrefixGameTestTemplate(false)
public class FlightAbilityTests {

    private static Abilities grounded() {
        return new Abilities();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void grantingOnlyGrantsPermission(GameTestHelper helper) {
        Abilities abilities = grounded();
        helper.assertTrue(!abilities.mayfly && !abilities.flying, Component.literal("vanilla starts with neither"));

        helper.assertTrue(FlightAbility.apply(abilities, true), Component.literal("the first grant changes something"));
        helper.assertTrue(abilities.mayfly, Component.literal("permission is granted"));
        helper.assertTrue(!abilities.flying, Component.literal("the grant must not lift off: it is replayed on every login, and that is what made "
                        + "a player who logged out on the ground resume hovering"));

        Abilities stale = grounded();
        stale.flying = true;
        helper.assertTrue(FlightAbility.apply(stale, true), Component.literal("a stale saved flag is a change too"));
        helper.assertTrue(stale.mayfly && !stale.flying, Component.literal("a saved `flying` from the previous session is cleared on the permission transition"));

        helper.assertTrue(FlightAbility.apply(abilities, false), Component.literal("revoking from that state is a change"));
        helper.assertTrue(!abilities.mayfly, Component.literal("permission is taken back"));
        helper.assertTrue(!abilities.flying, Component.literal("and flight with it, or a revoked mutation would keep you aloft"));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void onceGrantedThePlayerOwnsTheFlyingFlag(GameTestHelper helper) {
        // The reported bug, verbatim: "you cannot get out of flight mode".
        //
        // The player's own two ways out both write `flying = false` — double-tapping jump to toggle
        // off, and simply landing, which vanilla clears on ground contact. The server adopts either
        // one, and the tick loop used to overwrite it on the very next tick.
        Abilities abilities = grounded();
        FlightAbility.apply(abilities, true);

        abilities.flying = false;
        helper.assertTrue(!FlightAbility.apply(abilities, true), Component.literal("a player who has toggled flight off must not have it forced back on: the return value "
                        + "is what decides whether the caller re-sends ClientboundPlayerAbilitiesPacket, "
                        + "so reporting a change here is exactly what makes flight inescapable"));

        abilities.flying = true;
        FlightAbility.apply(abilities, true);
        abilities.flying = false;
        helper.assertTrue(!FlightAbility.apply(abilities, true), Component.literal("and the same after a landing: vanilla cleared the flag, the server adopted it, and the "
                        + "wearer tick must leave it alone instead of putting it straight back"));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void anUnchangedStateDoesNotAskForAnotherPacket(GameTestHelper helper) {
        Abilities abilities = grounded();
        helper.assertTrue(FlightAbility.apply(abilities, true), Component.literal("the first call changes the abilities"));
        helper.assertTrue(!FlightAbility.apply(abilities, true), Component.literal("a second call in the same state must report no change, because the caller only sends "
                        + "ClientboundPlayerAbilitiesPacket when this returns true"));

        helper.assertTrue(FlightAbility.apply(abilities, false), Component.literal("revoking from an enabled state IS a change, so it does ask for a packet"));
        helper.assertTrue(!FlightAbility.apply(abilities, false), Component.literal("and revoking again reports none"));
        helper.assertTrue(!abilities.mayfly && !abilities.flying, Component.literal("ending where it began"));
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aHalfArmedStateIsRepaired(GameTestHelper helper) {
        // Landing leaves `mayfly` set and `flying` clear, which is a perfectly good state, so it is
        // not "repaired" — that is the player choosing to be on the ground. Only the opposite, which
        // vanilla never produces, is a stuck state worth fixing.
        Abilities abilities = grounded();
        abilities.mayfly = true;
        helper.assertTrue(!abilities.flying, Component.literal("landed, not broken"));
        helper.assertTrue(!FlightAbility.apply(abilities, true), Component.literal("and deliberately left alone"));
        helper.assertTrue(abilities.mayfly, Component.literal("permission stays granted while landed"));

        abilities.mayfly = false;
        abilities.flying = true;
        helper.assertTrue(FlightAbility.apply(abilities, false), Component.literal("flying with no permission is a stuck state and is cleared"));
        helper.assertTrue(!abilities.flying, Component.literal("so a revoked or half-armed player is not left aloft"));
        helper.succeed();
    }
}
