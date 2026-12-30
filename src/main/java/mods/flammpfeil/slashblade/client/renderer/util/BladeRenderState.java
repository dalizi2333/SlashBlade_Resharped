package mods.flammpfeil.slashblade.client.renderer.util;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.mojang.blaze3d.vertex.PoseStack;
import mods.flammpfeil.slashblade.client.renderer.model.obj.Face;
import mods.flammpfeil.slashblade.client.renderer.model.obj.WavefrontObject;
import mods.flammpfeil.slashblade.event.client.RenderOverrideEvent;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.awt.*;
import java.util.function.Function;

public class BladeRenderState {

    private static final Color defaultColor = Color.white;
    private static Color col = defaultColor;

    public static void setCol(int rgba) {
        setCol(rgba, true);
    }

    public static void setCol(int rgb, boolean hasAlpha) {
        setCol(new Color(rgb, hasAlpha));
    }

    public static void setCol(Color value) {
        col = value;
    }

    public static final int MAX_LIGHT = 15728864;

    public static void resetCol() {
        col = defaultColor;
    }

    private BladeRenderState() {}

    static public void renderOverrided(ItemStack stack, WavefrontObject model, String target, Identifier texture,
                                       PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn) {

        renderOverrided(stack, model, target, texture, matrixStackIn, bufferIn,
                packedLightIn, tex -> RenderTypes.entityTranslucent(tex, false), true);
    }

    static public void renderOverridedColorWrite(ItemStack stack, WavefrontObject model, String target,
                                                 Identifier texture, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn) {
        renderOverrided(stack, model, target, texture, matrixStackIn, bufferIn, packedLightIn,
                tex -> RenderTypes.entityTranslucent(tex, false), true);
    }

    static public void renderChargeEffect(ItemStack stack, float f, WavefrontObject model, String target,
                                          Identifier texture, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn) {
        Face.setUvOperator(1, 1, f * 0.1F % 1.0F, f * 0.01F % 1.0F);
        renderOverrided(stack, model, target, texture, matrixStackIn, bufferIn, packedLightIn,
                tex -> RenderTypes.entityTranslucentEmissive(tex, false), false);
    }

    static public void renderOverridedLuminous(ItemStack stack, WavefrontObject model, String target,
                                               Identifier texture, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn) {
        renderOverrided(stack, model, target, texture, matrixStackIn, bufferIn, packedLightIn,
                tex -> RenderTypes.entityTranslucentEmissive(tex, false), false);
    }

    static public void renderOverridedLuminousDepthWrite(ItemStack stack, WavefrontObject model, String target,
                                                         Identifier texture, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn) {
        renderOverrided(stack, model, target, texture, matrixStackIn, bufferIn, packedLightIn,
                tex -> RenderTypes.entityTranslucentEmissive(tex, false), false);
    }

    static public void renderOverridedReverseLuminous(ItemStack stack, WavefrontObject model, String target,
                                                      Identifier texture, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn) {
        renderOverrided(stack, model, target, texture, matrixStackIn, bufferIn, packedLightIn,
                tex -> RenderTypes.entityTranslucentEmissive(tex, false), false);
    }

    static public void renderOverrided(ItemStack stack, WavefrontObject model, String target, Identifier texture,
                                       PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn,
                                       Function<Identifier, RenderType> getRenderType, boolean enableEffect) {
        try {
            RenderOverrideEvent event = RenderOverrideEvent.onRenderOverride(stack, model, target, texture,
                    matrixStackIn, bufferIn, packedLightIn, getRenderType, enableEffect);
            if (event.isCanceled() || BladeGeometry.submitSkin(event, col.getRGB())) return;
            var group = event.getModel().findGroup(event.getTarget());
            if (group == null || group.faces.isEmpty()) return;
            var type = event.getGetRenderType().apply(event.getTexture());
            BladeGeometry.submit(event, group, type, col.getRGB(), false);
            if (stack.hasFoil() && event.isEnableEffect()) {
                BladeGeometry.submit(event, group, RenderTypes.entityGlint(), col.getRGB(), true);
            }
        } finally {
            Face.resetAlphaOverride();
            Face.resetUvOperator();
            resetCol();
        }
    }
}
