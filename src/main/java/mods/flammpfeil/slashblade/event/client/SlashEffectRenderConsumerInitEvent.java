package mods.flammpfeil.slashblade.event.client;

import mods.flammpfeil.slashblade.client.renderer.entity.SlashEffectRenderer;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/**
 * {@link mods.flammpfeil.slashblade.entity.EntitySlashEffect} 自定义渲染器初始化事件（IModBusEvent，由 mod 总线发布）。
 * <p>
 * 在客户端初始化期（{@code FMLClientSetupEvent}）发布，供附属 mod 将渲染 ID
 * （{@code EntitySlashEffect#getRenderConsumerId()}）绑定至自定义渲染回调。
 */
public class SlashEffectRenderConsumerInitEvent extends Event implements IModBusEvent {
    public void register(Identifier id, SlashEffectRenderer.SlashEffectRenderConsumer consumer) {
        SlashEffectRenderConsumerRegistry.register(id, consumer);
    }
}
