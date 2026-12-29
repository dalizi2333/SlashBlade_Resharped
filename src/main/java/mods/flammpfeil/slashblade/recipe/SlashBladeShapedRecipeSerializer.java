package mods.flammpfeil.slashblade.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import java.util.Optional;

final class SlashBladeShapedRecipeSerializer {
    
    public static final MapCodec<SlashBladeShapedRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
        BladeCraftingLookups.CODEC.forGetter(r -> r.lookups),
        Codec.STRING.optionalFieldOf("group", "").forGetter(SlashBladeShapedRecipe::group),
        CraftingBookCategory.CODEC.fieldOf("category").forGetter(SlashBladeShapedRecipe::category),
        ShapedRecipePattern.MAP_CODEC.forGetter(SlashBladeShapedRecipe::getPattern),
        ItemStackTemplate.CODEC.fieldOf("result").forGetter(SlashBladeShapedRecipe::getResultStack),
        Identifier.CODEC.optionalFieldOf("blade").forGetter(r -> Optional.ofNullable(r.getOutputBlade()))
    ).apply(inst, SlashBladeShapedRecipe::new));
    
    public static final StreamCodec<RegistryFriendlyByteBuf, SlashBladeShapedRecipe> STREAM_CODEC =
        ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());
}
