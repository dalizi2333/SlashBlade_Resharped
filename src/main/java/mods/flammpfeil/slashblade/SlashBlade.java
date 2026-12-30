package mods.flammpfeil.slashblade;

import dev.engine_room.flywheel.api.skin.ItemSkinInstance;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.core.registries.BuiltInRegistries;

import mods.flammpfeil.slashblade.ability.*;
import mods.flammpfeil.slashblade.capability.concentrationrank.CapabilityConcentrationRank;
import mods.flammpfeil.slashblade.capability.inputstate.CapabilityInputState;
import mods.flammpfeil.slashblade.capability.mobeffect.CapabilityMobEffect;
import mods.flammpfeil.slashblade.capability.slashblade.SlashBladeDataComponents;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.event.BladeMotionEventBroadcaster;
import mods.flammpfeil.slashblade.event.handler.*;
import mods.flammpfeil.slashblade.network.NetworkManager;
import mods.flammpfeil.slashblade.recipe.RecipeSerializerRegistry;
import mods.flammpfeil.slashblade.registry.*;
import mods.flammpfeil.slashblade.registry.combo.ComboCommands;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionApplier;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(SlashBlade.AIC_ID)
public class SlashBlade {
    public static final String MODID = "slashblade";
    public static final String AIC_ID = "slashblade_aic";
    public static final Identifier SKIN = prefix("display");
    
    @SuppressWarnings("NotNullFieldNotInitialized")
    public static IEventBus MOD_EVENT_BUS;
    
    public static void notifySound(net.minecraft.world.entity.Entity player, net.minecraft.sounds.SoundEvent sound,
                                   net.minecraft.sounds.SoundSource channel, float volume, float pitch) {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(
                    net.minecraft.core.Holder.direct(sound), channel, player.getX(), player.getY(), player.getZ(),
                    volume, pitch, player.getRandom().nextLong()));
        }
    }

    public static Identifier prefix(String path) {
        return Identifier.fromNamespaceAndPath(SlashBlade.MODID, path);
    }
    
    // Directly reference a log4j logger.
    public static final Logger LOGGER = LogManager.getLogger();
    
    public SlashBlade(IEventBus modEventBus, ModContainer container) {
        ItemSkinInstance.registerDisplayHost(SKIN, stack -> stack.getItem() instanceof ItemSlashBlade
                ? BuiltInRegistries.ITEM.getKey(stack.getItem()) : null);
        SlashBlade.MOD_EVENT_BUS = modEventBus;
        
        container.registerConfig(ModConfig.Type.COMMON, SlashBladeConfig.COMMON_CONFIG);
        
        modEventBus.addListener(this::setup);
        modEventBus.addListener(NetworkManager::register);
        ModAttributes.ATTRIBUTES.register(modEventBus);
        
        SlashBladeItems.ITEMS.register(modEventBus);
        CapabilityInputState.ATTACHMENT_TYPES.register(modEventBus);
        CapabilityMobEffect.ATTACHMENT_TYPES.register(modEventBus);
        CapabilityConcentrationRank.ATTACHMENT_TYPES.register(modEventBus);
        ComboStateRegistry.COMBO_STATE.register(modEventBus);
        SlashArtsRegistry.SLASH_ARTS.register(modEventBus);
        SlashBladeCreativeGroup.CREATIVE_MODE_TABS.register(modEventBus);
        RecipeSerializerRegistry.RECIPE_TYPES.register(modEventBus);
        RecipeSerializerRegistry.RECIPE_SERIALIZER.register(modEventBus);
        RecipeSerializerRegistry.INGREDIENT_TYPES.register(modEventBus);
        SpecialEffectsRegistry.SPECIAL_EFFECT.register(modEventBus);
        SlashBladeDataComponents.COMPONENTS.register(modEventBus);
        SlashBladeCriteriaTriggerRegistry.CRITERION_TRIGGERS.register(modEventBus);
        
    }
    
    private void setup(final FMLCommonSetupEvent event) {
        
        NeoForge.EVENT_BUS.addListener(KnockBackHandler::onLivingKnockBack);
        
        Guard.getInstance().register();
        
        NeoForge.EVENT_BUS.register(new StunManager());
        
        RefineHandler.getInstance().register();
        AnvilRarityHandler.getInstance().register();
        KillCounter.getInstance().register();
        RankPointHandler.getInstance().register();
        BladeMotionEventBroadcaster.getInstance().register();
        RootMotionApplier.getInstance().register();
        
        NeoForge.EVENT_BUS.addListener(TargetSelector::onInputChange);
        SummonedSwordArts.getInstance().register();
        SlayerStyleArts.getInstance().register();
        Untouchable.getInstance().register();
        EnemyStep.getInstance().register();
        KickJump.getInstance().register();
        SuperSlashArts.getInstance().register();
        
        ComboCommands.initDefaultStandByCommands();
        
    }
    
    public static Registry<SlashBladeDefinition> getSlashBladeDefinitionRegistry(Level level) {
        if (level.isClientSide()) {
            return BladeModelManager.getClientSlashBladeRegistry();
        }
        return level.registryAccess().lookupOrThrow(SlashBladeDefinition.REGISTRY_KEY);
    }
    
    public static HolderLookup.RegistryLookup<SlashBladeDefinition> getSlashBladeDefinitionRegistry(HolderLookup.Provider access) {
        return access.lookupOrThrow(SlashBladeDefinition.REGISTRY_KEY);
    }
}
