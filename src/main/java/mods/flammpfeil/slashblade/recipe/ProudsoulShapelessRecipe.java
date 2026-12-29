package mods.flammpfeil.slashblade.recipe;

import net.minecraft.world.item.ItemStackTemplate;

import net.minecraft.world.item.crafting.display.RecipeDisplay;

import net.minecraft.world.item.crafting.CraftingRecipe;

import net.minecraft.world.item.crafting.NormalCraftingRecipe;

import net.minecraft.world.item.crafting.PlacementInfo;

import net.minecraft.world.item.crafting.Recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProudsoulShapelessRecipe extends NormalCraftingRecipe {
    final HolderLookup.Provider lookups;
    private final ShapelessRecipe vanilla;

    
    private final ItemStackTemplate resultStack;
    
    private final List<Ingredient> ingredients;

    public ProudsoulShapelessRecipe(String group, CraftingBookCategory category, ItemStackTemplate result, List<Ingredient> ingredients) {
        this(BladeCraftingLookups.DATA_GEN, group, category, result, ingredients);
    }

    private ProudsoulShapelessRecipe(HolderLookup.Provider lookups, String group, CraftingBookCategory category,
                                      ItemStackTemplate result, List<Ingredient> ingredients) {
        super(new Recipe.CommonInfo(true), new CraftingRecipe.CraftingBookInfo(category, group));
        this.lookups = lookups;
        this.ingredients = List.copyOf(ingredients);
        this.resultStack = result;
        vanilla = new ShapelessRecipe(commonInfo, bookInfo, result, this.ingredients);
    }

    public static final RecipeSerializer<ProudsoulShapelessRecipe> SERIALIZER = new RecipeSerializer<>(Serializer.CODEC, Serializer.STREAM_CODEC);
    
    @Override
    public RecipeSerializer<ProudsoulShapelessRecipe> getSerializer() {
        return SERIALIZER;
    }
    
    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack result = vanilla.assemble(input);
        HolderLookup.RegistryLookup<Enchantment> lookup = lookups.lookupOrThrow(Registries.ENCHANTMENT);
        ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (!stack.isEnchanted()) {
                continue;
            }
            
            ItemEnchantments emap = stack.getAllEnchantments(lookup);
            for (var entry : emap.entrySet()) {
                int existing = all.getLevel(entry.getKey());
                all.set(entry.getKey(), Math.max(existing, entry.getIntValue()));
            }
        }
        
        EnchantmentHelper.setEnchantments(result, all.toImmutable());
        return result;
    }
    
    @Override
    public boolean matches(CraftingInput input, Level level) {
        boolean result = vanilla.matches(input, level);
        
        if (result) {
            HolderLookup.Provider provider = level.registryAccess();
            HolderLookup.RegistryLookup<Enchantment> lookup = provider.lookupOrThrow(Registries.ENCHANTMENT);
            Map<Holder<Enchantment>, Integer> all = new HashMap<>();
            
            int soulCount = 0;
            
            for (ItemStack stack : input.items()) {
                if (stack.isEmpty()) {
                    continue;
                }
                if (!stack.isEnchanted()) {
                    continue;
                }
                
                soulCount++;
                
                ItemEnchantments emap = stack.getAllEnchantments(lookup);
                
                for (var entry : emap.entrySet()) {
                    all.merge(entry.getKey(), entry.getIntValue(), Integer::sum);
                }
            }
            
            result = all.size() == 1 || all.isEmpty();
            if (result) {
                for (int value : all.values()) {
                    result = value == soulCount;
                }
            }
        }
        
        return result;
    }
    
    ItemStackTemplate getResultStack() {
        return resultStack;
    }
    
    private static final class Serializer {
        public static final MapCodec<ProudsoulShapelessRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            BladeCraftingLookups.CODEC.forGetter(r -> r.lookups),
            Codec.STRING.optionalFieldOf("group", "").forGetter(ProudsoulShapelessRecipe::group),
            CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ProudsoulShapelessRecipe::category),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(ProudsoulShapelessRecipe::getResultStack),
            Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(r -> r.ingredients)
        ).apply(inst, ProudsoulShapelessRecipe::new));
        
        public static final StreamCodec<RegistryFriendlyByteBuf, ProudsoulShapelessRecipe> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());
    }
    @Override
    protected PlacementInfo createPlacementInfo() {
        return vanilla.placementInfo();
    }

    @Override
    public List<RecipeDisplay> display() {
        return vanilla.display();
    }
}
