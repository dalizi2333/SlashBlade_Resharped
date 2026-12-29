package mods.flammpfeil.slashblade.client.renderer.layers;

import com.google.common.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.compat.playerAnim.PlayerAnimationOverrider;
import mods.flammpfeil.slashblade.event.client.UserPoseOverrider;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import mods.flammpfeil.slashblade.event.client.SneakingMotionCanceller;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

@EventBusSubscriber(modid = SlashBlade.AIC_ID, value = Dist.CLIENT)
public final class BladeLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private static final ContextKey<Integer> OWNER = new ContextKey<>(SlashBlade.prefix("blade_owner"));
    private final BladeGrip hands = new BladeGrip();
    private final LayerSlashBlade<LivingEntity> layer = new LayerMainBlade<LivingEntity>().initAsMainLayer();

    private BladeLayer(LivingEntityRenderer<?, S, M> renderer) {
        super(renderer);
    }

    @SubscribeEvent
    public static void extract(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {},
                (entity, state) -> {
                    state.setRenderData(OWNER, entity.getId());
                    SneakingMotionCanceller.extract(entity, state);
                });
    }

    @Nullable
    public static LivingEntity owner(LivingEntityRenderState state) {
        Integer id = state.getRenderData(OWNER);
        var level = Minecraft.getInstance().level;
        return id != null && level != null && level.getEntity(id) instanceof LivingEntity living ? living : null;
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.AddLayers event) {
        Set<EntityRenderer<?, ?>> renderers = Collections.newSetFromMap(new IdentityHashMap<>());
        for (var skin : event.getSkins()) {
            renderers.add(event.getPlayerRenderer(skin));
            renderers.add(event.getMannequinRenderer(skin));
        }
        for (var type : event.getEntityTypes()) renderers.add(event.getRenderer(type));
        for (var renderer : renderers) {
            if (renderer instanceof LivingEntityRenderer<?, ?, ?> living) attach(living);
        }
    }

    private static <S extends LivingEntityRenderState, M extends EntityModel<? super S>>
    void attach(LivingEntityRenderer<?, S, M> renderer) {
        renderer.addLayer(new BladeLayer<>(renderer));
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, S state, float yaw, float pitch) {
        var entity = owner(state);
        if (entity == null) return;
        BladeGrip grip = null;
        if (UserPoseOverrider.PAL && state instanceof AvatarRenderState avatar
                && getParentModel() instanceof PlayerModel model && PlayerAnimationOverrider.holdsBlade(entity)) {
            hands.capture(model, avatar, pose);
            grip = hands;
        }
        layer.render(pose, nodes, light, entity, state.partialTick, grip);
    }
}
