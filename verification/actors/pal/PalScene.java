package dev.engine_room.flywheel.actorcheck;

import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.compat.playerAnim.VmdAnimation;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.joml.Vector3f;

import static dev.engine_room.flywheel.actorcheck.Control.*;

/** Compiled only for PAL clients. Use different VMD ranges on the same shared scratch rig. */
@EventBusSubscriber(modid = "aic_actor_check", value = Dist.CLIENT)
public final class PalScene {
    private static final String[] PARTS = {"body", "torso", "head", "left_arm", "right_arm", "left_leg", "right_leg"};
    private static boolean started;

    private static final class Sample extends VmdAnimation {
        Sample(int start) {
            super(SlashBlade.prefix("model/pa/player_motion.vmd"), start, start + 50, false);
        }

        Vector3f[] sample(double ticks) {
            play(ticks);
            updateAnimation(.375F);
            return capture();
        }

        Vector3f[] capture() {
            var result = new Vector3f[PARTS.length * 2];
            int index = 0;
            for (String name : PARTS) {
                var bone = new PlayerAnimBone(name);
                get3DTransform(bone);
                result[index++] = bone.position;
                result[index++] = bone.rotation;
                check(bone.position.isFinite() && bone.rotation.isFinite(), "Non-finite PAL output");
            }
            return result;
        }
    }

    @SubscribeEvent
    public static void sample(RenderFrameEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (started || mc.player == null || mc.getOverlay() != null || !has("blade.ready")) return;
        started = true;
        Sample a = new Sample(1);
        Sample b = new Sample(200);
        float difference = 0;
        for (int i = 0; i < 12; i++) {
            var before = a.sample(i);
            var other = b.sample(12 - i);
            var after = a.capture();
            check(java.util.Arrays.equals(before, after), "PAL clips alias each other");
            check(java.util.Arrays.equals(other, b.capture()), "PAL repeat changed the pose");
            for (int j = 0; j < before.length; j++) {
                difference = Math.max(difference, before[j].distance(other[j]));
            }
        }
        check(difference > .1F, "Degenerate pose comparison");
        LOG.info("BLADE_PAL_ISOLATION pairs=12 parts={} maxDistance={} changed=0", PARTS.length, difference);
    }
}
