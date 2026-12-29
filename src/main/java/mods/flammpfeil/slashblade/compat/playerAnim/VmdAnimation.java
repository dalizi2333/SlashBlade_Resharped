package mods.flammpfeil.slashblade.compat.playerAnim;

import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import org.joml.Quaternionf;
import jp.nyatla.nymmd.MmdException;
import jp.nyatla.nymmd.MmdMotionPlayerGL2;
import jp.nyatla.nymmd.MmdPmdModelMc;
import jp.nyatla.nymmd.MmdVmdMotionMc;
import jp.nyatla.nymmd.core.PmdBone;
import jp.nyatla.nymmd.types.MmdVector3;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.client.renderer.model.BladeMotionManager;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionApplier;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionManager;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionSettings;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionTrack;
import mods.flammpfeil.slashblade.util.TimeValueHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class VmdAnimation extends PlayerAnimationBase {
    private static final String[] PARTS = {"body", "torso", "head", "left_arm", "right_arm", "left_leg", "right_leg"};

    // Render-thread PMD scratch. No actor retains references into this mutable pose.
    @Nullable private static MmdMotionPlayerGL2 scratch;
    private static boolean attempted;
    private static int generation;

    public static void reload() {
        scratch = null;
        attempted = false;
        generation++;
    }

    @Nullable
    private static MmdMotionPlayerGL2 rig() {
        if (!attempted) {
            attempted = true;
            try {
                MmdMotionPlayerGL2 player = new MmdMotionPlayerGL2();
                player.setPmd(new MmdPmdModelMc(SlashBlade.prefix("model/pa/alex.pmd")));
                scratch = player;
            } catch (IOException | MmdException e) {
                SlashBlade.LOGGER.warn("Cannot load PAL player rig", e);
            }
        }
        return scratch;
    }

    private static final class Sample {
        final Vector3f position = new Vector3f();
        final Vector3f rotation = new Vector3f();
        final String name;
        boolean present;

        Sample(String part) {
            this.name = part.replace('_', ' ');
        }
    }

    private final Map<String, Sample> samples = new HashMap<>();
    private final Quaterniond rotation = new Quaterniond();
    private final Quaternionf pivot = new Quaternionf();
    private final Vector3d angles = new Vector3d();
    private int sampledGeneration = -1;
    boolean heldStrike;

    VmdAnimation withGrip() {
        heldStrike = true;
        return this;
    }


    private final Vector3d rmBaseBuf = new Vector3d();
    private final Vector3d rmPrevBuf = new Vector3d();
    private final Vector3d rmCurrBuf = new Vector3d();
    private final Vector3d rmOutBuf = new Vector3d();
    private final Vector3d rmWindowBuf = new Vector3d();

    public VmdAnimation(Identifier loc, double start, double end, boolean loop) {
        super(loc, start, end, loop);
        for (String part : PARTS) samples.put(part, new Sample(part));
    }

    @Override
    public VmdAnimation getClone() {
        return (VmdAnimation) super.getClone();
    }

    @Override
    protected VmdAnimation createClone() {
        VmdAnimation copy = new VmdAnimation(this.loc, this.start, this.end, this.loop);
        copy.heldStrike = heldStrike;
        return copy;
    }

    @Override
    public void get3DTransform(PlayerAnimBone bone) {
        if (sampledGeneration != generation) return;
        Sample value = samples.get(bone.name);
        if (value == null || !value.present) return;
        boolean blend = switch (bone.name) {
            case "left_arm", "right_arm" -> blendArms;
            case "left_leg", "right_leg" -> blendLegs;
            case "head" -> blendHead;
            case "torso" -> blendTorso;
            default -> true;
        };
        if (blend) {
            bone.position.add(value.position);
            bone.rotation.add(value.rotation);
        } else {
            // PAL restores the original ModelPart pivot after sampling.
            bone.position.set(value.position);
            bone.rotation.set(value.rotation);
        }
    }


    /**
     * 计算当前渲染子帧下已被 {@link RootMotionApplier} 提取到实体世界坐标 {@code lerp(pt, xo, x)} 中的
     * VMD {@code body} 位移量，供渲染层精确抵消，保证跨子状态切换与任意子帧零跳变。
     *
     * @param tickDelta 渲染子帧插值因子 [0, 1]（未乘倍速）
     * @param dest      写入要从 {@code bone.m_vec3Position} 中减去的 VMD 位移
     * @return 若存在需抵消的根骨骼位移则返回 {@code true}
     */
    protected boolean computeExtractedRootMotionVmd(float tickDelta, Vector3d dest) {
        RootMotionSettings rm = this.rootMotionSettings;
        if (!rm.hasActiveAxis()) {
            return false;
        }
        Identifier trackLoc = rm.motionLoc() != null ? rm.motionLoc() : this.loc;
        RootMotionTrack track = RootMotionManager.getInstance().getTrack(trackLoc, rm.boneName());
        if (track.isEmpty()) {
            return false;
        }

        double pt = Mth.clamp(tickDelta, 0.0F, 1.0F);
        LivingEntity bound = this.getBoundEntity();
        if (bound != null && RootMotionApplier.getInstance().getClientSampledFrameWindow(bound, this.rmWindowBuf)) {
            double originFrame = this.rmWindowBuf.x;
            double prevFrame = this.rmWindowBuf.y;
            double currFrame = this.rmWindowBuf.z;
            this.latchedVisualOriginFrame = originFrame;
            if (this.loop && currFrame < prevFrame) {
                track.sampleVmdPosition(originFrame, this.rmBaseBuf);
                track.sampleVmdPosition(currFrame, this.rmCurrBuf);
                this.rmCurrBuf.sub(this.rmBaseBuf, dest);
            } else {
                track.sampleVmdPosition(originFrame, this.rmBaseBuf);
                track.sampleVmdPosition(prevFrame, this.rmPrevBuf);
                track.sampleVmdPosition(currFrame, this.rmCurrBuf);
                this.rmPrevBuf.sub(this.rmBaseBuf);
                this.rmCurrBuf.sub(this.rmBaseBuf);
                this.rmPrevBuf.lerp(this.rmCurrBuf, pt, dest);
            }
        } else {
            double startFrame = rm.resolveStartFrame(this.start);
            double originFrame = !Double.isNaN(this.latchedVisualOriginFrame)
                ? this.latchedVisualOriginFrame
                : rm.resolveVisualOriginFrame(startFrame);
            double endFrame = rm.resolveEndFrame(this.end);
            double clipSpanFrames = Math.abs(endFrame - startFrame);
            double currAnimTicks = Math.max(0.0D, this.currentTick);
            double prevAnimTicks = Math.max(0.0D, currAnimTicks - this.speed);
            computeInterpolatedExtractedBodyVmd(
                track,
                originFrame,
                startFrame,
                clipSpanFrames,
                this.loop,
                prevAnimTicks,
                currAnimTicks,
                pt,
                this.rmBaseBuf,
                this.rmPrevBuf,
                this.rmCurrBuf,
                dest
            );
        }

        dest.set(
            rm.applyX() ? dest.x : 0.0D,
            rm.applyY() ? dest.y : 0.0D,
            rm.applyZ() ? dest.z : 0.0D
        );
        return true;
    }

    /**
     * 计算当前渲染子帧下实体物理线性插值 {@code lerp(partialTicks, prevTick, currTick)} 对应的已提取 VMD 位移。
     */
    public static void computeInterpolatedExtractedBodyVmd(
        RootMotionTrack track,
        double startFrame,
        double clipSpanFrames,
        boolean loop,
        double prevAnimTicks,
        double currAnimTicks,
        double partialTicks,
        Vector3d baseScratch,
        Vector3d prevScratch,
        Vector3d currScratch,
        Vector3d dest
    ) {
        computeInterpolatedExtractedBodyVmd(
            track,
            startFrame,
            startFrame,
            clipSpanFrames,
            loop,
            prevAnimTicks,
            currAnimTicks,
            partialTicks,
            baseScratch,
            prevScratch,
            currScratch,
            dest
        );
    }

    /**
     * 计算指定视觉基准帧 {@code originFrame} 下当前渲染子帧对应的已提取 VMD 位移。
     */
    public static void computeInterpolatedExtractedBodyVmd(
        RootMotionTrack track,
        double originFrame,
        double startFrame,
        double clipSpanFrames,
        boolean loop,
        double prevAnimTicks,
        double currAnimTicks,
        double partialTicks,
        Vector3d baseScratch,
        Vector3d prevScratch,
        Vector3d currScratch,
        Vector3d dest
    ) {
        track.sampleVmdPosition(originFrame, baseScratch);
        double prevFrame = RootMotionApplier.resolveSampleFrame(
            startFrame,
            clipSpanFrames,
            track.getMaxVmdFrame(),
            prevAnimTicks,
            loop
        );
        double currFrame = RootMotionApplier.resolveSampleFrame(
            startFrame,
            clipSpanFrames,
            track.getMaxVmdFrame(),
            currAnimTicks,
            loop
        );
        if (loop && currFrame < prevFrame) {
            track.sampleVmdPosition(currFrame, currScratch);
            currScratch.sub(baseScratch, dest);
            return;
        }
        track.sampleVmdPosition(prevFrame, prevScratch);
        track.sampleVmdPosition(currFrame, currScratch);
        prevScratch.sub(baseScratch);
        currScratch.sub(baseScratch);
        prevScratch.lerp(currScratch, Mth.clamp(partialTicks, 0.0D, 1.0D), dest);
    }

    @Override
    protected void updateAnimation(float tickDelta) {
        sampledGeneration = -1;
        MmdMotionPlayerGL2 player = rig();
        MmdVmdMotionMc motion = BladeMotionManager.getInstance().getMotion(this.loc);
        if (player == null || motion == null) return;
        double elapsed = currentTick + tickDelta * speed;
        if (span > 0) elapsed = loop ? elapsed % span : Math.min(span, elapsed);
        double time = TimeValueHelper.getMSecFromFrames((float) start)
                + TimeValueHelper.getMSecFromTicks((float) elapsed);
        try {
            player.setVmd(motion);
            player.updateMotionBonesOnly((float) Math.min(time, TimeValueHelper.getMSecFromFrames(motion.getMaxFrame())));
        } catch (MmdException e) {
            SlashBlade.LOGGER.warn("Cannot sample PAL motion {}", loc, e);
            stop();
            return;
        }
        for (String part : PARTS) {
            Sample value = samples.get(part);
            PmdBone bone = player.getBoneByName(value.name);
            value.present = bone != null;
            if (bone == null) continue;
            rotation.set(bone.m_vec4Rotate.x, bone.m_vec4Rotate.y, bone.m_vec4Rotate.z, bone.m_vec4Rotate.w)
                    .normalize().getEulerAnglesZYX(angles);
            value.rotation.set((float) -angles.x, (float) angles.y, (float) -angles.z);
            MmdVector3 pos = bone.m_vec3Position;
            if ("body".equals(part)) {
                if (!computeExtractedRootMotionVmd(tickDelta, rmOutBuf)) rmOutBuf.zero();
                var bind = bone.m_matInvTransform;
                BladeBodyTransform.toBodyPixels(value.position, value.rotation, pivot,
                        pos.x - rmOutBuf.x, pos.y - rmOutBuf.y, pos.z - rmOutBuf.z,
                        -bind.m30, -bind.m31, -bind.m32);
            } else {
                value.position.set(pos.x, pos.y, pos.z).mul(2);
            }
        }
        sampledGeneration = generation;
    }
}
