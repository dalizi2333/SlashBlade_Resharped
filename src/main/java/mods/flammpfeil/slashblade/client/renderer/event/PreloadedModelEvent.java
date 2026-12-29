package mods.flammpfeil.slashblade.client.renderer.event;

import mods.flammpfeil.slashblade.SlashBlade;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;

// 预加载模型的事件
@EventBusSubscriber(modid = SlashBlade.AIC_ID, value = Dist.CLIENT)
public class PreloadedModelEvent {

    @SubscribeEvent
    public static void registerResourceLoaders(AddClientReloadListenersEvent event) {
        event.addListener(SlashBlade.prefix("obj_models"), new ModelResourceLoader());
    }
}
