package mods.flammpfeil.slashblade.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.client.renderer.SlashBladeTEISR;
import mods.flammpfeil.slashblade.client.renderer.util.BladeGeometry;
import mods.flammpfeil.slashblade.entity.BladeStandEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import javax.annotation.Nullable;
import java.util.function.Consumer;

@EventBusSubscriber(modid = SlashBlade.AIC_ID, value = Dist.CLIENT)
public record BladeModel(ModelRenderProperties properties, Matrix4fc transform) implements ItemModel {
    private static final Renderer RENDERER = new Renderer();
    private static final Vector3fc[] BOUNDS = {
            new Vector3f(-0.5f, -0.5f, -0.5f), new Vector3f(-0.5f, -0.5f, 0.5f),
            new Vector3f(-0.5f, 0.5f, -0.5f), new Vector3f(-0.5f, 0.5f, 0.5f),
            new Vector3f(0.5f, -0.5f, -0.5f), new Vector3f(0.5f, -0.5f, 0.5f),
            new Vector3f(0.5f, 0.5f, -0.5f), new Vector3f(0.5f, 0.5f, 0.5f)
    };

    @SubscribeEvent
    public static void register(RegisterItemModelsEvent event) {
        event.register(SlashBlade.prefix("blade"), Unbaked.CODEC);
    }

    public record Mount(Item type, Pose pose) {}

    private record Argument(ItemStack stack, ItemDisplayContext context, @Nullable Mount stand) {}

    @Override
    public void update(ItemStackRenderState state, ItemStack stack, ItemModelResolver resolver,
                       ItemDisplayContext context, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        // A living renderer's MMD layer owns both hands in third person.
        if (context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) return;
        var mount = owner instanceof BladeStandEntity stand ? new Mount(stand.currentType, stand.getPose()) : null;
        ItemStack copy = stack.copy();
        state.appendModelIdentityElement(this);
        state.appendModelIdentityElement(copy.getComponents());
        BladeGeometry.identify(copy, state);
        if (mount != null) state.appendModelIdentityElement(mount);
        if (stack.hasFoil()) state.setAnimated();
        var layer = state.newLayer();
        layer.setExtents(() -> BOUNDS);
        layer.setLocalTransform(transform);
        properties.applyToLayer(layer, context);
        layer.setupSpecialModel(RENDERER, new Argument(copy, context, mount));
    }

    private static final class Renderer implements SpecialModelRenderer<Argument> {
        private final SlashBladeTEISR renderer = new SlashBladeTEISR();

        @Override
        public void submit(Argument arg, PoseStack pose, SubmitNodeCollector nodes, int light, int overlay,
                           boolean foil, int outline) {
            renderer.renderBlade(arg.stack, arg.context, pose, nodes, light, arg.stand);
        }

        @Override
        public Argument extractArgument(ItemStack stack) {
            return new Argument(stack.copy(), ItemDisplayContext.NONE, null);
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            for (var corner : BOUNDS) output.accept(corner);
        }
    }

    public record Unbaked(Identifier base) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> CODEC = Identifier.CODEC.fieldOf("base").xmap(Unbaked::new, Unbaked::base);

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc inheritedTransform) {
            var baker = context.blockModelBaker();
            var resolved = baker.getModel(base);
            return new BladeModel(ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.getTopTextureSlots()),
                    new Matrix4f(inheritedTransform));
        }

        @Override
        public MapCodec<? extends ItemModel.Unbaked> type() {
            return CODEC;
        }
    }
}
