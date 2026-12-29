package mods.flammpfeil.slashblade.recipe;

import net.minecraft.world.level.Level;

import net.minecraft.world.item.ItemStackTemplate;

import net.minecraft.world.item.crafting.display.RecipeDisplay;

import net.minecraft.world.item.crafting.CraftingRecipe;

import net.minecraft.world.item.crafting.NormalCraftingRecipe;

import java.util.List;

import net.minecraft.world.item.crafting.PlacementInfo;

import net.minecraft.world.item.crafting.Recipe;

import mods.flammpfeil.slashblade.SlashBladeConfig;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import mods.flammpfeil.slashblade.util.EnchantmentsHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class SlashBladeShapedRecipe extends NormalCraftingRecipe {
    final HolderLookup.Provider lookups;
    private final ShapedRecipe vanilla;

    
    public static final RecipeSerializer<SlashBladeShapedRecipe> SERIALIZER =
        new RecipeSerializer<>(SlashBladeShapedRecipeSerializer.CODEC, SlashBladeShapedRecipeSerializer.STREAM_CODEC);
    
    private final ShapedRecipePattern pattern;
    private final ItemStackTemplate resultStack;
    @Nullable
    private final Identifier outputBlade;
    
    public SlashBladeShapedRecipe(String group, CraftingBookCategory category,
                                  ShapedRecipePattern pattern, ItemStackTemplate result,
                                  Optional<Identifier> outputBlade) {
        this(BladeCraftingLookups.DATA_GEN, group, category, pattern, result, outputBlade);
    }

    SlashBladeShapedRecipe(HolderLookup.Provider lookups, String group, CraftingBookCategory category,
                           ShapedRecipePattern pattern, ItemStackTemplate result, Optional<Identifier> outputBlade) {
        super(new Recipe.CommonInfo(true), new CraftingRecipe.CraftingBookInfo(category, group));
        this.lookups = lookups;
        vanilla = new ShapedRecipe(commonInfo, bookInfo, pattern, result);
        this.pattern = pattern;
        this.resultStack = result;
        this.outputBlade = outputBlade.orElse(null);
    }
    
    public ShapedRecipePattern getPattern() {
        return pattern;
    }
    
    public ItemStackTemplate getResultStack() {
        return resultStack;
    }
    
    private static ItemStack getResultBlade(Identifier outputBlade) {
        Item bladeItem = BuiltInRegistries.ITEM.containsKey(outputBlade) ?
            BuiltInRegistries.ITEM.getValue(outputBlade)
            : SlashBladeItems.SLASHBLADE.get();
        
        return Objects.requireNonNullElseGet(bladeItem, SlashBladeItems.SLASHBLADE).getDefaultInstance();
    }
    
    @Nullable
    public Identifier getOutputBlade() {
        return outputBlade;
    }
    
    private ResourceKey<SlashBladeDefinition> getOutputBladeKey() {
        return ResourceKey.create(SlashBladeDefinition.REGISTRY_KEY,
            Objects.requireNonNull(outputBlade, "outputBlade must not be null for getOutputBladeKey"));
    }
    
    public ItemStack getResultItem(HolderLookup.Provider access) {
        Identifier blade = this.getOutputBlade();
        
        if (blade == null) {
            return this.getResultStack().create();
        }
        
        ItemStack result = SlashBladeShapedRecipe.getResultBlade(blade);
        var key = BuiltInRegistries.ITEM.getKey(result.getItem());
        if (!blade.equals(key)) {
            result = access.lookupOrThrow(SlashBladeDefinition.REGISTRY_KEY).getOrThrow(getOutputBladeKey())
                .value()
                .getBlade(access);
        }
        
        return result;
    }
    
    @Override
    public ItemStack assemble(CraftingInput input) {
        var access = lookups;
        var result = this.getResultItem(access).copy();
        
        var resultState = BladeStateAccess.of(result).orElseThrow();
        boolean sumRefine = SlashBladeConfig.DO_CRAFTING_SUM_REFINE.get();
        int proudSoul = resultState.getProudSoulCount();
        int killCount = resultState.getKillCount();
        int refine = resultState.getRefine();
        for (var stack : input.items()) {
            if (!(stack.getItem() instanceof ItemSlashBlade)) {
                continue;
            }
            var ingredientState = BladeStateAccess.of(stack).orElseThrow();
            
            proudSoul += ingredientState.getProudSoulCount();
            killCount += ingredientState.getKillCount();
            if (sumRefine) {
                refine += ingredientState.getRefine();
            } else {
                refine = Math.max(refine, ingredientState.getRefine());
            }
            EnchantmentsHelper.updateEnchantment(result, stack, access);
        }
        resultState.setProudSoulCount(proudSoul);
        resultState.setKillCount(killCount);
        resultState.setRefine(refine);
        ItemSlashBlade.updateRarity(result);
        
        return result;
    }
    
    @Override
    public RecipeSerializer<SlashBladeShapedRecipe> getSerializer() {
        return SERIALIZER;
    }
    
    @Override
    protected PlacementInfo createPlacementInfo() {
        return vanilla.placementInfo();
    }

    @Override
    public List<RecipeDisplay> display() {
        return vanilla.display();
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return vanilla.matches(input, level);
    }
}
