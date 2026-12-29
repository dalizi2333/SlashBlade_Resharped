package mods.flammpfeil.slashblade.compat.playerAnim;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import mods.flammpfeil.slashblade.capability.slashblade.SlashBladeDataComponents;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.combo.BladePoseSpace;
import net.minecraft.world.entity.LivingEntity;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.event.BladeMotionEvent;
import mods.flammpfeil.slashblade.event.client.PlayerAnimationInitEvent;
import mods.flammpfeil.slashblade.init.DefaultResources;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionApplier;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionSettings;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.common.NeoForge;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 玩家动画覆盖器：监听 {@link BladeMotionEvent}，将 ComboState 对应的动画注入
 * PAL 的独立刀剑层，保留其他模组注册的动作。
 */
public class PlayerAnimationOverrider {
    @Nullable
    private Map<Identifier, Supplier<IAnimation>> animation = null;
    
    private static final class SingletonHolder {
        private static final PlayerAnimationOverrider instance = new PlayerAnimationOverrider();
    }
    
    public static PlayerAnimationOverrider getInstance() {
        return PlayerAnimationOverrider.SingletonHolder.instance;
    }
    
    private PlayerAnimationOverrider() {
    }
    
    public static final Identifier LAYER = SlashBlade.prefix("combo_motion");

    public void register() {
        // PAL owns these layers for the lifetime of each avatar, including remote avatars.
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, 97,
                avatar -> avatar instanceof AbstractClientPlayer player ? new Slot(player) : null);
        NeoForge.EVENT_BUS.register(this);
    }

    @Nullable
    private static Slot slot(LivingEntity entity) {
        if (entity instanceof AbstractClientPlayer player
                && PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER) instanceof Slot layer
                && layer.isActive()) return layer;
        return null;
    }

    public static boolean holdsBlade(LivingEntity entity) {
        Slot layer = slot(entity);
        return layer != null && layer.clip instanceof VmdAnimation clip && clip.heldStrike;
    }

    public static boolean active(LivingEntity entity) {
        return slot(entity) != null;
    }

    public static boolean applyBladeSpace(PoseStack pose, LivingEntity entity, BladePoseSpace space, boolean firstPerson) {
        Slot layer = slot(entity);
        if (layer == null) return false;
        // The hand path skips LivingEntityRenderer, so it never inherits the avatar root.
        if (!firstPerson && space != BladePoseSpace.PLAYER_BODY && layer.bodySampled) {
            layer.body.undo(pose);
        }
        return true;
    }

    private static final class Slot implements IAnimation {
        private final AbstractClientPlayer player;
        private final BladeBodyTransform body = new BladeBodyTransform();
        @Nullable private IAnimation clip;
        private boolean bodySampled;
        private long actionTime;

        private Slot(AbstractClientPlayer player) {
            this.player = player;
        }

        private void clear() {
            clip = null;
            bodySampled = false;
        }

        @Override
        public boolean canRemove() {
            return false;
        }

        @Override
        public boolean isActive() {
            if (clip == null || !clip.isActive()) return false;
            var held = player.getMainHandItem();
            if (!(held.getItem() instanceof ItemSlashBlade)) return false;
            var state = held.get(SlashBladeDataComponents.BLADE_RUNTIME_STATE.get());
            return state != null && actionTime == state.lastActionTime();
        }

        @Override
        public void tick(AnimationData data) {
            if (clip == null) return;
            if (isActive()) clip.tick(data);
            if (!isActive()) clear();
        }

        @Override
        public void setupAnim(AnimationData data) {
            if (isActive()) clip.setupAnim(data);
        }

        @Override
        public void get3DTransform(PlayerAnimBone bone) {
            if (!isActive()) return;
            clip.get3DTransform(bone);
            if ("body".equals(bone.name)) {
                body.capture(bone.position, bone.rotation);
                bodySampled = true;
            }
        }
    }
    
    private static final Identifier MotionLocation = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        "model/pa/player_motion.vmd");
    
    public Map<Identifier, Supplier<IAnimation>> getAnimation() {
        if (this.animation == null) {
            this.animation = this.initAnimations();
        }
        return this.animation;
    }
    
    @SubscribeEvent
    public void onBladeAnimationStart(BladeMotionEvent event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) {
            return;
        }
        
        if (!(PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER) instanceof Slot slot)) return;
        slot.clear();
        
        Supplier<IAnimation> supplier = this.getAnimation().get(event.getCombo());
        
        if (supplier != null) {
            IAnimation animation = supplier.get();
            ComboState combo = ComboStateRegistry.REGISTRY.getValue(event.getCombo());
            int lagTicks = Mth.floor(Math.max(0L, player.level().getGameTime() - event.getActionTime()));
            double priorOrigin = RootMotionApplier.getInstance().getClientVisualOriginFrame(player);
            if (animation instanceof PlayerAnimationBase base) {
                double speed = 1.0D;
                if (combo != null) {
                    speed = combo.getSpeed();
                    base.setSpeed(speed);
                    RootMotionSettings rm = combo.getRootMotion();
                    base.configureRootMotion(rm);
                    if (rm.hasActiveAxis()) {
                        double initFrame = rm.resolveStartFrame(combo.getStartFrame());
                        double maxStep = Math.max(2.5D, 2.25D * 1.5D * Math.max(0.5D, speed));
                        double fallbackOrigin = !Double.isNaN(priorOrigin)
                            && initFrame > priorOrigin + 1.0e-4D
                            ? priorOrigin
                            : initFrame;
                        // 若 RootMotionApplier 已在更早的监听顺序中更新了会话，直接读取权威会话基准帧
                        double currentOrigin = RootMotionApplier.getInstance().getClientVisualOriginFrame(player);
                        if (!Double.isNaN(currentOrigin) && Math.abs(currentOrigin - initFrame) > 1.0e-4D) {
                            fallbackOrigin = currentOrigin;
                        } else if (Double.isNaN(currentOrigin) && Math.abs(initFrame - fallbackOrigin) > maxStep * 32.0D) {
                            fallbackOrigin = initFrame;
                        }
                        base.latchVisualOriginFrame(rm.resolveVisualOriginFrame(fallbackOrigin));
                    }
                }
                base.bindEntity(player);
                base.play((double) lagTicks * speed);
                base.follow(event.getActionTime());
            }
            slot.actionTime = event.getActionTime();
            slot.clip = animation;
        }
        
    }
    
    private Map<Identifier, Supplier<IAnimation>> initAnimations() {
        Map<Identifier, Supplier<IAnimation>> map = Maps.newHashMap();
        
        map.put(ComboStateRegistry.PIERCING.getId(), () -> new VmdAnimation(DefaultResources.testPLLocation, 1, 90, false));
        map.put(ComboStateRegistry.PIERCING_JUST.getId(), () -> new VmdAnimation(DefaultResources.testPLLocation, 34, 90, false));
        
        // guard
        map.put(ComboStateRegistry.COMBO_A1_END2.getId(), () -> new VmdAnimation(MotionLocation, 21, 41, false));
        
        map.put(ComboStateRegistry.COMBO_A1.getId(), () -> new VmdAnimation(MotionLocation, 1, 41, false).withGrip());
        map.put(ComboStateRegistry.COMBO_A2.getId(), () -> new VmdAnimation(MotionLocation, 100, 151, false).withGrip());
        map.put(ComboStateRegistry.COMBO_C.getId(), () -> new VmdAnimation(MotionLocation, 400, 488, false));
        map.put(ComboStateRegistry.COMBO_A3.getId(), () -> new VmdAnimation(MotionLocation, 200, 306, false).withGrip());
        map.put(ComboStateRegistry.COMBO_A4.getId(), () -> new VmdAnimation(MotionLocation, 500, 608, false));
        
        map.put(ComboStateRegistry.COMBO_A4_EX.getId(), () -> new VmdAnimation(MotionLocation, 800, 894, false));
        map.put(ComboStateRegistry.COMBO_A5.getId(), () -> new VmdAnimation(MotionLocation, 900, 1061, false));
        
        map.put(ComboStateRegistry.COMBO_B1.getId(), () -> new VmdAnimation(MotionLocation, 700, 787, false));
        map.put(ComboStateRegistry.COMBO_B2.getId(), () -> new VmdAnimation(MotionLocation, 710, 787, false));
        map.put(ComboStateRegistry.COMBO_B3.getId(), () -> new VmdAnimation(MotionLocation, 710, 787, false));
        map.put(ComboStateRegistry.COMBO_B4.getId(), () -> new VmdAnimation(MotionLocation, 710, 787, false));
        map.put(ComboStateRegistry.COMBO_B5.getId(), () -> new VmdAnimation(MotionLocation, 710, 787, false));
        map.put(ComboStateRegistry.COMBO_B6.getId(), () -> new VmdAnimation(MotionLocation, 710, 787, false));
        map.put(ComboStateRegistry.COMBO_B7.getId(), () -> new VmdAnimation(MotionLocation, 710, 787, false));
        
        map.put(ComboStateRegistry.CIRCLE_SLASH.getId(), () -> new VmdAnimation(MotionLocation, 725, 787, false));
        
        map.put(ComboStateRegistry.AERIAL_RAVE_A1.getId(), () -> new VmdAnimation(MotionLocation, 1100, 1132, false).setBlendLegs(false));
        
        map.put(ComboStateRegistry.AERIAL_RAVE_A2.getId(), () -> new VmdAnimation(MotionLocation, 1200, 1241, false).setBlendLegs(false));
        map.put(ComboStateRegistry.AERIAL_RAVE_A3.getId(), () -> new VmdAnimation(MotionLocation, 1300, 1338, false).setBlendLegs(false));
        
        map.put(ComboStateRegistry.AERIAL_RAVE_B3.getId(), () -> new VmdAnimation(MotionLocation, 1400, 1443, false).setBlendLegs(false));
        map.put(ComboStateRegistry.AERIAL_RAVE_B4.getId(), () -> new VmdAnimation(MotionLocation, 1500, 1547, false).setBlendLegs(false));
        
        map.put(ComboStateRegistry.UPPERSLASH.getId(), () -> new VmdAnimation(MotionLocation, 1600, 1693, false));
        map.put(ComboStateRegistry.UPPERSLASH_JUMP.getId(), () -> new VmdAnimation(MotionLocation, 1700, 1717, false).setBlendLegs(false));
        
        map.put(ComboStateRegistry.AERIAL_CLEAVE.getId(), () -> new VmdAnimation(MotionLocation, 1800, 1817, false).setBlendLegs(false));
        map.put(ComboStateRegistry.AERIAL_CLEAVE_LOOP.getId(), () -> new VmdAnimation(MotionLocation, 1812, 1817, true).setBlendLegs(false));
        map.put(ComboStateRegistry.AERIAL_CLEAVE_LANDING.getId(), () -> new VmdAnimation(MotionLocation, 1816, 1886, false));
        
        map.put(ComboStateRegistry.RAPID_SLASH.getId(), () -> new VmdAnimation(MotionLocation, 2000, 2073, false).setBlendLegs(false));
        map.put(ComboStateRegistry.RAPID_SLASH_QUICK.getId(), () -> new VmdAnimation(MotionLocation, 2000, 2073, false).setBlendLegs(false));
        map.put(ComboStateRegistry.RISING_STAR.getId(), () -> new VmdAnimation(MotionLocation, 2100, 2147, false).setBlendLegs(false));
        
        map.put(ComboStateRegistry.JUDGEMENT_CUT.getId(), () -> new VmdAnimation(MotionLocation, 1900, 1963, false).setBlendLegs(false));
        Supplier<IAnimation> defaultSlashAir = () -> new VmdAnimation(MotionLocation, 1923, 1928, false).setBlendLegs(false);
        Supplier<IAnimation> defaultSheathAir = () -> new VmdAnimation(MotionLocation, 1928, 1963, false).setBlendLegs(false);
        map.put(ComboStateRegistry.JUDGEMENT_CUT_SLASH_AIR.getId(), defaultSlashAir);
        map.put(ComboStateRegistry.JUDGEMENT_CUT_SHEATH_AIR.getId(), defaultSheathAir);
        map.put(ComboStateRegistry.JUDGEMENT_CUT_SLASH_JUST.getId(), () -> new VmdAnimation(MotionLocation, 1923, 1963, false).setBlendLegs(false));
        
        map.put(ComboStateRegistry.VOID_SLASH.getId(), () -> new VmdAnimation(MotionLocation, 2200, 2299, false).setBlendLegs(false));
        
        map.put(ComboStateRegistry.SAKURA_END_LEFT.getId(), () -> new VmdAnimation(MotionLocation, 1816, 1859, false).setBlendLegs(false));
        map.put(ComboStateRegistry.SAKURA_END_RIGHT.getId(), () -> new VmdAnimation(MotionLocation, 204, 314, false).setBlendLegs(false));
        map.put(ComboStateRegistry.SAKURA_END_LEFT_AIR.getId(), () -> new VmdAnimation(MotionLocation, 1300, 1328, false).setBlendLegs(false));
        map.put(ComboStateRegistry.SAKURA_END_RIGHT_AIR.getId(), () -> new VmdAnimation(MotionLocation, 1200, 1241, false).setBlendLegs(false));
        map.put(ComboStateRegistry.DRIVE_HORIZONTAL.getId(), () -> new VmdAnimation(MotionLocation, 400, 488, false));
        map.put(ComboStateRegistry.DRIVE_VERTICAL.getId(), () -> new VmdAnimation(MotionLocation, 1600, 1693, false));
        map.put(ComboStateRegistry.WAVE_EDGE_VERTICAL.getId(), () -> new VmdAnimation(MotionLocation, 1600, 1693, false));
        map.put(ComboStateRegistry.JUDGEMENT_CUT_END.getId(), () -> new VmdAnimation(MotionLocation, 1923, 1963, false));
        
        ModLoader.postEvent(new PlayerAnimationInitEvent(map));
        // 旧扩展可能只覆写 AIR 的整段动画；仅撤下未被扩展显式覆写的默认收招。
        if (map.get(ComboStateRegistry.JUDGEMENT_CUT_SLASH_AIR.getId()) != defaultSlashAir
            && map.get(ComboStateRegistry.JUDGEMENT_CUT_SHEATH_AIR.getId()) == defaultSheathAir) {
            map.remove(ComboStateRegistry.JUDGEMENT_CUT_SHEATH_AIR.getId());
        }
        return map;
    }
    
}
