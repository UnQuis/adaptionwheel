package ru.adaptionwheel.test;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Vector3f;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.SwordFit;

/** Pins the arm mapping that makes the three sword meshes land on Steve's forearm. */
@GameTestHolder(AdaptionWheel.MODID)
@PrefixGameTestTemplate(false)
public class SwordFitTests {

    private static final Vector3f BLADE_BASE = new Vector3f(-0.93128F, 0.02886F, 4.14712F);
    private static final Vector3f BLADE_TIP = new Vector3f(-0.93952F, -0.01076F, -4.90874F);

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void scaleFitsTheArmCube(GameTestHelper helper) {
        float expected = 0.75F / (5.73096F - 0.65890F);
        helper.assertTrue(Math.abs(SwordFit.SCALE - expected) < 1.0e-5F,
                "Cube.003 is a 0.75-block arm made 5.072 source units long; scale was "
                        + SwordFit.SCALE + " instead of " + expected);
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void bladeLandsOnTheRightArm(GameTestHelper helper) {
        Vector3f base = SwordFit.apply(SwordFit.sourceTranslation(false), SwordFit.scale(false), BLADE_BASE);
        Vector3f tip = SwordFit.apply(SwordFit.sourceTranslation(false), SwordFit.scale(false), BLADE_TIP);
        helper.assertTrue(near(base.x(), 0.08943F) && near(base.y(), -0.11761F) && near(base.z(), 0.39078F),
                "the blade base must sit on the outer side of the right forearm, got " + base);
        helper.assertTrue(near(tip.z(), -0.94829F),
                "the blade tip must reach below the hand, got z=" + tip.z());
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void leftHandMirrorsX(GameTestHelper helper) {
        Vector3f base = SwordFit.apply(SwordFit.sourceTranslation(true), SwordFit.scale(true), BLADE_BASE);
        helper.assertTrue(near(base.x(), -0.08943F),
                "the left hand must mirror the author's -X placement, got x=" + base.x());
        helper.succeed();
    }

    @GameTest(template = "aw_empty5x5x5", templateNamespace = "adaptionwheel")
    public static void centreAdjustmentConsumesTheBinaryOffset(GameTestHelper helper) {
        Vector3f centre = new Vector3f(0.1666F, 0.03365F, -0.0486F);
        Vector3f binaryPosition = new Vector3f(
                BLADE_BASE.x() - centre.x(), BLADE_BASE.y() - centre.y(), BLADE_BASE.z() - centre.z());
        Vector3f direct = SwordFit.apply(SwordFit.sourceTranslation(false), SwordFit.scale(false), BLADE_BASE);
        Vector3f viaBinary = SwordFit.apply(
                SwordFit.thirdPersonTranslation(false, centre), SwordFit.scale(false), binaryPosition);
        helper.assertTrue(near(direct.x(), viaBinary.x()) && near(direct.y(), viaBinary.y())
                        && near(direct.z(), viaBinary.z()),
                "folding the FRRB centre into the translation must reproduce a source-space fit: "
                        + direct + " vs " + viaBinary);
        helper.succeed();
    }

    private static boolean near(float a, float b) {
        return Math.abs(a - b) < 0.002F;
    }
}
