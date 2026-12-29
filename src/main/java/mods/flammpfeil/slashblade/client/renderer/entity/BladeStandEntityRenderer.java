package mods.flammpfeil.slashblade.client.renderer.entity;

import net.minecraft.client.renderer.item.ItemStackRenderState;

import net.minecraft.client.renderer.item.ItemModelResolver;

import net.minecraft.client.renderer.state.level.CameraRenderState;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

import net.minecraft.client.renderer.entity.EntityRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mods.flammpfeil.slashblade.client.renderer.util.MSAutoCloser;
import mods.flammpfeil.slashblade.entity.BladeStandEntity;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class BladeStandEntityRenderer extends EntityRenderer<BladeStandEntity, BladeStandEntityRenderer.State> {
    private final ItemModelResolver items;

    public BladeStandEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemModelResolver();
    }

    public static final class State extends EntityRenderState {
        final ItemStackRenderState stand = new ItemStackRenderState();
        final ItemStackRenderState held = new ItemStackRenderState();
        Item type;
        Vec3 offset;
        float xRot;
        float yRot;
        int rotation;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BladeStandEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.type = entity.currentType == null ? Items.AIR : entity.currentType;
        state.xRot = entity.getXRot();
        state.yRot = entity.getYRot();
        state.rotation = entity.getRotation();
        state.offset = Vec3.upFromBottomCenterOf(entity.getPos(), 0.75).subtract(entity.position());
        items.updateForNonLiving(state.stand, state.type.getDefaultInstance(), ItemDisplayContext.FIXED, entity);
        items.updateForNonLiving(state.held, entity.getItem(), ItemDisplayContext.FIXED, entity);
    }

    @Override
    public void submit(State state, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, CameraRenderState camera) {
        try (MSAutoCloser ignored = MSAutoCloser.pushMatrix(matrixStackIn)) {
            Vec3 vec = state.offset;
            matrixStackIn.translate(vec.x, vec.y, vec.z);
            matrixStackIn.mulPose(Axis.XP.rotationDegrees(state.xRot));
            matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F - state.yRot));
            
            try (MSAutoCloser ignored1 = MSAutoCloser.pushMatrix(matrixStackIn)) {
                int i = state.rotation;
                matrixStackIn.mulPose(Axis.ZP.rotationDegrees((float) i * 360.0F / 8.0F));
                
                matrixStackIn.scale(2, 2, 2);
                Item type = state.type;
                if (type != null) {
                    if (type.equals(SlashBladeItems.BLADESTAND_1.get())) {
                        matrixStackIn.mulPose(Axis.XP.rotationDegrees(-90f));
                    } else if (type.equals(SlashBladeItems.BLADESTAND_2.get())) {
                        matrixStackIn.mulPose(Axis.XP.rotationDegrees(-90f));
                    } else if (type.equals(SlashBladeItems.BLADESTAND_V.get())) {
                        matrixStackIn.mulPose(Axis.XP.rotationDegrees(-90f));
                    } else if (type.equals(SlashBladeItems.BLADESTAND_S.get())) {
                        matrixStackIn.mulPose(Axis.XP.rotationDegrees(-90f));
                    } else if (type.equals(SlashBladeItems.BLADESTAND_1_W.get())) {
                        matrixStackIn.mulPose(Axis.YP.rotationDegrees(180f));
                        matrixStackIn.translate(0, 0, -0.15f);
                    } else if (type.equals(SlashBladeItems.BLADESTAND_2_W.get())) {
                        matrixStackIn.mulPose(Axis.YP.rotationDegrees(180f));
                        matrixStackIn.translate(0, 0, -0.15f);
                    }
                    
                    // stand render
                    matrixStackIn.pushPose();
                    matrixStackIn.mulPose(Axis.XP.rotationDegrees(90));
                    matrixStackIn.scale(0.5f, 0.5f, 0.5f);
                    matrixStackIn.translate(0, 0, 0.44);
                    state.stand.submit(matrixStackIn, bufferIn, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
                    matrixStackIn.popPose();
                    
                    if (type.equals(SlashBladeItems.BLADESTAND_1_W.get()) || type.equals(SlashBladeItems.BLADESTAND_2_W.get())) {
                        matrixStackIn.translate(0, 0, -0.19f);
                    }
                    // blade render
                    matrixStackIn.mulPose(Axis.YP.rotationDegrees(-180f));
                    state.held.submit(matrixStackIn, bufferIn, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            }
        }
        
        super.submit(state, matrixStackIn, bufferIn, camera);
    }
}
