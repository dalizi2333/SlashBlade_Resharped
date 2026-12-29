package mods.flammpfeil.slashblade.entity;

import net.minecraft.world.level.storage.ValueOutput;

import net.minecraft.world.level.storage.ValueInput;

import com.google.common.collect.Lists;
import com.mojang.math.Axis;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.concentrationrank.IConcentrationRank;
import mods.flammpfeil.slashblade.event.handler.FallHandler;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.EnumSetConverter;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class EntitySlashEffect extends Projectile implements IShootable {
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData
        .defineId(EntitySlashEffect.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLAGS = SynchedEntityData
        .defineId(EntitySlashEffect.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RANK = SynchedEntityData.defineId(EntitySlashEffect.class,
        EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROTATION_OFFSET = SynchedEntityData
        .defineId(EntitySlashEffect.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROTATION_ROLL = SynchedEntityData
        .defineId(EntitySlashEffect.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BASESIZE = SynchedEntityData.defineId(EntitySlashEffect.class,
        EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> MODEL_LOCATION = SynchedEntityData.defineId(
        EntitySlashEffect.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> TEXTURE_LOCATION = SynchedEntityData.defineId(
        EntitySlashEffect.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> RENDER_CONSUMER_ID = SynchedEntityData.defineId(
        EntitySlashEffect.class, EntityDataSerializers.STRING);
    
    public static final Identifier SLASH_BASE_SIZE_ATTRIBUTE_ID = SlashBlade.prefix("slash_base_size");
    
    public static final Identifier DEFAULT_MODEL_LOCATION = SlashBlade.prefix("model/util/slash.obj");
    public static final Identifier DEFAULT_TEXTURE_LOCATION = SlashBlade.prefix("model/util/slash.png");
    public static final Identifier DEFAULT_RENDER_CONSUMER_ID = SlashBlade.prefix("default");
    
    private int lifetime = 10;
    private KnockBacks action = KnockBacks.cancel;
    
    private double damage = 1.0D;
    
    private boolean cycleHit = false;
    
    @Nullable
    private DamageSource damageSource;
    
    private final List<Entity> alreadyHits = Lists.newArrayList();
    
    public KnockBacks getKnockBack() {
        return action;
    }
    
    public void setKnockBack(KnockBacks action) {
        this.action = action;
    }
    
    public void setKnockBackOrdinal(int ordinal) {
        if (0 <= ordinal && ordinal < KnockBacks.values().length) {
            this.action = KnockBacks.values()[ordinal];
        } else {
            this.action = KnockBacks.cancel;
        }
    }
    
    public boolean doCycleHit() {
        return cycleHit;
    }
    
    public void setCycleHit(boolean cycleHit) {
        this.cycleHit = cycleHit;
    }
    
    private final SoundEvent livingEntitySound = SoundEvents.WITHER_HURT;
    
    protected SoundEvent getHitEntitySound() {
        return this.livingEntitySound;
    }
    
    public EntitySlashEffect(EntityType<? extends Projectile> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
        this.setNoGravity(true);
    }
    
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COLOR, 0x3333FF);
        builder.define(FLAGS, 0);
        builder.define(RANK, 0.0f);
        
        builder.define(ROTATION_OFFSET, 0.0f);
        builder.define(ROTATION_ROLL, 0.0f);
        builder.define(BASESIZE, 1.0f);
        builder.define(MODEL_LOCATION, DEFAULT_MODEL_LOCATION.toString());
        builder.define(TEXTURE_LOCATION, DEFAULT_TEXTURE_LOCATION.toString());
        builder.define(RENDER_CONSUMER_ID, DEFAULT_RENDER_CONSUMER_ID.toString());
    }
    
    @Override
    protected void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        
        compound.putInt("Color", this.getColor());
        compound.putDouble("damage", this.damage);
        compound.putBoolean("crit", this.getIsCritical());
        compound.putBoolean("clip", this.isNoClip());
        compound.putFloat("Rank", this.getRank());
        compound.putInt("Lifetime", this.getLifetime());
        compound.putFloat("RotationOffset", this.getRotationOffset());
        compound.putFloat("RotationRoll", this.getRotationRoll());
        compound.putFloat("BaseSize", this.getBaseSize());
        compound.putInt("Knockback", this.getKnockBack().ordinal());
        compound.putString("ModelLocation", this.getModelLocation().toString());
        compound.putString("TextureLocation", this.getTextureLocation().toString());
        compound.putString("RenderConsumerId", this.getRenderConsumerId().toString());
    }
    
    @Override
    protected void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        
        this.setColor(compound.getIntOr("Color", this.getColor()));
        this.damage = compound.getDoubleOr("damage", this.damage);
        this.setIsCritical(compound.getBooleanOr("crit", this.getIsCritical()));
        this.setNoClip(compound.getBooleanOr("clip", this.isNoClip()));
        this.setRank(compound.getFloatOr("Rank", this.getRank()));
        this.setLifetime(compound.getIntOr("Lifetime", this.getLifetime()));
        this.setRotationOffset(compound.getFloatOr("RotationOffset", this.getRotationOffset()));
        this.setRotationRoll(compound.getFloatOr("RotationRoll", this.getRotationRoll()));
        this.setBaseSize(compound.getFloatOr("BaseSize", this.getBaseSize()));
        this.setKnockBackOrdinal(compound.getIntOr("Knockback", this.getKnockBack().ordinal()));
        if (compound.getString("ModelLocation").isPresent()) {
            Identifier loc = Identifier.tryParse(compound.getStringOr("ModelLocation", ""));
            if (loc != null) {
                this.setModelLocation(loc);
            }
        }
        if (compound.getString("TextureLocation").isPresent()) {
            Identifier loc = Identifier.tryParse(compound.getStringOr("TextureLocation", ""));
            if (loc != null) {
                this.setTextureLocation(loc);
            }
        }
        if (compound.getString("RenderConsumerId").isPresent()) {
            Identifier loc = Identifier.tryParse(compound.getStringOr("RenderConsumerId", ""));
            if (loc != null) {
                this.setRenderConsumerId(loc);
            }
        }
    }
    
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return super.getAddEntityPacket(entity);
    }
    
    public boolean isWave() {
        return false;
    }
    
    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        if (!this.isWave()) {
            this.setDeltaMovement(0, 0, 0);
        }
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double d0 = this.getBoundingBox().getSize() * 10.0D;
        if (Double.isNaN(d0)) {
            d0 = 1.0D;
        }
        
        d0 = d0 * 64.0D * getViewScale();
        return distance < d0 * d0;
    }
    
    @Override
    public void lerpMotion(net.minecraft.world.phys.Vec3 motion) {
        this.setDeltaMovement(0, 0, 0);
    }
    
    enum FlagsState {
        Critical, NoClip, Mute, Indirect,
    }
    
    EnumSet<FlagsState> flags = EnumSet.noneOf(FlagsState.class);
    int intFlags = 0;
    
    private void setFlags(FlagsState value) {
        this.flags.add(value);
        refreshFlags();
    }
    
    private void removeFlags(FlagsState value) {
        this.flags.remove(value);
        refreshFlags();
    }
    
    private void refreshFlags() {
        if (this.level().isClientSide()) {
            int newValue = this.entityData.get(FLAGS);
            if (intFlags != newValue) {
                intFlags = newValue;
                flags = EnumSetConverter.convertToEnumSet(FlagsState.class, intFlags);
            }
        } else {
            int newValue = EnumSetConverter.convertToInt(this.flags);
            if (this.intFlags != newValue) {
                this.entityData.set(FLAGS, newValue);
                this.intFlags = newValue;
            }
        }
    }
    
    public void setIndirect(boolean value) {
        if (value) {
            setFlags(FlagsState.Indirect);
        } else {
            removeFlags(FlagsState.Indirect);
        }
    }
    
    public boolean getIndirect() {
        refreshFlags();
        return flags.contains(FlagsState.Indirect);
    }
    
    public void setMute(boolean value) {
        if (value) {
            setFlags(FlagsState.Mute);
        } else {
            removeFlags(FlagsState.Mute);
        }
    }
    
    public boolean getMute() {
        refreshFlags();
        return flags.contains(FlagsState.Mute);
    }
    
    public void setIsCritical(boolean value) {
        if (value) {
            setFlags(FlagsState.Critical);
        } else {
            removeFlags(FlagsState.Critical);
        }
    }
    
    public boolean getIsCritical() {
        refreshFlags();
        return flags.contains(FlagsState.Critical);
    }
    
    public void setNoClip(boolean value) {
        this.noPhysics = value;
        if (value) {
            setFlags(FlagsState.NoClip);
        } else {
            removeFlags(FlagsState.NoClip);
        }
    }
    
    // disallowedHitBlock
    public boolean isNoClip() {
        if (!this.level().isClientSide()) {
            return this.noPhysics;
        } else {
            refreshFlags();
            return flags.contains(FlagsState.NoClip);
        }
    }
    
    public SoundEvent getSlashSound() {
        return SoundEvents.TRIDENT_THROW.value();
    }
    
    @Override
    public void tick() {
        super.tick();
        
        if (tickCount == 2) {
            
            if (!getMute()) {
                this.playSound(this.getSlashSound(), 0.80F, 0.625F + 0.1f * this.random.nextFloat());
            } else {
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.5F, 0.4F / (this.random.nextFloat() * 0.4F + 0.8F));
            }
            
            if (getIsCritical()) {
                this.playSound(getHitEntitySound(), 0.2F, 0.4F + 0.25f * this.random.nextFloat());
            }
        }
        
        float baseSize = this.getBaseSize();
        
        if (tickCount % 2 == 0 || tickCount < 5) {
            Vec3 start = this.position();
            Vector4f normal = new Vector4f(1, 0, 0, 1);
            Vector4f dir = new Vector4f(0, 0, 1, 1);
            
            float progress = this.tickCount / (float) lifetime;
            
            Axis.YP.rotationDegrees(60 + this.getRotationOffset() - 200.0F * progress).transform(normal);
            Axis.ZP.rotationDegrees(this.getRotationRoll()).transform(normal);
            Axis.XP.rotationDegrees(this.getXRot()).transform(normal);
            Axis.YP.rotationDegrees(-this.getYRot()).transform(normal);
            
            Axis.YP.rotationDegrees(60 + this.getRotationOffset() - 200.0F * progress).transform(dir);
            Axis.ZP.rotationDegrees(this.getRotationRoll()).transform(dir);
            Axis.XP.rotationDegrees(this.getXRot()).transform(dir);
            Axis.YP.rotationDegrees(-this.getYRot()).transform(dir);
            
            Vec3 normal3d = new Vec3(normal.x(), normal.y(), normal.z());
            
            BlockHitResult rayResult = this.level().clip(new ClipContext(start.add(normal3d.scale(1.5)),
                start.add(normal3d.scale(3)), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
            
            if (getShooter() != null && !getShooter().isInWaterOrRain()
                && rayResult.getType() == HitResult.Type.BLOCK) {
                FallHandler.spawnLandingParticle(this, rayResult.getLocation(), normal3d, 3);
            }
            
            IConcentrationRank.ConcentrationRanks rank = getRankCode();
            if (rank != null && IConcentrationRank.ConcentrationRanks.S.level < rank.level) {
                Vec3 vec3 = start.add(normal3d.scale(baseSize * 2.5));
                this.level().addParticle(ParticleTypes.CRIT, vec3.x(), vec3.y(), vec3.z(), dir.x() + normal.x(),
                    dir.y() + normal.y(), dir.z() + normal.z());
                float randScale = random.nextFloat() + 0.5f;
                vec3 = vec3.add(dir.x() * randScale, dir.y() * randScale, dir.z() * randScale);
                this.level().addParticle(ParticleTypes.CRIT, vec3.x(), vec3.y(), vec3.z(), dir.x() + normal.x(),
                    dir.y() + normal.y(), dir.z() + normal.z());
            }
        }
        
        if (this.getShooter() != null) {
            // no cyclehit
            if (this.tickCount % 2 == 0) {
                boolean forceHit = true;
                
                // todo: isCritical = hp direct attack & magic damage & melee damage & armor
                // piercing & event override force hit
                
                // this::onHitEntity ro KnockBackHandler::setCancel
                List<Entity> hits;
                if (!getIndirect() && getShooter() instanceof LivingEntity shooter) {
                    float ratio = (float) damage * (getIsCritical() ? 1.1f : 1.0f);
                    // Apply baseSize
                    AttributeInstance instance = baseSize != 1 ? shooter.getAttribute(Attributes.ENTITY_INTERACTION_RANGE) : null;
                    if (instance != null) {
                        AttributeModifier modifier = new AttributeModifier(SLASH_BASE_SIZE_ATTRIBUTE_ID, baseSize, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                        instance.addTransientModifier(modifier);
                    }
                    hits = AttackManager.areaAttack(shooter, this.action.action, ratio, forceHit, false, true, alreadyHits, this.getDamageSource());
                    if (instance != null) {
                        instance.removeModifier(SLASH_BASE_SIZE_ATTRIBUTE_ID);
                    }
                } else {
                    hits = AttackManager.areaAttack(this, this.action.action, 4 * baseSize, forceHit, false, alreadyHits, this.getDamageSource());
                }
                
                if (!this.doCycleHit()) {
                    alreadyHits.addAll(hits);
                }
            }
        }
        
        tryDespawn();
        
    }
    
    public List<Entity> getAlreadyHits() {
        return alreadyHits;
    }
    
    protected void tryDespawn() {
        if (!this.level().isClientSide()) {
            if (getLifetime() < this.tickCount) {
                this.remove(RemovalReason.DISCARDED);
            }
        }
    }
    
    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        alreadyHits.clear();
    }
    
    public int getColor() {
        return this.getEntityData().get(COLOR);
    }
    
    public void setColor(int value) {
        this.getEntityData().set(COLOR, value);
    }
    
    public float getRank() {
        return this.getEntityData().get(RANK);
    }
    
    public void setRank(float value) {
        this.getEntityData().set(RANK, value);
    }
    
    @Nullable
    public IConcentrationRank.ConcentrationRanks getRankCode() {
        return IConcentrationRank.ConcentrationRanks.getRankFromLevel(getRank());
    }
    
    public int getLifetime() {
        return Math.min(this.lifetime, 1000);
    }
    
    public void setLifetime(int value) {
        this.lifetime = value;
    }
    
    public float getRotationOffset() {
        return this.getEntityData().get(ROTATION_OFFSET);
    }
    
    public void setRotationOffset(float value) {
        this.getEntityData().set(ROTATION_OFFSET, value);
    }
    
    public float getRotationRoll() {
        return this.getEntityData().get(ROTATION_ROLL);
    }
    
    public void setRotationRoll(float value) {
        this.getEntityData().set(ROTATION_ROLL, value);
    }
    
    public float getBaseSize() {
        return this.getEntityData().get(BASESIZE);
    }
    
    public void setBaseSize(float value) {
        this.getEntityData().set(BASESIZE, value);
    }
    
    public Identifier getModelLocation() {
        Identifier loc = Identifier.tryParse(this.getEntityData().get(MODEL_LOCATION));
        return loc != null ? loc : DEFAULT_MODEL_LOCATION;
    }
    
    public void setModelLocation(@Nullable Identifier value) {
        this.getEntityData().set(
            MODEL_LOCATION,
            (value != null ? value : DEFAULT_MODEL_LOCATION).toString()
        );
    }
    
    public Identifier getTextureLocation() {
        Identifier loc = Identifier.tryParse(this.getEntityData().get(TEXTURE_LOCATION));
        return loc != null ? loc : DEFAULT_TEXTURE_LOCATION;
    }
    
    public void setTextureLocation(@Nullable Identifier value) {
        this.getEntityData().set(
            TEXTURE_LOCATION,
            (value != null ? value : DEFAULT_TEXTURE_LOCATION).toString()
        );
    }
    
    public Identifier getRenderConsumerId() {
        Identifier loc = Identifier.tryParse(this.getEntityData().get(RENDER_CONSUMER_ID));
        return loc != null ? loc : DEFAULT_RENDER_CONSUMER_ID;
    }
    
    public void setRenderConsumerId(@Nullable Identifier value) {
        this.getEntityData().set(
            RENDER_CONSUMER_ID,
            (value != null ? value : DEFAULT_RENDER_CONSUMER_ID).toString()
        );
    }
    
    @Nullable
    public DamageSource getDamageSource() {
        return this.damageSource;
    }
    
    public void setDamageSource(@Nullable DamageSource damageSource) {
        this.damageSource = damageSource;
    }
    
    @Nullable
    @Override
    public Entity getShooter() {
        return this.getOwner();
    }
    
    @Override
    public void setShooter(Entity shooter) {
        setOwner(shooter);
    }
    
    public List<MobEffectInstance> getPotionEffects() {
        var effects = new ArrayList<>(getPersistentData().read("CustomPotionEffects", MobEffectInstance.CODEC.listOf())
                .orElseGet(List::of));
        
        if (effects.isEmpty()) {
            effects.add(new MobEffectInstance(MobEffects.POISON, 1, 1));
        }
        
        return effects;
    }
    
    public void setDamage(double damageIn) {
        this.damage = damageIn;
    }
    
    @Override
    public double getDamage() {
        return this.damage;
    }
    
    @Nullable
    public EntityHitResult getRayTrace(Vec3 p_213866_1_, Vec3 p_213866_2_) {
        return ProjectileUtil.getEntityHitResult(this.level(), this, p_213866_1_, p_213866_2_,
            this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0D), (entity) -> !entity.isSpectator() && entity.isAlive() && entity.isPickable()
                && (!entity.equals(this.getShooter())));
    }
}
