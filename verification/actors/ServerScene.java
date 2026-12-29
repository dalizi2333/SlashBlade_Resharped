package dev.engine_room.flywheel.actorcheck;

import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.entity.BladeItemEntity;
import mods.flammpfeil.slashblade.entity.BladeStandEntity;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionManager;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static dev.engine_room.flywheel.actorcheck.Control.*;

/** Packaged-server fixture. No client classes, bundled models or game-test hooks in the production mod. */
final class ServerScene {
    private int tick, phase, began;
    private int ground;
    private BladeStandEntity stand;
    private BladeItemEntity dropped;
    private String first;
    private final RootScene rootScene = new RootScene();

    private static ItemStack blade(ServerLevel level, String name) {
        var def = SlashBlade.getSlashBladeDefinitionRegistry(level).getValue(SlashBlade.prefix(name));
        check(def != null, "Missing blade " + name);
        ItemStack result = def.getBlade(level.registryAccess());
        check(BladeStateAccess.of(result).isPresent(), "Missing blade component " + name);
        return result;
    }

    private static void recipes(ServerLevel level) {
        var recipes = level.getServer().getRecipeManager();
        var loaded = recipes.getRecipes().stream()
                .filter(h -> h.id().identifier().getNamespace().equals("slashblade")).count();
        check(loaded == 36, "Recipe count " + loaded + " / 36");
        var small = SlashBladeItems.PROUDSOUL_TINY.get().getDefaultInstance();
        var input = CraftingInput.of(2, 2, List.of(small, small.copy(), small.copy(), small.copy()));
        var soul = recipes.getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow().value().assemble(input);
        check(soul.is(SlashBladeItems.PROUDSOUL.get()), "Proud Soul assembly");
        var rack = CraftingInput.of(2, 1, List.of(small.copy(), new ItemStack(Items.OAK_FENCE)));
        var result = recipes.getRecipeFor(RecipeType.CRAFTING, rack, level).orElseThrow().value().assemble(rack);
        check(result.is(SlashBladeItems.BLADESTAND_1.get()), "Stand assembly");
        var rust = blade(level, "agito_rust");
        var material = CraftingInput.of(3, 3, List.of(ItemStack.EMPTY, soul, ItemStack.EMPTY,
                soul.copy(), rust, soul.copy(), ItemStack.EMPTY, soul.copy(), ItemStack.EMPTY));
        var key = ResourceKey.create(Registries.RECIPE, SlashBlade.prefix("agito"));
        var recipe = recipes.byKey(key).orElseThrow();
        var craft = (net.minecraft.world.item.crafting.CraftingRecipe) recipe.value();
        check(!craft.matches(material, level), "Agito accepted without required kills");
        BladeStateAccess.of(rust).orElseThrow().setKillCount(101);
        check(craft.matches(material, level), "Agito rejected after threshold");
        var upgraded = BladeStateAccess.of(craft.assemble(material)).orElseThrow();
        check(upgraded.getKillCount() >= 101, "Lost kill count");
        LOG.info("BLADE_RECIPES registered={} soul=true rack=true upgraded={} kills={}",
                loaded, upgraded.getModel(), upgraded.getKillCount());
    }

    private static void root() {
        var manager = RootMotionManager.getInstance();
        var settings = RootMotionSettings.full3D().build();
        var track = manager.getTrack(settings);
        check(!track.isEmpty(), "Missing server-side body VMD");
        double peak = 0;
        int highest = 0;
        for (int i = 0; i < track.getMaxVmdFrame(); i++) {
            Vec3 delta = track.sampleLocalBlockDelta(i, i + 1, settings);
            check(Double.isFinite(delta.length()), "Invalid root motion");
            if (delta.length() > peak) {
                highest = i;
                peak = delta.length();
            }
        }
        LOG.info("BLADE_ROOT maxFrame={} peak={} frame={}", track.getMaxVmdFrame(), peak, highest);
    }

    private String attack(ServerPlayer player) {
        var item = player.getMainHandItem();
        var state = BladeStateAccess.of(item).orElseThrow();
        check(item.use(player.level(), player, InteractionHand.MAIN_HAND).consumesAction(), "Attack rejected");
        var id = state.getComboSeq();
        player.stopUsingItem();
        LOG.info("BLADE_ACTION tick={} combo={} damage={}", tick, id, state.getDamage());
        check(!ComboStateRegistry.NONE.getId().equals(id), "No active combo");
        return id.toString();
    }

    void tick(ServerPlayer player) {
        if (++tick < 15) return;
        var level = player.level();
        check(tick < 2500, "Stuck in phase " + phase);
        if (phase == 0) {
            ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
            check(player.teleportTo(level, .5, ground, .5, Set.of(), 0, 12, true), "Teleport failed");
            player.setInvulnerable(true);
            recipes(level);
            root();
            player.setItemInHand(InteractionHand.MAIN_HAND, blade(level, "yasha"));
            signal("blade.ready");
            phase++;
        } else if (phase == 1 && has("blade.swing")) {
            first = attack(player);
            began = tick;
            phase++;
        } else if (phase == 2 && tick - began == 5) {
            check(first.equals(ComboStateRegistry.COMBO_A1.getId().toString()), "Wrong opener");
            check(attack(player).equals(ComboStateRegistry.COMBO_A2.getId().toString()), "A2 missed");
        } else if (phase == 2 && tick - began == 10) {
            check(attack(player).equals(ComboStateRegistry.COMBO_A3.getId().toString()), "A3 missed");
            signal("blade.swung");
            phase++;
        } else if (phase == 3 && has("blade.swap")) {
            player.setItemInHand(InteractionHand.MAIN_HAND, blade(level, "yamato"));
            signal("blade.changed");
            phase++;
        } else if (phase == 4 && has("blade.drop")) {
            var item = new ItemEntity(level, 1.4, ground + .2, 3.2, player.getMainHandItem().copy());
            item.setDeltaMovement(Vec3.ZERO);
            item.setNeverPickUp();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            check(level.addFreshEntity(item), "Drop failed");
            stand = BladeStandEntity.createInstanceFromPos(level, new BlockPos(-1, ground, 3),
                    Direction.UP, SlashBladeItems.BLADESTAND_1.get());
            stand.setItem(blade(level, "yasha"), false);
            check(level.addFreshEntity(stand), "Stand failed");
            began = tick;
            phase++;
        } else if (phase == 5 && tick - began >= 5) {
            var items = level.getEntitiesOfClass(BladeItemEntity.class, player.getBoundingBox().inflate(8));
            check(items.size() == 1, "Dropped blades: " + items.size());
            dropped = items.getFirst();
            check(stand.isAlive() && !stand.getItem().isEmpty(), "Lost stand");
            signal("blade.floor");
            phase++;
        } else if (phase == 6 && has("blade.remove")) {
            check(dropped.isAlive() && stand.isAlive(), "Entities lost during reload");
            dropped.discard();
            stand.discard();
            rootScene.start(level, ground, blade(level, "yasha"));
            began = tick;
            phase++;
        } else if (phase == 7 && tick - began >= 20) {
            rootScene.verify();
            signal("blade.empty");
            phase++;
        }
    }

    void verify() {
        check(phase == 8, "Incomplete server scene");
        LOG.info("BLADE_SERVER_PASS phase={}", phase);
    }
}
