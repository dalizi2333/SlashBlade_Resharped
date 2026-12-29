package mods.flammpfeil.slashblade.client.renderer.model;

import dev.engine_room.flywheel.lib.util.ShadersModHelper;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.client.renderer.layers.LayerMainBlade;
import mods.flammpfeil.slashblade.client.renderer.layers.LayerSlashBlade;
import mods.flammpfeil.slashblade.client.renderer.util.MSAutoCloser;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BladeFirstPersonRender {
    private final LayerSlashBlade<LocalPlayer> layer = new LayerMainBlade<LocalPlayer>().initAsMainLayer().firstPerson();

    private static final class SingletonHolder {
        private static final BladeFirstPersonRender instance = new BladeFirstPersonRender();
    }
    
    public static BladeFirstPersonRender getInstance() {
        return SingletonHolder.instance;
    }
    
    public void render(PoseStack matrixStack, SubmitNodeCollector bufferIn, int combinedLightIn) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        
        boolean flag = mc.getCameraEntity() instanceof LivingEntity
            && ((LivingEntity) mc.getCameraEntity()).isSleeping();
        if (mc.gameMode == null || !(mc.options.getCameraType() == CameraType.FIRST_PERSON && !flag && !mc.options.hideGui
            && !player.isSpectator())) {
            return;
        }
        
        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (stack.isEmpty()) {
            return;
        }
        ISlashBladeState state = BladeStateAccess.of(stack).orElse(null);
        if (state == null) {
            return;
        }
        
        Vec3 firstPersonOffset = resolveFirstPersonOffset(state);
        
        try (MSAutoCloser ignored = MSAutoCloser.pushMatrix(matrixStack)) {
            PoseStack.Pose me = matrixStack.last();
            me.pose().identity();
            me.normal().identity();
            
            float partialTicks = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            float yaw = Mth.lerp(partialTicks, player.yRotO, player.getYRot());
            
            // 这里顺序不要乱动，Java的“短路与”检测机制在不加载iris时isIrisLoaded为false，后续的Iris.isPackInUseQuick()直接不会被调用，从而避免了NoClassDefFoundError
            if (ShadersModHelper.isShaderPackInUse()) {
                matrixStack.mulPose(Axis.XP.rotationDegrees(player.getXRot()));
                matrixStack.mulPose(Axis.YP.rotationDegrees(yaw + 180.0F));
            }
            
            matrixStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
            
            matrixStack.translate(
                (float) firstPersonOffset.x,
                (float) firstPersonOffset.y,
                (float) firstPersonOffset.z - 0.5F
            );
            matrixStack.mulPose(Axis.ZP.rotationDegrees(180.0f));
            matrixStack.scale(1.2F, 1.0F, 1.0F);
            
            // Keep the blade aligned with the camera without swinging through extreme pitch angles.
            matrixStack.mulPose(Axis.XP.rotationDegrees(-Mth.clamp(player.getXRot(), -60.0F, 10.0F)));
            
            // layer.disableOffhandRendering();
            layer.render(matrixStack, bufferIn, combinedLightIn, player, 0, 0, partialTicks, 0, 0, 0);
        }
    }
    
    private static Vec3 resolveFirstPersonOffset(ISlashBladeState state) {
        Vec3 offset = state.getFirstPersonOffset();
        if (!offset.equals(Vec3.ZERO)) {
            return offset;
        }
        String key = state.getTranslationKey();
        if (key.length() > 5) {
            try {
                Identifier bladeName = Identifier.tryParse(
                    key.substring(5).replaceFirst(Pattern.quote("."), Matcher.quoteReplacement(":"))
                );
                if (bladeName != null) {
                    SlashBladeDefinition definition = BladeModelManager.getClientSlashBladeRegistry().getValue(bladeName);
                    if (definition != null) {
                        return definition.getRenderDefinition().getFirstPersonOffset();
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return offset;
    }
}
