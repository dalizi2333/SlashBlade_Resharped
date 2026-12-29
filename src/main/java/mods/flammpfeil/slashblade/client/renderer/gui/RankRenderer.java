package mods.flammpfeil.slashblade.client.renderer.gui;

import net.minecraft.client.renderer.RenderPipelines;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import com.mojang.blaze3d.vertex.*;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.concentrationrank.CapabilityConcentrationRank;
import mods.flammpfeil.slashblade.capability.concentrationrank.IConcentrationRank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;

public class RankRenderer {
    private static final class SingletonHolder {
        private static final RankRenderer instance = new RankRenderer();
    }
    
    public static RankRenderer getInstance() {
        return SingletonHolder.instance;
    }
    
    private RankRenderer() {
    }
    
    public void register() {
        NeoForge.EVENT_BUS.register(this);
    }
    
    static Identifier RankImg = Identifier.fromNamespaceAndPath(SlashBlade.MODID, "textures/gui/rank.png");
    
    @SubscribeEvent
    public void renderTick(RenderGuiEvent.Post event) {
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        // if(!mc.isGameFocused()) return;
        if (!Minecraft.renderNames()) {
            return;
        }
        if (mc.screen != null) {
            if (!(mc.screen instanceof ChatScreen)) {
                return;
            }
        }
        
        LocalPlayer player = mc.player;
        renderRankHud(event.getGuiGraphics(), player);
    }
    
    private void renderRankHud(GuiGraphicsExtractor gui, LocalPlayer player) {
        Minecraft mc = Minecraft.getInstance();
        
        IConcentrationRank cr = player.getData(CapabilityConcentrationRank.RANK_POINT.get());
        {
            long now = player.level().getGameTime();
            
            IConcentrationRank.ConcentrationRanks rank = cr.getRank(now);
            
            /*
             * debug rank = IConcentrationRank.ConcentrationRanks.C; now =
             * cr.getLastUpdate();
             */
            
            if (rank == null || rank == IConcentrationRank.ConcentrationRanks.NONE) {
                return;
            }
            
            // todo : korenani loadGUIRenderMatrix
            // mc.getMainWindow().loadGUIRenderMatrix(Minecraft.IS_RUNNING_ON_MAC);
            
            int k = mc.getWindow().getGuiScaledWidth();
            int l = mc.getWindow().getGuiScaledHeight();
            
            boolean showTextRank = false;
            
            long textTimeout = cr.getLastRankRise() + 20;
            long visibleTimeout = cr.getLastUpdate() + 120;
            
            if (now < textTimeout) {
                showTextRank = true;
            }
            
            if (now < visibleTimeout) {
                int rankOffset = 32 * (rank.level - 1);
                int textOffset = showTextRank ? 128 : 0;
                
                int progress = (int) (33 * cr.getRankProgress(now));
                
                int progressIcon = (int) (18 * cr.getRankProgress(now));
                int progressIconInv = 17 - progressIcon;
                
                // GL11.glScalef(3,3,3);
                // iconFrame
                drawTexturedQuad(gui, k * 2 / 3 + 0, l / 5 + 0, textOffset + 64, rankOffset, 64, 32);
                // icon
                drawTexturedQuad(gui, k * 2 / 3 + 0, l / 5 + progressIconInv + 7, textOffset, rankOffset + progressIconInv + 7,
                    64, progressIcon);
                
                // gauge frame
                drawTexturedQuad(gui, k * 2 / 3 + 0, l / 5 + 32, 0, 256 - 16, 64, 16);
                // gause fill
                drawTexturedQuad(gui, k * 2 / 3 + 16, l / 5 + 32, 16, 256 - 32, progress, 16);
            }
            
        }
        
    }
    
    private static void drawTexturedQuad(GuiGraphicsExtractor gui, int x, int y, int u, int v, int width, int height) {
        if (width > 0 && height > 0) gui.blit(RenderPipelines.GUI_TEXTURED, RankImg, x, y, u, v, width, height, 256, 256);
    }
}
