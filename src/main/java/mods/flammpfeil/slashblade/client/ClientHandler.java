package mods.flammpfeil.slashblade.client;

import mods.flammpfeil.slashblade.registry.SlashBladeItems;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import mods.flammpfeil.slashblade.client.renderer.entity.*;

import mods.flammpfeil.slashblade.RegistryEvents;

import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.client.renderer.gui.RankRenderer;
import mods.flammpfeil.slashblade.client.renderer.model.BladeMotionManager;
import mods.flammpfeil.slashblade.client.renderer.layers.LayerMainBlade;
import mods.flammpfeil.slashblade.event.client.BladeRuntimeSyncer;
import mods.flammpfeil.slashblade.event.client.LayerSlashBladeInitEvent;
import mods.flammpfeil.slashblade.event.client.SlashEffectRenderConsumerInitEvent;
import mods.flammpfeil.slashblade.event.client.UserPoseOverrider;
import mods.flammpfeil.slashblade.compat.playerAnim.PlayerAnimationOverrider;
import mods.flammpfeil.slashblade.compat.playerAnim.VmdAnimation;
import net.minecraft.client.renderer.texture.TextureAtlas;
import mods.flammpfeil.slashblade.event.handler.BlockPickCanceller;
import mods.flammpfeil.slashblade.registry.combo.motion.RootMotionManager;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.io.IOException;
import java.util.Optional;

@EventBusSubscriber(modid = SlashBlade.AIC_ID, value = Dist.CLIENT)
public class ClientHandler {
    @SubscribeEvent
    public static void doClientStuff(final FMLClientSetupEvent event) {
        SlashBladeItems.tooltipViewer = () -> Minecraft.getInstance().player;
        ModLoader.postEvent(new LayerSlashBladeInitEvent());
        ModLoader.postEvent(new SlashEffectRenderConsumerInitEvent());
        
        RootMotionManager.getInstance().setOverrideStreamOpener(loc -> {
            Optional<Resource> resourceOpt = Minecraft.getInstance().getResourceManager().getResource(loc);
            if (resourceOpt.isPresent()) {
                try {
                    return resourceOpt.get().open();
                } catch (IOException e) {
                    SlashBlade.LOGGER.warn("Failed to open root motion resource {}: {}", loc, e.getMessage());
                }
            }
            return null;
        });
        BladeRuntimeSyncer.getInstance().register();
        
        UserPoseOverrider.getInstance().register();
        if (UserPoseOverrider.PAL) {
            event.enqueueWork(() -> PlayerAnimationOverrider.getInstance().register());
        }
        RankRenderer.getInstance().register();
        BlockPickCanceller.getInstance().register();
        LeftClickInputHandler.getInstance().register();
        
    }
    
    @SubscribeEvent
    public static void onCreativeTagBuilding(BuildCreativeModeTabContentsEvent event) {
        HolderLookup.Provider registries = event.getParameters().holders();
        SlashBlade.getSlashBladeDefinitionRegistry(registries)
            .listElements()
            .sorted(SlashBladeDefinition.COMPARATOR)
            .forEach(entry -> {
                if (!event.getTabKey().identifier().equals(entry.value().getCreativeGroup())) {
                    return;
                }
                
                ItemStack blade = entry.value().getBlade(registries);
                if (!blade.isEmpty()) {
                    event.accept(blade);
                }
            });
    }
    
    @SubscribeEvent
    public static void registerKeyMapping(RegisterKeyMappingsEvent event) {
        event.register(SlashBladeKeyMappings.KEY_SPECIAL_MOVE);
        event.register(SlashBladeKeyMappings.KEY_SUMMON_BLADE);
    }
    
    @SubscribeEvent
    public static void onTextureStitched(TextureAtlasStitchedEvent event) {
        if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) return;
        if (UserPoseOverrider.PAL) VmdAnimation.reload();
        LayerMainBlade.reload();
        BladeMotionManager.getInstance().reload();
        RootMotionManager.getInstance().reload();
    }

    @SubscribeEvent
    public static void onRegisterRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(RegistryEvents.SummonedSword, SummonedSwordRenderer::new);
        event.registerEntityRenderer(RegistryEvents.StormSwords, SummonedSwordRenderer::new);
        event.registerEntityRenderer(RegistryEvents.SpiralSwords, SummonedSwordRenderer::new);
        event.registerEntityRenderer(RegistryEvents.BlisteringSwords, SummonedSwordRenderer::new);
        event.registerEntityRenderer(RegistryEvents.HeavyRainSwords, SummonedSwordRenderer::new);
        event.registerEntityRenderer(RegistryEvents.JudgementCut, JudgementCutRenderer::new);
        event.registerEntityRenderer(RegistryEvents.BladeItem, BladeItemEntityRenderer::new);
        event.registerEntityRenderer(RegistryEvents.BladeStand, BladeStandEntityRenderer::new);
        event.registerEntityRenderer(RegistryEvents.SlashEffect, SlashEffectRenderer::new);
        event.registerEntityRenderer(RegistryEvents.Drive, DriveRenderer::new);
        
    }
}
