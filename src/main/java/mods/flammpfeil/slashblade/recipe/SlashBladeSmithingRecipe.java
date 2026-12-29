package mods.flammpfeil.slashblade.recipe;

import net.minecraft.world.item.crafting.SimpleSmithingRecipe;

import java.util.Optional;

import java.util.List;

import net.minecraft.world.item.crafting.PlacementInfo;

import net.minecraft.world.item.crafting.Recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mods.flammpfeil.slashblade.SlashBladeConfig;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import mods.flammpfeil.slashblade.util.EnchantmentsHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

import java.util.Objects;
import java.util.stream.Stream;

public class SlashBladeSmithingRecipe extends SimpleSmithingRecipe {
    private final HolderLookup.Provider lookups;

    public static final RecipeSerializer<SlashBladeSmithingRecipe> SERIALIZER =
        new RecipeSerializer<>(Serializer.CODEC, Serializer.STREAM_CODEC);
    private final Identifier outputBlade;
    private final Identifier id;
    
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    
    public SlashBladeSmithingRecipe(Identifier id, Identifier outputBlade,
                                    Ingredient template, Ingredient base, Ingredient addition) {
        this(BladeCraftingLookups.DATA_GEN, id, outputBlade, template, base, addition);
    }

    private SlashBladeSmithingRecipe(HolderLookup.Provider lookups, Identifier id, Identifier outputBlade,
                                     Ingredient template, Ingredient base, Ingredient addition) {
        super(new Recipe.CommonInfo(true));
        this.lookups = lookups;
        this.id = id;
        this.outputBlade = outputBlade;
        this.template = template;
        this.base = base;
        this.addition = addition;
    }
    
    public SlashBladeSmithingRecipe(Identifier outputBlade, Ingredient template, Ingredient base, Ingredient addition) {
        this(outputBlade, outputBlade, template, base, addition);
    }
    
    public Ingredient getTemplate() {
        return template;
    }
    
    public Ingredient getBase() {
        return base;
    }
    
    public Ingredient getAddition() {
        return addition;
    }
    
    private ResourceKey<SlashBladeDefinition> getOutputBladeKey() {
        return ResourceKey.create(SlashBladeDefinition.REGISTRY_KEY, this.outputBlade);
    }
    
    private static ItemStack getResultBlade(Identifier outputBlade) {
        Item bladeItem = BuiltInRegistries.ITEM.containsKey(outputBlade) ? BuiltInRegistries.ITEM.getValue(outputBlade)
            : SlashBladeItems.SLASHBLADE.get();
        
        return Objects.requireNonNullElseGet(bladeItem, SlashBladeItems.SLASHBLADE).getDefaultInstance();
    }
    
    public ItemStack getResultItem(HolderLookup.Provider access) {
        ItemStack result = SlashBladeSmithingRecipe.getResultBlade(this.getOutputBlade());
        
        if (!Objects.equals(BuiltInRegistries.ITEM.getKey(result.getItem()), getOutputBlade())) {
            result = access.lookupOrThrow(SlashBladeDefinition.REGISTRY_KEY)
                .getOrThrow(getOutputBladeKey())
                .value()
                .getBlade(access);
        }
        
        return result;
    }
    
    public ItemStack getResultItem(RegistryAccess access) {
        return this.getResultItem((HolderLookup.Provider) access);
    }
    
    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return this.template.test(input.template())
            && this.base.test(input.base())
            && this.addition.test(input.addition());
    }
    
    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        return assemble(input, lookups);
    }

    private ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider access) {
        var result = this.getResultItem(access);
        if (!(result.getItem() instanceof ItemSlashBlade)) {
            result = new ItemStack(SlashBladeItems.SLASHBLADE.get());
        }
        
        var resultState = BladeStateAccess.of(result).orElseThrow();
        var stack = input.base();
        if (BladeStateAccess.of(stack).isEmpty()) {
            return ItemStack.EMPTY;
        }
        var ingredientState = BladeStateAccess.of(stack).orElseThrow();
        
        resultState.setProudSoulCount(resultState.getProudSoulCount() + ingredientState.getProudSoulCount());
        resultState.setKillCount(resultState.getKillCount() + ingredientState.getKillCount());
        if (SlashBladeConfig.DO_CRAFTING_SUM_REFINE.get()) {
            resultState.setRefine(resultState.getRefine() + ingredientState.getRefine());
        } else {
            resultState.setRefine(Math.max(resultState.getRefine(), ingredientState.getRefine()));
        }
        EnchantmentsHelper.updateEnchantment(result, stack, access);
        ItemSlashBlade.updateRarity(result);
        
        return result;
    }
    
    public ItemStack assemble(Container container, RegistryAccess access) {
        return this.assemble(new SmithingRecipeInput(
            container.getItem(0),
            container.getItem(1),
            container.getItem(2)
        ), access);
    }
    
    
    public Identifier getId() {
        return this.id;
    }
    
    @Override
    public RecipeSerializer<SlashBladeSmithingRecipe> getSerializer() {
        return SlashBladeSmithingRecipe.SERIALIZER;
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.createFromOptionals(List.of(templateIngredient(), Optional.of(base), additionIngredient()));
    }

    @Override public Optional<Ingredient> templateIngredient() { return Optional.of(template); }
    @Override public Ingredient baseIngredient() { return base; }
    @Override public Optional<Ingredient> additionIngredient() { return Optional.of(addition); }

    public Identifier getOutputBlade() {
        return outputBlade;
    }
    
    private static final class Serializer {
        public static final MapCodec<SlashBladeSmithingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            BladeCraftingLookups.CODEC.forGetter(r -> r.lookups),
            Ingredient.CODEC.fieldOf("template").forGetter(SlashBladeSmithingRecipe::getTemplate),
            Ingredient.CODEC.fieldOf("base").forGetter(SlashBladeSmithingRecipe::getBase),
            Ingredient.CODEC.fieldOf("addition").forGetter(SlashBladeSmithingRecipe::getAddition),
            Identifier.CODEC.fieldOf("blade").forGetter(SlashBladeSmithingRecipe::getOutputBlade)
        ).apply(inst, (access, template, base, addition, blade) -> new SlashBladeSmithingRecipe(access, blade, blade, template, base, addition)));
        
        public static final StreamCodec<RegistryFriendlyByteBuf, SlashBladeSmithingRecipe> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());
    }
}
