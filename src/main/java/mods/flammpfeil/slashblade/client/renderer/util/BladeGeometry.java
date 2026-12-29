package mods.flammpfeil.slashblade.client.renderer.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.engine_room.flywheel.backend.actor.ActorMesh;
import dev.engine_room.flywheel.backend.actor.ActorPose;
import dev.engine_room.flywheel.backend.actor.ActorRenderer;
import dev.engine_room.flywheel.lib.util.ShadersModHelper;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.client.renderer.model.obj.Face;
import mods.flammpfeil.slashblade.client.renderer.model.obj.GroupObject;
import mods.flammpfeil.slashblade.event.client.RenderOverrideEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.GameShuttingDownEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.HashMap;
import java.util.Map;

/** Compiles each OBJ group once. All transient state is captured before submission, including the UV scroll. */
@Mod(value = SlashBlade.AIC_ID, dist = Dist.CLIENT)
public final class BladeGeometry {
    private static final boolean HOST = Boolean.getBoolean("slashblade.aic.host");
    private static BladeGeometry instance;
    private final Map<Key, Geometry> meshes = new HashMap<>();
    private final ActorPose pose = new ActorPose();
    private ActorRenderer renderer;
    private Level level;
    private long frame, uploads, releases, draws, luminous, fallbacks, glints, animated;

    public BladeGeometry(IEventBus modBus) {
        instance = this;
        modBus.addListener(AddClientReloadListenersEvent.class, e -> e.addListener(
                SlashBlade.prefix("actor_meshes"),
                (PreparableReloadListener) (state, worker, barrier, game) ->
                        barrier.wait(Boolean.TRUE).thenRunAsync(this::release, game)));
        NeoForge.EVENT_BUS.addListener(GameShuttingDownEvent.class, e -> release());
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class, e -> {
            ++frame;
            var current = Minecraft.getInstance().level;
            if (current != level) {
                release();
                level = current;
            }
            if (frame % 60 == 0) meshes.values().removeIf(mesh -> {
                if (frame - mesh.lastUse <= 180) return false;
                mesh.close();
                return true;
            });
        });
    }

    private void release() {
        meshes.values().forEach(Geometry::close);
        meshes.clear();
        if (renderer != null) renderer.close();
        renderer = null;
        level = null;
    }

    static void submit(RenderOverrideEvent event, GroupObject group, RenderType type, int color, boolean glint) {
        var key = new Key(group, Face.alphaOverride == Face.alphaOverrideYZZ);
        var uv = new Vector4f(Face.uvOperator);
        var texture = event.getTexture();
        int light = event.getPackedLightIn();
        event.getBuffer().submitCustomGeometry(event.getPoseStack(), type, (matrix, consumer) -> {
            if (!glint && instance.draw(key, matrix, type, texture, uv, color, light)) return;
            if (glint) instance.glints++;
            else instance.fallbacks++;
            host(key, matrix, consumer, uv, color, light);
        });
    }

    private boolean draw(Key key, PoseStack.Pose transform, RenderType type, Identifier texture, Vector4f uv,
                         int tint, int light) {
        if (HOST || ShadersModHelper.isShaderPackInUse()) return false;
        var pipeline = type.pipeline();
        if (renderer == null) renderer = new ActorRenderer();
        if (!pipeline.getStencilTest().isEmpty() || !renderer.supports(pipeline)) return false;
        var mesh = meshes.computeIfAbsent(key, Geometry::new);
        mesh.lastUse = frame;
        pose.reset(1, ARGB.red(tint) / 255f, ARGB.green(tint) / 255f, ARGB.blue(tint) / 255f,
                ARGB.alpha(tint) / 255f, light, OverlayTexture.NO_OVERLAY);
        pose.set(0, transform.pose(), transform.normal());
        pose.show(0);
        var image = Minecraft.getInstance().getTextureManager().getTexture(texture);
        var texMatrix = new Matrix4f().translation(uv.z, uv.w, 0).scale(uv.x, uv.y, 1);
        int count = renderer.draw(mesh.buffer, pose, frame, pipeline, image, texMatrix);
        draws += count;
        if (key.group.name.endsWith("_luminous")) luminous += count;
        if (!uv.equals(Face.uvDefaultOperator)) animated += count;
        return count > 0;
    }

    private static void host(Key key, PoseStack.Pose pose, VertexConsumer consumer, Vector4f uv, int tint, int light) {
        key.write((x, y, z, color, u, v, nx, ny, nz) -> consumer.addVertex(pose, x, y, z)
                .setColor(tint & color).setUv(u * uv.x + uv.z, v * uv.y + uv.w)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz));
    }

    @FunctionalInterface
    private interface VertexWriter {
        void write(float x, float y, float z, int color, float u, float v, float nx, float ny, float nz);
    }

    private record Key(GroupObject group, boolean fade) {
        void write(VertexWriter out) {
            for (var face : group.faces) {
                // The OBJ reader accepts triangles and quads. Repeat the last corner of a triangle
                // to give the shared quad index buffer a degenerate second triangle.
                if (face.vertices.length != 3 && face.vertices.length != 4)
                    throw new IllegalArgumentException("Invalid OBJ face in " + group.name);
                if (face.faceNormal == null) face.faceNormal = face.calculateFaceNormal();
                for (int j = 0; j < 4; j++) {
                    int i = Math.min(j, face.vertices.length - 1);
                    var p = face.vertices[i];
                    var n = face.vertexNormals != null ? face.vertexNormals[i] : face.faceNormal;
                    float u = 0, v = 0;
                    if (face.textureCoordinates != null && face.textureCoordinates.length != 0) {
                        var t = face.textureCoordinates[i];
                        u = t.u + (face.texUSign != null && face.texUSign[i] ? -0.0005f : 0.0005f);
                        v = t.v + (face.texVSign != null && face.texVSign[i] ? -0.0005f : 0.0005f);
                    }
                    out.write(p.x, p.y, p.z, fade && p.y == 0 ? 0x00ffffff : -1, u, v, n.x, n.y, n.z);
                }
            }
        }
    }

    private final class Geometry implements AutoCloseable {
        final ActorMesh buffer;
        long lastUse;

        Geometry(Key key) {
            buffer = new ActorMesh(new int[] {Math.multiplyExact(key.group.faces.size(), 4)},
                    (part, out) -> key.write(out::vertex));
            uploads++;
        }

        @Override
        public void close() {
            buffer.close();
            releases++;
        }
    }

    public record Counters(long uploads, long releases, long draws, long luminous, long animated,
                           long fallbacks, long glints, int live) {}

    public static Counters counters() {
        var c = instance;
        return new Counters(c.uploads, c.releases, c.draws, c.luminous, c.animated, c.fallbacks, c.glints,
                c.meshes.size());
    }
}
