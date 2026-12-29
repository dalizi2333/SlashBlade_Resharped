package mods.flammpfeil.slashblade.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.UUID;

/** Existing slash-effect callbacks still consume an entity at submission. Never retain one in a cached render state. */
abstract class BladeEntityRenderer<T extends Entity> extends EntityRenderer<T, BladeEntityRenderer.State> {
    BladeEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    static final class State extends EntityRenderState {
        private int id;
        private EntityType<?> type;
        private UUID uuid;
        private float yaw;
    }

    @Override
    public final State createRenderState() {
        return new State();
    }

    @Override
    public final void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.id = entity.getId();
        state.type = entity.getType();
        state.uuid = entity.getUUID();
        state.yaw = entity.getYRot(partialTick);
    }

    @Override
    @SuppressWarnings("unchecked")
    public final void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        var level = Minecraft.getInstance().level;
        var entity = level == null ? null : level.getEntity(state.id);
        if (entity == null || state.type != entity.getType() || !state.uuid.equals(entity.getUUID())) return;
        render((T) entity, state.yaw, state.partialTick, pose, nodes, state.lightCoords);
        super.submit(state, pose, nodes, camera);
    }

    public abstract void render(T entity, float yaw, float partialTick, PoseStack pose, SubmitNodeCollector nodes, int light);
}
