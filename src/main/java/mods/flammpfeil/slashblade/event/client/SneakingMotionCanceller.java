package mods.flammpfeil.slashblade.event.client;

import net.minecraft.world.entity.LivingEntity;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;


public final class SneakingMotionCanceller {
    private SneakingMotionCanceller() {}

    public static void extract(LivingEntity entity, LivingEntityRenderState state) {
        if (!(state instanceof AvatarRenderState player) || !player.isCrouching) return;
        var mc = Minecraft.getInstance();
        if (mc.player == entity && mc.options.getCameraType() == CameraType.FIRST_PERSON) return;
        // AvatarRenderer.getRenderOffset reads this flag too. Clear it before offset extraction.
        if (BladeStateAccess.of(entity.getMainHandItem()).isPresent()) player.isCrouching = false;
    }
}
