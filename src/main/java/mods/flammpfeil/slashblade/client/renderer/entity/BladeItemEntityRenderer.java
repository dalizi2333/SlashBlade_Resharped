package mods.flammpfeil.slashblade.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.client.renderer.model.obj.WavefrontObject;
import mods.flammpfeil.slashblade.client.renderer.util.BladeRenderState;
import mods.flammpfeil.slashblade.client.renderer.util.MSAutoCloser;
import mods.flammpfeil.slashblade.entity.BladeItemEntity;
import mods.flammpfeil.slashblade.item.SwordType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;

public class BladeItemEntityRenderer extends BladeEntityRenderer<BladeItemEntity> {
    public BladeItemEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
    
    @Override
    public void render(BladeItemEntity itemIn, float entityYRot, float partialTick, PoseStack matrixStackIn,
                       SubmitNodeCollector bufferIn, int packedLightIn) {
        this.shadowRadius = 0;
        
        if (!itemIn.getItem().isEmpty()) {
            renderBlade(itemIn, entityYRot, partialTick, matrixStackIn, bufferIn, packedLightIn);
        }
    }
    
    private void renderBlade(ItemEntity itemIn, float entityYRot, float partialTick, PoseStack matrixStackIn,
                             SubmitNodeCollector bufferIn, int packedLightIn) {
        if (itemIn instanceof BladeItemEntity bladeItem) {
            try (MSAutoCloser ignored = MSAutoCloser.pushMatrix(matrixStackIn)) {
                matrixStackIn.mulPose(Axis.YP.rotationDegrees(entityYRot));
                
                ItemStack current = itemIn.getItem();
                
                EnumSet<SwordType> types = SwordType.from(current);
                    var state = BladeStateAccess.of(current);
                Identifier modelLocation = state
                    .map((s) -> s.getModel().orElseGet(bladeItem::getModel)).orElseGet(bladeItem::getModel);
                Identifier textureLocation = state
                    .map((s) -> s.getTexture().orElseGet(bladeItem::getTexture))
                    .orElseGet(bladeItem::getTexture);
                
                WavefrontObject model = BladeModelManager.getInstance().getModel(modelLocation);
                
                float scale = 0.00625f;
                
                try (MSAutoCloser ignored1 = MSAutoCloser.pushMatrix(matrixStackIn)) {
                    
                    float heightOffset;
                    float xOffset;
                    String renderTarget;
                    if (types.contains(SwordType.EDGEFRAGMENT)) {
                        heightOffset = 225;
                        xOffset = 200;
                        renderTarget = "blade_fragment";
                    } else if (types.contains(SwordType.BROKEN)) {
                        heightOffset = 100;
                        xOffset = 30;
                        renderTarget = "blade_damaged";
                    } else {
                        heightOffset = 225;
                        xOffset = 120;
                        renderTarget = "blade";
                    }
                    
                    if (itemIn.isInWater()) {
                        
                        matrixStackIn.translate(0, 0.025f, 0);
                        matrixStackIn.mulPose(Axis.YP.rotationDegrees(itemIn.bobOffs));
                        
                        matrixStackIn.scale(scale, scale, scale);
                        
                        matrixStackIn.mulPose(Axis.XP.rotationDegrees(90));
                        
                    } else if (!itemIn.onGround()) {
                        matrixStackIn.scale(scale, scale, scale);
                        
                        float speed = -81f;
                        matrixStackIn.mulPose(Axis.ZP.rotationDegrees(speed * (itemIn.tickCount + partialTick)));
                        matrixStackIn.translate(xOffset, 0, 0);
                    } else {
                        matrixStackIn.scale(scale, scale, scale);
                        
                        matrixStackIn
                            .mulPose(Axis.ZP.rotationDegrees(60 + (float) Math.toDegrees(itemIn.bobOffs / 6.0)));
                        matrixStackIn.translate(heightOffset, 0, 0);
                    }
                    
                    BladeRenderState.renderOverrided(current, model, renderTarget, textureLocation, matrixStackIn,
                        bufferIn, packedLightIn);
                    BladeRenderState.renderOverridedLuminous(current, model, renderTarget + "_luminous",
                        textureLocation, matrixStackIn, bufferIn, packedLightIn);
                }
                
                if (itemIn.isInWater() || itemIn.onGround() && !types.contains(SwordType.NOSCABBARD)) {
                    
                    try (MSAutoCloser ignored1 = MSAutoCloser.pushMatrix(matrixStackIn)) {
                        
                        matrixStackIn.translate(0, 0.025f, 0);
                        
                        matrixStackIn.mulPose(Axis.YP.rotationDegrees(itemIn.bobOffs));
                        
                        if (!itemIn.isInWater()) {
                            matrixStackIn.translate(0.75, 0, -0.4);
                        }
                        
                        matrixStackIn.scale(scale, scale, scale);
                        
                        matrixStackIn.mulPose(Axis.XP.rotationDegrees(90));
                        
                        String renderTarget = "sheath";
                        
                        BladeRenderState.renderOverrided(current, model, renderTarget, textureLocation, matrixStackIn,
                            bufferIn, packedLightIn);
                        BladeRenderState.renderOverridedLuminous(current, model, renderTarget + "_luminous",
                            textureLocation, matrixStackIn, bufferIn, packedLightIn);
                    }
                }
                
            }
        }
        // todo: fire render override?
    }
    
}
