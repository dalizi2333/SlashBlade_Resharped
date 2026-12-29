package mods.flammpfeil.slashblade;

import net.minecraft.resources.ResourceKey;

import com.google.common.base.CaseFormat;
import mods.flammpfeil.slashblade.advancement.SlashBladeItemPredicate;
import mods.flammpfeil.slashblade.entity.*;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@SuppressWarnings("NotNullFieldNotInitialized")
@EventBusSubscriber(modid = SlashBlade.AIC_ID)
public class RegistryEvents {
    
    public static final Identifier BladeItemEntityLoc = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        classToString(BladeItemEntity.class));
    public static EntityType<BladeItemEntity> BladeItem;
    
    public static final Identifier BladeStandEntityLoc = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        classToString(BladeStandEntity.class));
    public static EntityType<BladeStandEntity> BladeStand;
    
    public static final Identifier SummonedSwordLoc = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        classToString(EntityAbstractSummonedSword.class));
    public static EntityType<EntityAbstractSummonedSword> SummonedSword;
    public static final Identifier SpiralSwordsLoc = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        classToString(EntitySpiralSwords.class));
    public static EntityType<EntitySpiralSwords> SpiralSwords;
    
    public static final Identifier StormSwordsLoc = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        classToString(EntityStormSwords.class));
    public static EntityType<EntityStormSwords> StormSwords;
    public static final Identifier BlisteringSwordsLoc = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        classToString(EntityBlisteringSwords.class));
    public static EntityType<EntityBlisteringSwords> BlisteringSwords;
    public static final Identifier HeavyRainSwordsLoc = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        classToString(EntityHeavyRainSwords.class));
    public static EntityType<EntityHeavyRainSwords> HeavyRainSwords;
    
    public static final Identifier JudgementCutLoc = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        classToString(EntityJudgementCut.class));
    public static EntityType<EntityJudgementCut> JudgementCut;
    
    public static final Identifier SlashEffectLoc = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        classToString(EntitySlashEffect.class));
    public static EntityType<EntitySlashEffect> SlashEffect;
    
    public static final Identifier DriveLoc = Identifier.fromNamespaceAndPath(SlashBlade.MODID,
        classToString(EntityDrive.class));
    public static EntityType<EntityDrive> Drive;
    
    
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        
        event.register(Registries.ENTITY_TYPE, helper -> {
            {
                EntityType<EntityAbstractSummonedSword> entity = SummonedSword = EntityType.Builder
                    .of(EntityAbstractSummonedSword::new, MobCategory.MISC).sized(0.5F, 0.5F)
                    .setTrackingRange(4).setUpdateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, SummonedSwordLoc));
                helper.register(SummonedSwordLoc, entity);
            }
            
            {
                EntityType<EntityStormSwords> entity = StormSwords = EntityType.Builder
                    .of(EntityStormSwords::new, MobCategory.MISC).sized(0.5F, 0.5F).setTrackingRange(4)
                    .setUpdateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, StormSwordsLoc));
                helper.register(StormSwordsLoc, entity);
            }
            
            {
                EntityType<EntitySpiralSwords> entity = SpiralSwords = EntityType.Builder
                    .of(EntitySpiralSwords::new, MobCategory.MISC).sized(0.5F, 0.5F).setTrackingRange(4)
                    .setUpdateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, SpiralSwordsLoc));
                helper.register(SpiralSwordsLoc, entity);
            }
            
            {
                EntityType<EntityBlisteringSwords> entity = BlisteringSwords = EntityType.Builder
                    .of(EntityBlisteringSwords::new, MobCategory.MISC).sized(0.5F, 0.5F).setTrackingRange(4)
                    .setUpdateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, BlisteringSwordsLoc));
                helper.register(BlisteringSwordsLoc, entity);
            }
            
            {
                EntityType<EntityHeavyRainSwords> entity = HeavyRainSwords = EntityType.Builder
                    .of(EntityHeavyRainSwords::new, MobCategory.MISC).sized(0.5F, 0.5F).setTrackingRange(4)
                    .setUpdateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, HeavyRainSwordsLoc));
                helper.register(HeavyRainSwordsLoc, entity);
            }
            
            {
                EntityType<EntityJudgementCut> entity = JudgementCut = EntityType.Builder
                    .of(EntityJudgementCut::new, MobCategory.MISC).sized(2.5F, 2.5F).setTrackingRange(4)
                    .setUpdateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, JudgementCutLoc));
                helper.register(JudgementCutLoc, entity);
            }
            
            {
                EntityType<BladeItemEntity> entity = BladeItem = EntityType.Builder
                    .of(BladeItemEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4)
                    .setUpdateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, BladeItemEntityLoc));
                helper.register(BladeItemEntityLoc, entity);
            }
            
            {
                EntityType<BladeStandEntity> entity = BladeStand = EntityType.Builder
                    .of(BladeStandEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).setTrackingRange(10)
                    .setUpdateInterval(20).setShouldReceiveVelocityUpdates(false)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, BladeStandEntityLoc));
                helper.register(BladeStandEntityLoc, entity);
            }
            
            {
                EntityType<EntitySlashEffect> entity = SlashEffect = EntityType.Builder
                    .of(EntitySlashEffect::new, MobCategory.MISC).sized(3.0F, 3.0F).setTrackingRange(4)
                    .setUpdateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, SlashEffectLoc));
                helper.register(SlashEffectLoc, entity);
            }
            
            {
                EntityType<EntityDrive> entity = Drive = EntityType.Builder.of(EntityDrive::new, MobCategory.MISC)
                    .sized(3.0F, 3.0F).setTrackingRange(4).setUpdateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, DriveLoc));
                helper.register(DriveLoc, entity);
            }
            
        });
        
        event.register(Registries.CUSTOM_STAT, helper -> SWORD_SUMMONED = registerCustomStat("sword_summoned"));
        
        event.register(Registries.DATA_COMPONENT_PREDICATE_TYPE, helper ->
            helper.register(SlashBlade.prefix("slashblade"),
                new DataComponentPredicate.ConcreteType<>(SlashBladeItemPredicate.CODEC)));
        
    }
    
    private static String classToString(Class<? extends Entity> entityClass) {
        return CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, entityClass.getSimpleName())
            .replace("entity_", "");
    }
    

    
    public static Identifier SWORD_SUMMONED;
    
    private static Identifier registerCustomStat(String name) {
        Identifier resourcelocation = Identifier.fromNamespaceAndPath(SlashBlade.MODID, name);
        Registry.register(BuiltInRegistries.CUSTOM_STAT, resourcelocation, resourcelocation);
        Stats.CUSTOM.get(resourcelocation, StatFormatter.DEFAULT);
        return resourcelocation;
    }

    /*
      /scoreboard objectives add stat minecraft.custom:slashblade.sword_summoned
      /scoreboard objectives setdisplay sidebar stat
     */
}