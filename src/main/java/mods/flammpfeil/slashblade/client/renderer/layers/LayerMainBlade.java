package mods.flammpfeil.slashblade.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import jp.nyatla.nymmd.MmdException;
import jp.nyatla.nymmd.MmdMotionPlayerGL2;
import jp.nyatla.nymmd.MmdPmdModelMc;
import jp.nyatla.nymmd.MmdVmdMotionMc;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.client.renderer.model.BladeMotionManager;
import mods.flammpfeil.slashblade.client.renderer.model.obj.WavefrontObject;
import mods.flammpfeil.slashblade.client.renderer.util.BladeRenderState;
import mods.flammpfeil.slashblade.client.renderer.util.MSAutoCloser;
import mods.flammpfeil.slashblade.init.DefaultResources;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.util.TimeValueHelper;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.io.IOException;

public class LayerMainBlade<T extends LivingEntity> extends LayerSlashBlade<T> {
    private static int generation;
    private int loadedGeneration = -1;

    public static void reload() {
        generation++;
    }

    @Nullable
    private MmdMotionPlayerGL2 cachedMotionPlayer;
    
    private final float[] boneMatrixBuf = new float[16];
    private final Matrix4f bone = new Matrix4f();
    private final PoseStack.Pose blade = new PoseStack.Pose();
    private final PoseStack.Pose sheath = new PoseStack.Pose();

    private boolean place(PoseStack.Pose target, PoseStack.Pose base, MmdMotionPlayerGL2 player,
                          String name, float scale) {
        target.set(base);
        int index = player.getBoneIndexByName(name);
        if (index >= 0) {
            player._skinning_mat[index].getValue(boneMatrixBuf);
            target.scale(-1, 1, 1);
            target.mulPose(bone.set(boneMatrixBuf));
            target.scale(-1, 1, 1);
        }
        target.scale(scale, scale, scale);
        return index >= 0;
    }
    

    @Nullable
    private MmdMotionPlayerGL2 getMotionPlayer() {
        if (loadedGeneration != generation) {
            loadedGeneration = generation;
            cachedMotionPlayer = null;
            try {
                var rig = new MmdMotionPlayerGL2();
                rig.setPmd(new MmdPmdModelMc(SlashBlade.prefix("model/bladeholder.pmd")));
                cachedMotionPlayer = rig;
            } catch (IOException | MmdException e) {
                SlashBlade.LOGGER.warn("Cannot load blade holder rig", e);
            }
        }
        return cachedMotionPlayer;
    }

    @Override
    protected double getMaxSeconds(ComboState combo) {
        MmdVmdMotionMc motion = BladeMotionManager.getInstance().getMotion(combo.getMotionLoc());
        if (motion == null) {
            return 0;
        }
        return TimeValueHelper.getMSecFromFrames(motion.getMaxFrame());
    }
    
    @Override
    protected void renderMainBlade(PoseStack matrixStack, SubmitNodeCollector bufferIn, int lightIn,
                                   T entity, float partialTicks, ItemStack stack,
                                   ISlashBladeState s, ComboState combo, double timeMSec, @Nullable BladeGrip grip) {
        MmdMotionPlayerGL2 mmp = this.getMotionPlayer();
        MmdVmdMotionMc motion = BladeMotionManager.getInstance().getMotion(combo.getMotionLoc());
        
        // 无可用动画且播放器尚未持有 VMD 时，保持现状的提前返回语义。
        if (mmp == null || motion == null) return;
        try {
            mmp.setVmd(motion);
            mmp.updateMotionBonesAndSkinning((float) timeMSec);
        } catch (MmdException e) {
            SlashBlade.LOGGER.warn("Cannot pose blade for {}", combo.getMotionLoc(), e);
            return;
        }

        double motionYOffset = 1.5f;
        double motionScale = 1.5 / 12.0;
        double modelScaleBase = 0.0078125F; // 0.5^7
        
        try (MSAutoCloser ignored = MSAutoCloser.pushMatrix(matrixStack)) {
            
            this.setUserPose(matrixStack, entity, partialTicks, s, combo.getPoseSpace());
            
            // minecraft model neckPoint height = 1.5f
            // mmd model neckPoint height = 12.0f
            matrixStack.translate(0, motionYOffset, 0);
            
            matrixStack.scale((float) motionScale, (float) motionScale, (float) motionScale);
            
            // transpoze mmd to mc
            matrixStack.mulPose(Axis.ZP.rotationDegrees(180));
            
            Identifier textureLocation = s.getTexture().orElse(DefaultResources.resourceDefaultTexture);
            
            WavefrontObject obj = BladeModelManager.getInstance()
                .getModel(s.getModel().orElse(DefaultResources.resourceDefaultModel));
            
            float modelScale = (float) (modelScaleBase / motionScale);
            boolean hasBlade = place(blade, matrixStack.last(), mmp, "hardpointA", modelScale);
            boolean hasSheath = place(sheath, matrixStack.last(), mmp, "hardpointB", modelScale);
            if (grip != null && hasBlade && hasSheath) grip.correct(blade.pose(), sheath.pose());

            try (MSAutoCloser ignored1 = MSAutoCloser.pushMatrix(matrixStack)) {
                matrixStack.last().set(blade);
                
                String part;
                if (s.isBroken()) {
                    part = "blade_damaged";
                } else {
                    part = "blade";
                }
                
                BladeRenderState.renderOverrided(stack, obj, part, textureLocation, matrixStack, bufferIn,
                    lightIn);
                BladeRenderState.renderOverridedLuminous(stack, obj,
                    s.isBroken() ? BLADE_DAMAGED_LUMINOUS : BLADE_LUMINOUS, textureLocation,
                    matrixStack, bufferIn, lightIn);
            }
            
            try (MSAutoCloser ignored1 = MSAutoCloser.pushMatrix(matrixStack)) {
                matrixStack.last().set(sheath);
                BladeRenderState.renderOverrided(stack, obj, "sheath", textureLocation, matrixStack, bufferIn,
                    lightIn);
                BladeRenderState.renderOverridedLuminous(stack, obj, SHEATH_LUMINOUS, textureLocation,
                    matrixStack, bufferIn, lightIn);
                
                if (s.isCharged(entity)) {
                    float f = (float) entity.tickCount + partialTicks;
                    BladeRenderState.renderChargeEffect(stack, f, obj, "effect",
                        Identifier.parse("textures/entity/creeper/creeper_armor.png"), matrixStack,
                        bufferIn, lightIn);
                }
            }
        }
    }
}
