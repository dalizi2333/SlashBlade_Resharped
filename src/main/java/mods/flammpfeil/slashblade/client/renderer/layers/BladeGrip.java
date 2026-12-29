package mods.flammpfeil.slashblade.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Reconcile separate, authored player and blade VMD tracks for held strikes only. */
final class BladeGrip {
    private static final float SHEATH_GRIP_X = -56; // in OBJ units, just below the guard
    private final Vector3f right = new Vector3f();
    private final Vector3f left = new Vector3f();
    private final Vector3f delta = new Vector3f();
    private final Vector3f point = new Vector3f();

    void capture(PlayerModel model, AvatarRenderState state, PoseStack pose) {
        // Same grip as ItemInHandLayer, expressed before its two item rotations.
        palm(model, state, pose, HumanoidArm.LEFT, left);
        palm(model, state, pose, HumanoidArm.RIGHT, right);
    }

    private static void palm(PlayerModel model, AvatarRenderState state, PoseStack pose,
                             HumanoidArm hand, Vector3f out) {
        pose.pushPose();
        model.translateToHand(state, hand, pose);
        pose.last().pose().transformPosition(hand == HumanoidArm.LEFT ? 1 / 16F : -1 / 16F,
                10 / 16F, -2 / 16F, out);
        pose.popPose();
    }

    void correct(Matrix4f blade, Matrix4f sheath) {
        // Preserve both rotations and the whole relative matrix while sheathed. As the blade
        // clears the guard, move the grip to the right palm without rotating the strike.
        sheath.transformPosition(SHEATH_GRIP_X, 0, 0, point);
        left.sub(point, delta);
        float travel = blade.getTranslation(point).distance(sheath.m30(), sheath.m31(), sheath.m32());
        float amount = Math.min(1, travel / .40F);
        float weight = amount * amount * (3 - 2 * amount);
        sheath.setTranslation(sheath.m30() + delta.x, sheath.m31() + delta.y, sheath.m32() + delta.z);
        right.sub(point, point);
        delta.lerp(point, weight);
        blade.setTranslation(blade.m30() + delta.x, blade.m31() + delta.y, blade.m32() + delta.z);
    }
}
