package mods.flammpfeil.slashblade.event.client;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import mods.flammpfeil.slashblade.client.renderer.entity.SlashEffectRenderer;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;
import java.util.Map;

public final class SlashEffectRenderConsumerRegistry {
    private static final Map<Identifier, SlashEffectRenderer.SlashEffectRenderConsumer> CONSUMERS = Maps.newConcurrentMap();
    
    public static void register(Identifier id, SlashEffectRenderer.SlashEffectRenderConsumer consumer) {
        CONSUMERS.put(id, consumer);
    }
    
    @Nullable
    public static SlashEffectRenderer.SlashEffectRenderConsumer get(Identifier id) {
        return CONSUMERS.get(id);
    }
    
    public static SlashEffectRenderer.SlashEffectRenderConsumer getOrDefault(Identifier id) {
        return CONSUMERS.getOrDefault(id, SlashEffectRenderer.SlashEffectRenderConsumer.DEFAULT);
    }
    
    public static Map<Identifier, SlashEffectRenderer.SlashEffectRenderConsumer> getEntries() {
        return ImmutableMap.copyOf(CONSUMERS);
    }
}
