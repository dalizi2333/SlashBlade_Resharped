package mods.flammpfeil.slashblade.data.tag;

import mods.flammpfeil.slashblade.SlashBlade;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class SlashBladeEntityTypeTagProvider extends EntityTypeTagsProvider {
    
    public SlashBladeEntityTypeTagProvider(PackOutput output, CompletableFuture<Provider> lookupProvider, String modId) {
        super(output, lookupProvider, modId);
    }
    
    @Override
    protected void addTags(Provider lookupProvider) {
        getOrCreateRawBuilder(EntityTypeTags.ATTACKABLE_WHITELIST)
                        .addOptionalElement(Identifier.fromNamespaceAndPath("powerful_dummy", "test_dummy"))
                        .addOptionalElement(Identifier.fromNamespaceAndPath("dummmmmmy", "target_dummy"));

        getOrCreateRawBuilder(EntityTypeTags.ATTACKABLE_BLACKLIST)
            .addElement(EntityType.VILLAGER.builtInRegistryHolder().key().identifier())
            .addOptionalElement(Identifier.fromNamespaceAndPath("touhou_little_maid", "maid"));
        
        getOrCreateRawBuilder(EntityTypeTags.RENDER_LAYER_BLACKLIST)
            .addOptionalElement(Identifier.fromNamespaceAndPath("touhou_little_maid", "maid"));
    }
    
    public static class EntityTypeTags {
        public static final TagKey<EntityType<?>> ATTACKABLE_WHITELIST = TagKey.create(Registries.ENTITY_TYPE,
                        SlashBlade.prefix("whitelist/attackable"));

        public static final TagKey<EntityType<?>> ATTACKABLE_BLACKLIST = TagKey.create(Registries.ENTITY_TYPE,
            SlashBlade.prefix("blacklist/attackable"));
        public static final TagKey<EntityType<?>> RENDER_LAYER_BLACKLIST = TagKey.create(Registries.ENTITY_TYPE,
            SlashBlade.prefix("blacklist/render_layer"));
    }
}
