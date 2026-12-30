package dev.engine_room.flywheel.actorcheck;

import mods.flammpfeil.slashblade.client.renderer.util.BladeGeometry;
import mods.flammpfeil.slashblade.event.client.RenderOverrideEvent;
import mods.flammpfeil.slashblade.compat.playerAnim.PlayerAnimationOverrider;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import org.joml.Matrix4f;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static dev.engine_room.flywheel.actorcheck.Control.*;

final class ClientScene {
    private static final String[] WAIT = {"ready", "ready", "swung", "changed", "floor", "floor", "empty"};
    private static final String[] SHOT = {"first", "third", "combo", "yamato", "floor", "reload", "empty"};
    private final Set<Integer> motion = new HashSet<>();
    private final Set<Integer> whole = new HashSet<>();
    private final Set<Integer> arms = new HashSet<>();
    private float maxArm;
    private final Set<String> shots = new HashSet<>();
    private final boolean pal = ModList.get().isLoaded("player_animation_library");

    @SubscribeEvent
    public void actor(RenderLivingEvent.Post<?, ?, ?> event) {
        if (ActorViewer.shadowPass() || phase != 2 || !(event.getRenderer().getModel() instanceof PlayerModel player)) return;
        if (pal && !PlayerAnimationOverrider.active(Minecraft.getInstance().player)) return;
        int result = 0;
        for (var arm : java.util.List.of(player.rightArm, player.leftArm)) {
            for (float value : new float[] {arm.xRot, arm.yRot, arm.zRot, arm.x, arm.y, arm.z}) {
                check(Float.isFinite(value), "Non-finite arm pose");
                result = result * 31 + Math.round(1000 * value);
            }
        }
        maxArm = Math.max(maxArm, Math.max(Math.abs(player.rightArm.xRot), Math.abs(player.leftArm.xRot)));
        arms.add(result);
    }
    private Matrix4f blade, sheath;
    private int grips, draws;
    private int shadowBlades, shadowSheaths, shadowEvents, shadowExtra;
    private float rightError, leftError;
    private int phase, frames, stable, blades, sheaths, icons, luminous, previousIcons, extra;
    private boolean yasha, yamato, captured;
    private long oldDraws, oldGlow, oldUploads, oldReleases, oldAnimated;
    private CompletableFuture<Void> reload;

    @SubscribeEvent
    public void begin(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event) {
        // The connection screen can draw multiple frames before the first eligible capture.
        shadowBlades = shadowSheaths = 0;
        blades = sheaths = icons = luminous = 0;
        PalmLayer.seen = false;
        yasha = yamato = false;
        blade = sheath = null;
    }

    @SubscribeEvent
    public void draw(RenderOverrideEvent event) {
        String part = event.getTarget();
        if (event.getModel().findGroup(part) == null) return;
        if (ActorViewer.shadowPass()) {
            shadowEvents++;
            if (phase < 4 && part.equals("blade") && ++shadowBlades > 1) shadowExtra++;
            if (phase < 4 && part.equals("sheath") && ++shadowSheaths > 1) shadowExtra++;
            return;
        }
        boolean first = event.getTexture().getPath().endsWith("/yasha.png");
        boolean second = event.getTexture().getPath().endsWith("/yamato.png");
        if (part.startsWith("item_")) icons++;
        if (part.endsWith("_luminous")) luminous++;
        if (part.equals("blade")) {
            blades++;
            yasha |= first;
            yamato |= second;
            blade = new Matrix4f(event.getPoseStack().last().pose());
        }
        if (part.equals("sheath")) {
            sheaths++;
            sheath = new Matrix4f(event.getPoseStack().last().pose());
        }
    }

    boolean frame(Minecraft mc) {
        try {
            return advance(mc);
        } finally {
            previousIcons += icons;
            shadowBlades = shadowSheaths = 0;
        blades = sheaths = icons = luminous = 0;
            yasha = yamato = false;
            blade = sheath = null;
        }
    }

    private boolean advance(Minecraft mc) {
        if (++frames % 100 == 0) LOG.info("BLADE_WAIT phase={} frames={} blades={} sheaths={} icons={} yasha={} yamato={} glow={} gpu={}",
                phase, frames, blades, sheaths, icons, yasha, yamato, luminous, BladeGeometry.counters());
        check(frames < 1000, "No stable scene for phase " + phase);
        if (reload != null) {
            if (!reload.isDone()) return false;
            reload.join();
            reload = null;
        }
        if (phase == 2 && blade != null && sheath != null) {
            var relative = new Matrix4f(sheath).invert().mul(blade);
            if (!has("blade.swung")) whole.add(Math.round(blade.m00() * 100000));
            check(relative.isFinite(), "Invalid hardpoint transform");
            // Ignore float jitter from camera and the shared parent.
            int hash = 0;
            for (float value : relative.get(new float[16])) hash = 31 * hash + Math.round(value * 1000);
            motion.add(hash);
            if (pal && PalmLayer.seen && PlayerAnimationOverrider.holdsBlade(mc.player)) {
                var point = blade.getTranslation(new org.joml.Vector3f());
                check(point.isFinite() && PalmLayer.left.isFinite() && PalmLayer.right.isFinite(), "Invalid grip");
                var scabbard = sheath.transformPosition(-56, 0, 0, new org.joml.Vector3f());
                leftError = Math.max(leftError, scabbard.distance(PalmLayer.left));
                if ("combo_a3".equals(PalmLayer.combo) && PalmLayer.elapsed >= 3 && PalmLayer.elapsed <= 10) {
                    rightError = Math.max(rightError, point.distance(PalmLayer.right));
                    draws++;
                }
                grips++;
            }
        }
        if (phase == 2 && pal && (arms.size() == 5 || arms.size() == 15 || motion.size() == 12)) {
            String label = "pose" + (arms.size() == 5 ? "1" : arms.size() == 15 ? "2" : "3");
            if (shots.add(label)) ActorViewer.capture(mc, label);
        }
        if (!has("blade." + WAIT[phase])) return false;
        boolean live = switch (phase) {
            case 0, 1, 2 -> yasha && !yamato && sheaths > 0 && luminous > 0;
            case 3 -> yamato && !yasha && sheaths > 0 && luminous == 0;
            case 4, 5 -> yasha && yamato && luminous > 0;
            // Advancement and recipe toasts can still render the item after the entity was removed.
            default -> blades == 0 && sheaths == 0 && icons == 0;
        };
        if (!live) {
            stable = 0;
            return false;
        }
        if (phase < 4 && (blades != 1 || sheaths != 1)) {
            LOG.warn("BLADE_EXTRA phase={} frame={} blades={} sheaths={}", phase, frames, blades, sheaths);
            extra++;
        }
        int needed = phase == 6 ? 250 : phase == 2 ? 35 : 18;
        if (++stable < needed) return false;
        if (!captured) {
            ActorViewer.capture(mc, SHOT[phase]);
            captured = true;
            return false;
        }
        if (!has("captured." + SHOT[phase])) return false;
        var c = BladeGeometry.counters();
        LOG.info("BLADE_SCENE phase={} frames={} icons={} relative={} extra={} blades={} sheaths={} counters={}",
                phase, frames, previousIcons, motion.size(), extra, blades, sheaths, c);
        check(extra == 0, "Duplicate held draw");
        if (MODE.equals("host")) check(c.draws() == 0 && c.fallbacks() > 0, "Host path was bypassed");
        else if (phase != 6) {
            check(c.draws() - oldDraws >= stable && c.fallbacks() == 0, "Unverified GPU draw");
            if (phase != 3) check(c.luminous() > oldGlow, "Missing luminous OBJ pass");
            if (phase == 5) {
                check(c.uploads() > oldUploads && c.releases() >= oldUploads, "Reload did not replace meshes");
                check(c.releases() > oldReleases, "Stale GPU handles");
            }
        } else check(c.live() == 0 && c.releases() == c.uploads(), "Idle geometry retained");
        if (phase == 2) {
            LOG.info("BLADE_PLAYER pal={} armPoses={} maxAngle={}", pal, arms.size(), maxArm);
            if (pal) {
                check(arms.size() >= 4 && maxArm > 0.4F, "No PAL arm motion");
                LOG.info("BLADE_GRIPS frames={} unsheathed={} leftError={} rightError={}",
                        grips, draws, leftError, rightError);
                check(grips >= 6 && draws >= 3, "Insufficient grip samples");
                check(leftError < .002F && rightError < .002F, "Held stroke lost its grip");
            }
            LOG.info("BLADE_HARDPOINTS sheathedRotations={} relativePoses={}", whole.size(), motion.size());
            check(whole.size() >= 3, "No sheathed swing");
            check(motion.size() >= 3, "Blade did not move relative to sheath");
            if (!MODE.equals("host")) check(c.animated() > oldAnimated, "No UV animation");
        }
        oldDraws = c.draws();
        oldGlow = c.luminous();
        oldUploads = c.uploads();
        oldReleases = c.releases();
        oldAnimated = c.animated();
        switch (phase) {
            case 0 -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            case 1 -> signal("blade.swing");
            case 2 -> signal("blade.swap");
            case 3 -> {
                check(!pal || !PlayerAnimationOverrider.active(mc.player), "Previous sword still drives PAL");
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                signal("blade.drop");
            }
            case 4 -> reload = mc.reloadResourcePacks();
            case 5 -> {
                check(!pal || !PlayerAnimationOverrider.active(mc.player), "PAL layer after drop");
                signal("blade.remove");
            }
            default -> {
                LOG.info("BLADE_SHADOW events={} repeated={}", shadowEvents, shadowExtra);
                check(shadowExtra == 0, "Repeated blade shadow");
                check(previousIcons != 0, "No hotbar blade");
                LOG.info("BLADE_CLIENT_PASS mode={} motion={} icons={} duplicates={}", MODE, motion.size(), previousIcons, extra);
                return true;
            }
        }
        phase++;
        frames = stable = 0;
        captured = false;
        return false;
    }
}
