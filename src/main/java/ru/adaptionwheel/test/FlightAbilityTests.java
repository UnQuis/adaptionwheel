package ru.adaptionwheel.test;

import ru.adaptionwheel.test.compat.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Abilities;
import ru.adaptionwheel.test.compat.GameTestHolder;
import ru.adaptionwheel.test.compat.PrefixGameTestTemplate;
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
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !abilities.mayfly && !abilities.flying, "vanilla starts with neither");

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, FlightAbility.apply(abilities, true), "the first grant changes something");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, abilities.mayfly, "permission is granted");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !abilities.flying,
                "the grant must not lift off: it is replayed on every login, and that is what made "
                        + "a player who logged out on the ground resume hovering");

        Abilities stale = grounded();
        stale.flying = true;
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, FlightAbility.apply(stale, true), "a stale saved flag is a change too");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, stale.mayfly && !stale.flying,
                "a saved `flying` from the previous session is cleared on the permission transition");

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, FlightAbility.apply(abilities, false), "revoking from that state is a change");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !abilities.mayfly, "permission is taken back");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !abilities.flying, "and flight with it, or a revoked mutation would keep you aloft");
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
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !FlightAbility.apply(abilities, true),
                "a player who has toggled flight off must not have it forced back on: the return value "
                        + "is what decides whether the caller re-sends ClientboundPlayerAbilitiesPacket, "
                        + "so reporting a change here is exactly what makes flight inescapable");

        abilities.flying = true;
        FlightAbility.apply(abilities, true);
        abilities.flying = false;
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !FlightAbility.apply(abilities, true),
                "and the same after a landing: vanilla cleared the flag, the server adopted it, and the "
                        + "wearer tick must leave it alone instead of putting it straight back");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void anUnchangedStateDoesNotAskForAnotherPacket(GameTestHelper helper) {
        Abilities abilities = grounded();
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, FlightAbility.apply(abilities, true), "the first call changes the abilities");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !FlightAbility.apply(abilities, true),
                "a second call in the same state must report no change, because the caller only sends "
                        + "ClientboundPlayerAbilitiesPacket when this returns true");

        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, FlightAbility.apply(abilities, false),
                "revoking from an enabled state IS a change, so it does ask for a packet");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !FlightAbility.apply(abilities, false),
                "and revoking again reports none");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !abilities.mayfly && !abilities.flying, "ending where it began");
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void aHalfArmedStateIsRepaired(GameTestHelper helper) {
        // Landing leaves `mayfly` set and `flying` clear, which is a perfectly good state, so it is
        // not "repaired" — that is the player choosing to be on the ground. Only the opposite, which
        // vanilla never produces, is a stuck state worth fixing.
        Abilities abilities = grounded();
        abilities.mayfly = true;
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !abilities.flying, "landed, not broken");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !FlightAbility.apply(abilities, true), "and deliberately left alone");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, abilities.mayfly, "permission stays granted while landed");

        abilities.mayfly = false;
        abilities.flying = true;
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, FlightAbility.apply(abilities, false),
                "flying with no permission is a stuck state and is cleared");
        ru.adaptionwheel.test.compat.TestCompat.assertTrue(helper, !abilities.flying, "so a revoked or half-armed player is not left aloft");
        helper.succeed();
    }
}
