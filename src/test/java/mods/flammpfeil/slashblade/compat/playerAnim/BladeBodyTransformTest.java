package mods.flammpfeil.slashblade.compat.playerAnim;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertTrue;

final class BladeBodyTransformTest {
    @Test
    void holderCancelsOnlyPalAndBodyUsesPmdBindPoint() {
        Random random = new Random(8014);
        for (int i = 0; i < 128; i++) {
            var angles = new Vector3f(random.nextFloat(), random.nextFloat() - .5F, -random.nextFloat());
            var rotation = new Quaternionf().rotationZYX(angles.z, angles.y, angles.x);
            var input = new Vector3f(random.nextFloat(), random.nextFloat(), random.nextFloat());
            var pixels = new Vector3f();
            BladeBodyTransform.toBodyPixels(pixels, angles, new Quaternionf(), input.x, input.y, input.z,
                    .02, 11.89, -.03);
            var pose = new PoseStack();
            pose.translate(3, 1, 10);
            pose.mulPose(new Quaternionf().rotationY(1.275F));
            pose.scale(-.9375F, -.9375F, .9375F);
            Matrix4f model = new Matrix4f(pose.last().pose()).translate(0, -1.501F, 0);
            // PAL's two handedness changes around the body transform in LivingEntityRenderer.
            pose.scale(-1, -1, 1);
            pose.translate(-pixels.x / 16, pixels.y / 16 + .75F, pixels.z / 16);
            pose.mulPose(new Quaternionf().rotationZYX(angles.z, -angles.y, -angles.x));
            pose.translate(0, -.75F, 0);
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.501F, 0);

            var expected = new Matrix4f(model)
                    .translate(input.x / 8, -input.y / 8, input.z / 8)
                    .rotateAround(rotation, .02F / 8, 1.501F - 11.89F / 8, -.03F / 8);
            assertTrue(pose.last().pose().equals(expected, 0.00001F));
            var first = new BladeBodyTransform();
            first.capture(pixels, angles);
            var second = new BladeBodyTransform();
            second.capture(pixels.zero(), angles.zero());
            first.undo(pose);
            assertTrue(pose.last().pose().equals(model, 0.00001F));
        }
    }
}
