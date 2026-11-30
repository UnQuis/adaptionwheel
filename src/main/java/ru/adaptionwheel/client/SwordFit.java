package ru.adaptionwheel.client;

import org.joml.Vector3f;

/**
 * Places the combined sword assembly against the arm, using the author's measurement cube.
 *
 * <p>Cube.003 in SOE.blend is a vanilla arm box scaled up: its bounds are 1.688 x 1.691 x 5.072,
 * i.e. 0.25 x 0.25 x 0.75 blocks. The three sword meshes are authored in the same world space, so
 * one affine map puts the blade, the bandage and the guard on the arm together. Positions in the
 * shipped FRRB binary have the assembly's bbox centre subtracted; that centre is handed in by the
 * caller and folded into the translation.
 */
public final class SwordFit {

    /** Cube.003 world bounds, in source units. */
    public static final float CUBE_MIN_X = -0.74785F;
    public static final float CUBE_MAX_X = 0.94016F;
    public static final float CUBE_MIN_Y = -0.86646F;
    public static final float CUBE_MAX_Y = 0.82423F;
    public static final float CUBE_MIN_Z = 0.65890F;
    public static final float CUBE_MAX_Z = 5.73096F;

    /** 0.75 blocks of arm over the measured cube length. */
    public static final float SCALE = 0.75F / (CUBE_MAX_Z - CUBE_MIN_Z);

    /** Half the arm's width and depth, in blocks. */
    private static final float ARM_RADIUS = 0.125F;

    /** The layer puts the item origin 1/16 out and 0.125 above the hand. */
    private static final float LAYER_OFFSET = 0.0625F;
    private static final float LAYER_ABOVE_HAND = 0.125F;

    private SwordFit() {
    }

    /** Mapping a source vertex into the layer frame: X is mirrored for the right hand. */
    public static Vector3f scale(boolean left) {
        float x = left ? SCALE : -SCALE;
        return new Vector3f(x, SCALE, SCALE);
    }

    /** Translation for vertices still in source coordinates (before the binary's centring). */
    public static Vector3f sourceTranslation(boolean left) {
        float centreX = (CUBE_MIN_X + CUBE_MAX_X) * 0.5F;
        float centreY = (CUBE_MIN_Y + CUBE_MAX_Y) * 0.5F;
        float originX = left ? LAYER_OFFSET : -LAYER_OFFSET;
        float mirror = left ? 1.0F : -1.0F;
        return new Vector3f(
                originX - mirror * SCALE * centreX,
                -ARM_RADIUS - SCALE * centreY,
                -LAYER_ABOVE_HAND - SCALE * CUBE_MIN_Z);
    }

    /**
     * Translation for the positions actually stored in the FRRB binary, which are source-minus-centre.
     * The returned vector already absorbs the assembly centre, so the renderer adds nothing else.
     */
    public static Vector3f thirdPersonTranslation(boolean left, Vector3f centre) {
        Vector3f s = scale(left);
        return sourceTranslation(left).add(s.x() * centre.x(), s.y() * centre.y(), s.z() * centre.z());
    }

    /** Apply a fit transform to one position. Used by the renderer's tests to pin the arm placement. */
    public static Vector3f apply(Vector3f translation, Vector3f scale, Vector3f source) {
        return new Vector3f(
                translation.x() + scale.x() * source.x(),
                translation.y() + scale.y() * source.y(),
                translation.z() + scale.z() * source.z());
    }
}
