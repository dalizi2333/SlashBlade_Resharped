package dev.engine_room.flywheel.actorcheck;

import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.event.RootMotionEvent;
import mods.flammpfeil.slashblade.init.DefaultResources;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionSettings;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.HashSet;

import static dev.engine_room.flywheel.actorcheck.Control.*;

/** Opt into the upstream root track for a test combo. No production combo is redefined. */
public final class RootScene {
    private static final Identifier MOVE = Identifier.fromNamespaceAndPath("aic_actor_check", "blade_move");

    @EventBusSubscriber(modid = "aic_actor_check")
    public static final class RegisterCombo {
        @SubscribeEvent
        public static void register(RegisterEvent e) {
            e.register(ComboState.REGISTRY_KEY, MOVE, () -> ComboState.Builder.newInstance()
                    .startAndEnd(1, 25).timeout(2000).motionLoc(DefaultResources.ExMotionLocation)
                    .rootMotion(RootMotionSettings.full3D().frameRange(1395, 1419).build()).build());
        }
    }

    private final HashSet<Long> applied = new HashSet<>();
    private Mob moving, control;
    private Vec3 start, fixed;
    private Vec3 sum = Vec3.ZERO;
    private double peak;

    private Mob spawn(ServerLevel world, int x, int y, ItemStack stack) {
        Mob mob = EntityType.VILLAGER.create(world, EntitySpawnReason.COMMAND);
        check(mob != null, "Root actor missing");
        mob.setNoAi(true);
        mob.setNoGravity(true);
        mob.setPersistenceRequired();
        mob.snapTo(x + .5, y + 6, -5, 90, 0);
        mob.setItemInHand(InteractionHand.MAIN_HAND, stack);
        check(world.addFreshEntity(mob), "Root actor spawn failed");
        return mob;
    }

    void start(ServerLevel world, int y, ItemStack blade) {
        moving = spawn(world, -3, y, blade);
        control = spawn(world, 3, y, blade.copy());
        start = moving.position();
        fixed = control.position();
        NeoForge.EVENT_BUS.register(this);
        BladeStateAccess.of(blade).orElseThrow().updateComboSeq(moving, MOVE);
    }

    @SubscribeEvent
    public void apply(RootMotionEvent e) {
        check(e.getEntity() != control, "Stationary actor received root movement");
        if (e.getEntity() != moving) return;
        check(MOVE.equals(e.getComboId()), "Unexpected root motion");
        check(applied.add(moving.level().getGameTime()), "Duplicate root tick");
        sum = sum.add(e.getWorldDelta());
        peak = Math.max(peak, sum.length());
    }

    void verify() {
        check(moving.isAlive() && control.isAlive(), "Root motion actor lost");
        var observed = moving.position().subtract(start);
        var error = observed.subtract(sum).length();
        var drift = control.position().distanceTo(fixed);
        LOG.info("BLADE_ROOT_ACTOR events={} peak={} cumulative={} error={} controlDrift={}",
                applied.size(), peak, observed.length(), error, drift);
        check(applied.size() >= 3 && peak > .05, "Root track not applied");
        check(error < 1e-4 && drift < 1e-5, "Root displacement mismatch");
        moving.discard();
        control.discard();
        NeoForge.EVENT_BUS.unregister(this);
    }
}
