package mods.flammpfeil.slashblade.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateData;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.client.renderer.model.BladeFirstPersonRender;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModel;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.client.renderer.model.obj.WavefrontObject;
import mods.flammpfeil.slashblade.client.renderer.util.BladeRenderState;
import mods.flammpfeil.slashblade.client.renderer.util.MSAutoCloser;
import mods.flammpfeil.slashblade.init.DefaultResources;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.item.ItemSlashBladeDetune;
import mods.flammpfeil.slashblade.item.SwordType;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.EnumSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SlashBladeTEISR {
    public void renderBlade(ItemStack stack, ItemDisplayContext transformType, PoseStack matrixStack,
                            SubmitNodeCollector bufferIn, int combinedLightIn, BladeModel.Mount stand) {
        if (transformType.firstPerson()) {
            var player = Minecraft.getInstance().player;
            if (player != null) {
                boolean main = (transformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                        == (player.getMainArm() == HumanoidArm.RIGHT);
                if (main) {
                    BladeFirstPersonRender.getInstance().render(matrixStack, bufferIn, combinedLightIn);
                } else if (!(player.getMainHandItem().getItem() instanceof ItemSlashBlade)) {
                    try (MSAutoCloser ignored = MSAutoCloser.pushMatrix(matrixStack)) {
                        matrixStack.translate(0.5f, 0.5f, 0.5f);
                        renderIcon(stack, matrixStack, bufferIn, combinedLightIn, 0.008f);
                    }
                }
            }
            return;
        }

        try (MSAutoCloser ignored = MSAutoCloser.pushMatrix(matrixStack)) {
            
            matrixStack.translate(0.5f, 0.5f, 0.5f);
            
            if (transformType == ItemDisplayContext.GROUND) {
                matrixStack.translate(0, 0.15f, 0);
                renderIcon(stack, matrixStack, bufferIn, combinedLightIn, 0.005f);
            } else if (transformType == ItemDisplayContext.GUI) {
                renderIcon(stack, matrixStack, bufferIn, combinedLightIn, 0.008f, true);
            } else if (transformType == ItemDisplayContext.FIXED) {
                if (stand != null) {
                    renderModel(stack, matrixStack, bufferIn, combinedLightIn, stand);
                } else {
                    matrixStack.mulPose(Axis.YP.rotationDegrees(180.0f));
                    renderIcon(stack, matrixStack, bufferIn, combinedLightIn, 0.0095f);
                }
            } else {
                renderIcon(stack, matrixStack, bufferIn, combinedLightIn, 0.0095f);
            }
        }
        
    }
    
    public void renderIcon(ItemStack stack, PoseStack matrixStack, SubmitNodeCollector bufferIn, int lightIn,
                           float scale) {
        renderIcon(stack, matrixStack, bufferIn, lightIn, scale, false);
    }
    
    public void renderIcon(ItemStack stack, PoseStack matrixStack, SubmitNodeCollector bufferIn, int lightIn,
                           float scale, boolean renderDurability) {
        
        matrixStack.scale(scale, scale, scale);
        
        EnumSet<SwordType> types = SwordType.from(stack);
        
        var state = BladeStateAccess.of(stack);
        Identifier modelLocation = state
            .flatMap(ISlashBladeState::getModel)
            .orElseGet(() -> stackDefaultModel(stack));
        WavefrontObject model = BladeModelManager.getInstance().getModel(modelLocation);
        Identifier textureLocation = state
            .flatMap(ISlashBladeState::getTexture)
            .orElseGet(() -> stackDefaultTexture(stack));
        
        String renderTarget;
        if (types.contains(SwordType.BROKEN)) {
            renderTarget = "item_damaged";
        } else if (types.contains(SwordType.NOSCABBARD)) {
            renderTarget = "item_bladens";
        } else {
            renderTarget = "item_blade";
        }
        
        BladeRenderState.renderOverrided(stack, model, renderTarget, textureLocation, matrixStack, bufferIn, lightIn);
        BladeRenderState.renderOverridedLuminous(stack, model, renderTarget + "_luminous", textureLocation, matrixStack,
            bufferIn, lightIn);
        
        if (renderDurability) {
            
            WavefrontObject durabilityModel = BladeModelManager.getInstance()
                .getModel(DefaultResources.resourceDurabilityModel);
            
            float durability = (float) stack.getDamageValue() / (float) stack.getMaxDamage();
            matrixStack.translate(0.0F, 0.0F, 0.1f);
            
            Color aCol = new Color(0.25f, 0.25f, 0.25f, 1.0f);
            Color bCol = new Color(0xA52C63);
            int r = 0xFF & (int) Mth.lerp(aCol.getRed(), bCol.getRed(), durability);
            int g = 0xFF & (int) Mth.lerp(aCol.getGreen(), bCol.getGreen(), durability);
            int b = 0xFF & (int) Mth.lerp(aCol.getBlue(), bCol.getBlue(), durability);
            
            BladeRenderState.setCol(new Color(r, g, b));
            BladeRenderState.renderOverrided(stack, durabilityModel, "base", DefaultResources.resourceDurabilityTexture,
                matrixStack, bufferIn, lightIn);
            
            boolean isBroken = types.contains(SwordType.BROKEN);
            matrixStack.translate(0.0F, 0.0F, -2.0f * durability);
            
            BladeRenderState.renderOverrided(stack, durabilityModel, isBroken ? "color_r" : "color",
                DefaultResources.resourceDurabilityTexture, matrixStack, bufferIn, lightIn);
            
        }
    }
    
    public Identifier stackDefaultModel(ItemStack stack) {
        BladeStateData data = BladeStateAccess.getDataOrDefault(stack);
        String name = data.model().map(Identifier::toString).orElse(null);
        
        if (!(stack.getItem() instanceof ItemSlashBladeDetune)) {
            String key = data.translationKey();
            if (!key.isBlank()) {
                try {
                    Identifier bladeName =
                        Identifier.parse(key.substring(5).replaceFirst(Pattern.quote("."), Matcher.quoteReplacement(":")));
                    SlashBladeDefinition slashBladeDefinition = BladeModelManager
                        .getClientSlashBladeRegistry().getValue(bladeName);
                    if (slashBladeDefinition != null) {
                        name = slashBladeDefinition.getRenderDefinition().getModelName().toString();
                    }
                } catch (Exception e) {
                    // ignore
                }
            }
        }
        if (name != null && !name.isBlank()) {
            Identifier resourceLocation = Identifier.tryParse(name);
            if (resourceLocation != null) {
                return resourceLocation;
            }
        }
        return DefaultResources.resourceDefaultModel;
    }
    
    public Identifier stackDefaultTexture(ItemStack stack) {
        BladeStateData data = BladeStateAccess.getDataOrDefault(stack);
        String name = data.texture().map(Identifier::toString).orElse(null);
        
        if (!(stack.getItem() instanceof ItemSlashBladeDetune)) {
            String key = data.translationKey();
            if (!key.isBlank()) {
                try {
                    Identifier bladeName =
                        Identifier.parse(key.substring(5).replaceFirst(Pattern.quote("."), Matcher.quoteReplacement(":")));
                    SlashBladeDefinition slashBladeDefinition = BladeModelManager.getClientSlashBladeRegistry().getValue(bladeName);
                    if (slashBladeDefinition != null) {
                        name = slashBladeDefinition.getRenderDefinition().getTextureName().toString();
                    }
                } catch (Exception e) {
                    // ignore
                }
            }
        }
        if (name != null && !name.isBlank()) {
            Identifier resourceLocation = Identifier.tryParse(name);
            if (resourceLocation != null) {
                return resourceLocation;
            }
        }
        return DefaultResources.resourceDefaultTexture;
    }
    
    private void renderModel(ItemStack stack, PoseStack matrixStack, SubmitNodeCollector bufferIn, int lightIn, BladeModel.Mount stand) {
        
        float scale = 0.003125f;
        matrixStack.scale(scale, scale, scale);
        float defaultOffset = 130;
        matrixStack.translate(defaultOffset, 0, 0);
        
        EnumSet<SwordType> types = SwordType.from(stack);
        // BladeModel.itemBlade.getModelLocation(itemStackIn)
        
        var state = BladeStateAccess.of(stack);
        Identifier modelLocation = state
            .flatMap(ISlashBladeState::getModel)
            .orElseGet(() -> stackDefaultModel(stack));
        WavefrontObject model = BladeModelManager.getInstance().getModel(modelLocation);
        Identifier textureLocation = state
            .flatMap(ISlashBladeState::getTexture)
            .orElseGet(() -> stackDefaultTexture(stack));
        
        Vec3 bladeOffset = Vec3.ZERO;
        float bladeOffsetRot = 0;
        float bladeOffsetBaseRot = -3;
        Vec3 sheathOffset = Vec3.ZERO;
        float sheathOffsetRot = 0;
        float sheathOffsetBaseRot = -3;
        boolean vFlip = false;
        boolean hFlip = false;
        boolean hasScabbard = true;
        
        if (stand != null) {
            Item type = stand.type();

            Pose pose = stand.pose();
            switch (pose.ordinal()) {
                case 0:
                    break;
                case 1:
                    vFlip = true;
                    break;
                case 2:
                    vFlip = true;
                    hFlip = true;
                    break;
                case 3:
                    hFlip = true;
                    break;
                case 4:
                    hasScabbard = false;
                    break;
                case 5:
                    hFlip = true;
                    hasScabbard = false;
                    break;
            }

            if (type != null) {
                if (type.equals(SlashBladeItems.BLADESTAND_2.get())) {
                    bladeOffset = new Vec3(0, 21.5f, 0);
                    if (hFlip) {
                        sheathOffset = new Vec3(-40, -27, 0);
                    } else {
                        sheathOffset = new Vec3(40, -27, 0);
                    }
                    sheathOffsetBaseRot = -4;
                } else if (type.equals(SlashBladeItems.BLADESTAND_V.get())) {
                    bladeOffset = new Vec3(-100, 230, 0);
                    sheathOffset = new Vec3(-100, 230, 0);
                    bladeOffsetRot = 80;
                    sheathOffsetRot = 80;
                } else if (type.equals(SlashBladeItems.BLADESTAND_S.get())) {
                    if (hFlip) {
                        bladeOffset = new Vec3(60, -25, 0);
                        sheathOffset = new Vec3(60, -25, 0);
                    } else {
                        bladeOffset = new Vec3(-60, -25, 0);
                        sheathOffset = new Vec3(-60, -25, 0);
                    }
                } else if (type.equals(SlashBladeItems.BLADESTAND_1_W.get())) {
                } else if (type.equals(SlashBladeItems.BLADESTAND_2_W.get())) {
                    bladeOffset = new Vec3(0, 21.5f, 0);
                    if (hFlip) {
                        sheathOffset = new Vec3(-40, -27, 0);
                    } else {
                        sheathOffset = new Vec3(40, -27, 0);
                    }
                    sheathOffsetBaseRot = -4;
                }
            }
        }
        
        try (MSAutoCloser ignored = MSAutoCloser.pushMatrix(matrixStack)) {
            String renderTarget;
            if (types.contains(SwordType.BROKEN)) {
                renderTarget = "blade_damaged";
            } else {
                renderTarget = "blade";
            }
            
            matrixStack.translate(bladeOffset.x, bladeOffset.y, bladeOffset.z);
            matrixStack.mulPose(Axis.ZP.rotationDegrees(bladeOffsetRot));
            
            if (vFlip) {
                matrixStack.mulPose(Axis.XP.rotationDegrees(180.0f));
                matrixStack.translate(0, -15, 0);
                
                matrixStack.translate(0, 5, 0);
            }
            
            if (hFlip) {
                double offset = defaultOffset;
                matrixStack.translate(-offset, 0, 0);
                matrixStack.mulPose(Axis.YP.rotationDegrees(180.0f));
                matrixStack.translate(offset, 0, 0);
            }
            
            matrixStack.mulPose(Axis.ZP.rotationDegrees(bladeOffsetBaseRot));
            
            BladeRenderState.renderOverrided(stack, model, renderTarget, textureLocation, matrixStack, bufferIn,
                lightIn);
            BladeRenderState.renderOverridedLuminous(stack, model, renderTarget + "_luminous", textureLocation,
                matrixStack, bufferIn, lightIn);
        }
        
        if (hasScabbard) {
            try (MSAutoCloser ignored = MSAutoCloser.pushMatrix(matrixStack)) {
                String renderTarget = "sheath";
                
                matrixStack.translate(sheathOffset.x, sheathOffset.y, sheathOffset.z);
                matrixStack.mulPose(Axis.ZP.rotationDegrees(sheathOffsetRot));
                
                if (vFlip) {
                    matrixStack.mulPose(Axis.XP.rotationDegrees(180.0f));
                    matrixStack.translate(0, -15, 0);
                    
                    matrixStack.translate(0, 5, 0);
                }
                
                if (hFlip) {
                    double offset = defaultOffset;
                    matrixStack.translate(-offset, 0, 0);
                    matrixStack.mulPose(Axis.YP.rotationDegrees(180.0f));
                    matrixStack.translate(offset, 0, 0);
                }
                
                matrixStack.mulPose(Axis.ZP.rotationDegrees(sheathOffsetBaseRot));
                
                BladeRenderState.renderOverrided(stack, model, renderTarget, textureLocation, matrixStack, bufferIn,
                    lightIn);
                BladeRenderState.renderOverridedLuminous(stack, model, renderTarget + "_luminous", textureLocation,
                    matrixStack, bufferIn, lightIn);
            }
        }
        
    }
}
