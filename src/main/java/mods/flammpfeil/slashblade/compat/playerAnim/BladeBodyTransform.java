package mods.flammpfeil.slashblade.compat.playerAnim;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** PAL 1.3 applies body after AvatarRenderer.scale and before the model's -1.501 Y offset. */
final class BladeBodyTransform {
    private static final float PAL_PIVOT = 0.75F;
    private static final float MODEL_PIVOT = 1.501F - PAL_PIVOT;
    private final Quaternionf inverse = new Quaternionf();
    private final Vector3f offset = new Vector3f();

    void capture(Vector3fc pixels, Vector3fc angles) {
        offset.set(pixels).mul(1 / 16F, -1 / 16F, 1 / 16F);
        inverse.rotationZYX(angles.z(), angles.y(), angles.x()).conjugate();
    }

    // Blade holder hardpoints already contain the motion. Undo only the PAL body transform.
    void undo(PoseStack pose) {
        pose.translate(0, MODEL_PIVOT, 0);
        pose.mulPose(inverse);
        pose.translate(-offset.x, -MODEL_PIVOT - offset.y, -offset.z);
    }

    // Re-express a rotation around the PMD bind point as a rotation around PAL's pivot.
    // MMD units are 2 player-model pixels. PAL flips Y when applying its position.
    static void toBodyPixels(Vector3f target, Vector3fc angles, Quaternionf scratch,
                             double x, double y, double z, double bindX, double bindY, double bindZ) {
        float dx = (float) bindX * 2;
        float dy = PAL_PIVOT * 16 - (float) bindY * 2;
        float dz = (float) bindZ * 2;
        scratch.rotationZYX(angles.z(), angles.y(), angles.x()).transform(target.set(dx, dy, dz));
        target.set((float) x * 2 + dx - target.x, (float) y * 2 - dy + target.y,
                (float) z * 2 + dz - target.z);
    }
}
