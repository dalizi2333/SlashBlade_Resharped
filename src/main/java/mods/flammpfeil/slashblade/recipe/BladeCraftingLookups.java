package mods.flammpfeil.slashblade.recipe;

import java.util.stream.Stream;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;

import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.ExtraCodecs;

/** Capture only the registries needed by this recipe generation. No world or server singleton. */
final class BladeCraftingLookups {
    static final MapCodec<HolderLookup.Provider> CODEC = ExtraCodecs.retrieveContext(BladeCraftingLookups::load);
    static final HolderLookup.Provider DATA_GEN = HolderLookup.Provider.create(Stream.empty());

    private static <T> DataResult<HolderLookup.Provider> load(DynamicOps<T> ops) {
        return RegistryOps.retrieveRegistryLookup(Registries.ENCHANTMENT).codec().parse(ops, ops.emptyMap())
                .flatMap(enchantments -> RegistryOps.retrieveRegistryLookup(SlashBladeDefinition.REGISTRY_KEY)
                        .codec().parse(ops, ops.emptyMap())
                        .map(blades -> HolderLookup.Provider.create(Stream.of(blades, enchantments))));
    }

    private BladeCraftingLookups() {}
}
