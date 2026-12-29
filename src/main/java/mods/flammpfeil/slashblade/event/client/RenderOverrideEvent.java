package mods.flammpfeil.slashblade.event.client;

import com.mojang.blaze3d.vertex.PoseStack;
import mods.flammpfeil.slashblade.client.renderer.model.obj.WavefrontObject;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;

import java.util.function.Function;

public class RenderOverrideEvent extends Event implements ICancellableEvent {
    ItemStack stack;
    WavefrontObject model;
    String target;
    Identifier texture;

    PoseStack matrixStack;
    SubmitNodeCollector buffer;

    WavefrontObject originalModel;
    String originalTarget;
    Identifier originalTexture;

    int packedLightIn;
    Function<Identifier, RenderType> getRenderType;
    boolean enableEffect;

    public Identifier getTexture() {
        return texture;
    }

    public void setTexture(Identifier texture) {
        this.texture = texture;
    }

    public Identifier getOriginalTexture() {
        return originalTexture;
    }

    public WavefrontObject getOriginalModel() {
        return originalModel;
    }

    public String getOriginalTarget() {
        return originalTarget;
    }

    public ItemStack getStack() {
        return stack;
    }

    public WavefrontObject getModel() {
        return model;
    }

    public void setModel(WavefrontObject model) {
        this.model = model;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public PoseStack getPoseStack() {
        return matrixStack;
    }

    public SubmitNodeCollector getBuffer() {
        return buffer;
    }

    public int getPackedLightIn() {
        return packedLightIn;
    }

    public void setPackedLightIn(int packedLightIn) {
        this.packedLightIn = packedLightIn;
    }

    public Function<Identifier, RenderType> getGetRenderType() {
        return getRenderType;
    }

    public void setGetRenderType(Function<Identifier, RenderType> getRenderType) {
        this.getRenderType = getRenderType;
    }

    public boolean isEnableEffect() {
        return enableEffect;
    }

    public void setEnableEffect(boolean enableEffect) {
        this.enableEffect = enableEffect;
    }

    public RenderOverrideEvent(ItemStack stack, WavefrontObject model, String target, Identifier texture,
                               PoseStack matrixStack, SubmitNodeCollector buffer, int packedLightIn, Function<Identifier, RenderType> getRenderType, boolean enableEffect) {
        super();
        this.stack = stack;
        this.originalModel = this.model = model;
        this.originalTarget = this.target = target;
        this.originalTexture = this.texture = texture;

        this.matrixStack = matrixStack;
        this.buffer = buffer;
        this.packedLightIn = packedLightIn;
        this.getRenderType = getRenderType;
        this.enableEffect = enableEffect;
    }

    public static RenderOverrideEvent onRenderOverride(ItemStack stack, WavefrontObject model, String target,
                                                       Identifier texture, PoseStack matrixStack, SubmitNodeCollector buffer, int packedLightIn, Function<Identifier, RenderType> getRenderType, boolean enableEffect) {
        RenderOverrideEvent event = new RenderOverrideEvent(stack, model, target, texture, matrixStack, buffer, packedLightIn, getRenderType, enableEffect);
        NeoForge.EVENT_BUS.post(event);
        return event;
    }
}
