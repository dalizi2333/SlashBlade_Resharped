package dev.engine_room.flywheel.actorcheck;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.client.renderer.layers.BladeLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Vector3f;

@EventBusSubscriber(modid = "aic_actor_check", value = Dist.CLIENT)
public final class PalmLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    static final Vector3f right = new Vector3f();
    static final Vector3f left = new Vector3f();
    static float elapsed;
    static String combo;
    static boolean seen;

    private PalmLayer(AvatarRenderer<?> renderer) {
        super(renderer);
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new PalmLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, AvatarRenderState state, float yaw, float pitch) {
        var player = Minecraft.getInstance().player;
        if (player == null || BladeLayer.owner(state) != player) return;
        var weapon = BladeStateAccess.of(player.getMainHandItem()).orElse(null);
        if (weapon == null) return;
        var action = weapon.peekCurrentComboStateTicks(player);
        elapsed = Math.max(0, action.getKey() - 1 + state.partialTick);
        combo = action.getValue().getPath();
        palm(pose, state, HumanoidArm.LEFT, left);
        palm(pose, state, HumanoidArm.RIGHT, right);
        seen = true;
    }

    private void palm(PoseStack pose, AvatarRenderState state, HumanoidArm arm, Vector3f point) {
        pose.pushPose();
        getParentModel().translateToHand(state, arm, pose);
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.translate((arm == HumanoidArm.LEFT ? -1 : 1) / 16F, 2 / 16F, -10 / 16F);
        pose.last().pose().getTranslation(point);
        pose.popPose();
    }
}
