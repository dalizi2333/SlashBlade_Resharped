package mods.flammpfeil.slashblade.data;

import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.data.builtin.SlashBladeBuiltInRegistry;
import mods.flammpfeil.slashblade.data.tag.SlashBladeItemTags;
import mods.flammpfeil.slashblade.item.SwordType;
import mods.flammpfeil.slashblade.recipe.RequestDefinition;
import mods.flammpfeil.slashblade.recipe.SlashBladeIngredient;
import mods.flammpfeil.slashblade.recipe.SlashBladeShapedRecipeBuilder;
import mods.flammpfeil.slashblade.recipe.SlashBladeSmithingRecipeBuilder;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
import mods.flammpfeil.slashblade.registry.slashblade.EnchantmentDefinition;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public class SlashBladeRecipeProvider extends RecipeProvider {
    public static final class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new SlashBladeRecipeProvider(registries, output);
        }

        @Override public String getName() { return "SlashBlade recipes"; }
    }

    private SlashBladeRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        SlashBladeSmithingRecipeBuilder
            .smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                SlashBladeIngredient.of(RequestDefinition.Builder.newInstance()
                    .name(SlashBladeBuiltInRegistry.RODAI_DIAMOND.identifier()).build()),
                tag(Tags.Items.INGOTS_NETHERITE), RecipeCategory.COMBAT,
                SlashBladeBuiltInRegistry.RODAI_NETHERITE.identifier())
            .unlocks(getHasName(Items.NETHERITE_INGOT), has(Tags.Items.INGOTS_NETHERITE))
            .save(output, SlashBlade.prefix("rodai_netherite_smithing"));
        
        shaped(RecipeCategory.COMBAT, SlashBladeItems.SLASHBLADE_WOOD.get()).pattern("  L")
            .pattern(" L ").pattern("B  ").define('B', Items.WOODEN_SWORD).define('L', tag(ItemTags.LOGS))
            .unlockedBy(getHasName(Items.WOODEN_SWORD), has(Items.WOODEN_SWORD)).save(output);
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeItems.SLASHBLADE_BAMBOO.get()).pattern("  L").pattern(" L ")
            .pattern("B  ").define('B', SlashBladeItems.SLASHBLADE_WOOD.get())
            .define('L', tag(SlashBladeItemTags.BAMBOO)).unlockedBy(getHasName(SlashBladeItems.SLASHBLADE_WOOD.get()),
                has(SlashBladeItems.SLASHBLADE_WOOD.get()))
            .save(output);
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()).pattern(" EI")
            .pattern("SBD").pattern("PS ").define('B', SlashBladeItems.SLASHBLADE_BAMBOO.get())
            .define('I', tag(Tags.Items.INGOTS_IRON)).define('S', tag(Tags.Items.STRINGS)).define('P', Items.PAPER)
            .define('E', Items.EGG).define('D', tag(Tags.Items.DYES_BLACK))
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE_BAMBOO.get()),
                has(SlashBladeItems.SLASHBLADE_BAMBOO.get()))
            .save(output);
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeItems.SLASHBLADE_WHITE.get()).pattern("  L").pattern(" L ")
            .pattern("BG ").define('B', SlashBladeItems.SLASHBLADE_WOOD.get())
            .define('L', SlashBladeItems.PROUDSOUL_INGOT.get()).define('G', tag(Tags.Items.INGOTS_GOLD))
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE_WOOD.get()),
                has(SlashBladeItems.SLASHBLADE_WOOD.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.YAMATO.identifier()).pattern("PPP").pattern("PBP")
            .pattern("PPP")
            .define('B',
                SlashBladeIngredient.of(RequestDefinition.Builder.newInstance()
                    .name(SlashBladeBuiltInRegistry.YAMATO.identifier()).addSwordType(SwordType.BROKEN)
                    .addSwordType(SwordType.SEALED).build()))
            .define('P', SlashBladeItems.PROUDSOUL_SPHERE.get())
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE.get()), has(SlashBladeItems.SLASHBLADE.get()))
            .save(output, SlashBlade.prefix("yamato_fix"));
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeItems.SLASHBLADE.get()).pattern(" EI").pattern("PBD")
            .pattern("SI ")
            .define('B',
                SlashBladeIngredient.of(SlashBladeItems.SLASHBLADE_WHITE.get(),
                    RequestDefinition.Builder.newInstance().addSwordType(SwordType.BROKEN).build()))
            .define('I', tag(Tags.Items.INGOTS_GOLD)).define('S', tag(Tags.Items.STRINGS)).define('P', tag(Tags.Items.DYES_BLUE))
            .define('E', tag(Tags.Items.RODS_BLAZE)).define('D', tag(Tags.Items.STORAGE_BLOCKS_COAL))
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE_WHITE.get()),
                has(SlashBladeItems.SLASHBLADE_WHITE.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.RUBY.identifier()).pattern("DPI").pattern("PB ")
            .pattern("S  ")
            .define('B',
                SlashBladeIngredient.of(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get(),
                    RequestDefinition.Builder.newInstance().addSwordType(SwordType.BROKEN).build()))
            .define('I', SlashBladeItems.PROUDSOUL.get()).define('S', tag(Tags.Items.STRINGS))
            .define('P', SlashBladeItems.PROUDSOUL_INGOT.get()).define('D', tag(Tags.Items.DYES_RED))
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()),
                has(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.FOX_BLACK.identifier()).pattern(" EF")
            .pattern("BCS").pattern("WQ ").define('W', tag(Tags.Items.CROPS_WHEAT)).define('Q', Items.QUARTZ_BLOCK)
            .define('B', Items.BLAZE_POWDER).define('S', SlashBladeItems.PROUDSOUL_CRYSTAL.get())
            .define('E', tag(Tags.Items.OBSIDIANS)).define('F', tag(Tags.Items.FEATHERS))
            .define('C', SlashBladeIngredient.of(RequestDefinition.Builder.newInstance()
                .name(SlashBladeBuiltInRegistry.RUBY.identifier())
                .addEnchantment(new EnchantmentDefinition(getEnchantmentID(Enchantments.SMITE), 1)).build()))
            
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()),
                has(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.FOX_WHITE.identifier()).pattern(" EF")
            .pattern("BCS").pattern("WQ ").define('W', tag(Tags.Items.CROPS_WHEAT)).define('Q', Items.QUARTZ_BLOCK)
            .define('B', Items.BLAZE_POWDER).define('S', SlashBladeItems.PROUDSOUL_CRYSTAL.get())
            .define('E', tag(Tags.Items.OBSIDIANS)).define('F', tag(Tags.Items.FEATHERS))
            .define('C', SlashBladeIngredient.of(RequestDefinition.Builder.newInstance()
                .name(SlashBladeBuiltInRegistry.RUBY.identifier())
                
                .addEnchantment(new EnchantmentDefinition(getEnchantmentID(Enchantments.LOOTING), 1)).build()))
            
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()),
                has(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.MURAMASA.identifier()).pattern("SSS")
            .pattern("SBS").pattern("SSS")
            .define('B',
                SlashBladeIngredient
                    .of(RequestDefinition.Builder.newInstance().proudSoul(10000).refineCount(20).build()))
            .define('S', Ingredient.of(SlashBladeItems.PROUDSOUL_SPHERE.get()))
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE.get()), has(SlashBladeItems.SLASHBLADE.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.TAGAYASAN.identifier()).pattern("SES")
            .pattern("DBD").pattern("SES")
            .define('B', SlashBladeIngredient.of(SlashBladeItems.SLASHBLADE_WOOD.get(),
                RequestDefinition.Builder.newInstance()
                    .addEnchantment(new EnchantmentDefinition(getEnchantmentID(Enchantments.UNBREAKING), 1))
                    .proudSoul(1000).refineCount(10).build()))
            .define('S', Ingredient.of(SlashBladeItems.PROUDSOUL_SPHERE.get()))
            .define('E', Ingredient.of(Items.ENDER_EYE)).define('D', Ingredient.of(Items.ENDER_PEARL))
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE_WOOD.get()),
                has(SlashBladeItems.SLASHBLADE_WOOD.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.AGITO.identifier()).pattern(" S ").pattern("SBS")
            .pattern(" S ")
            .define('B',
                SlashBladeIngredient.of(RequestDefinition.Builder.newInstance()
                    .name(SlashBladeBuiltInRegistry.AGITO_RUST.identifier()).killCount(100).build()))
            .define('S', Ingredient.of(SlashBladeItems.PROUDSOUL.get()))
            .unlockedBy(getHasName(SlashBladeItems.PROUDSOUL.get()), has(SlashBladeItems.PROUDSOUL.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.OROTIAGITO_SEALED.identifier()).pattern(" S ")
            .pattern("SBS").pattern(" S ")
            .define('B',
                SlashBladeIngredient.of(RequestDefinition.Builder.newInstance()
                    .name(SlashBladeBuiltInRegistry.OROTIAGITO_RUST.identifier()).killCount(100).build()))
            .define('S', Ingredient.of(SlashBladeItems.PROUDSOUL.get()))
            .unlockedBy(getHasName(SlashBladeItems.PROUDSOUL.get()), has(SlashBladeItems.PROUDSOUL.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.OROTIAGITO.identifier()).pattern("PSP")
            .pattern("SBS").pattern("PSP")
            .define('B',
                SlashBladeIngredient.of(RequestDefinition.Builder.newInstance()
                    .name(SlashBladeBuiltInRegistry.OROTIAGITO_SEALED.identifier()).killCount(1000)
                    .proudSoul(1000).refineCount(10).build()))
            .define('P', Ingredient.of(SlashBladeItems.PROUDSOUL.get()))
            .define('S', Ingredient.of(SlashBladeItems.PROUDSOUL_SPHERE.get()))
            .unlockedBy(getHasName(SlashBladeItems.PROUDSOUL_SPHERE.get()),
                has(SlashBladeItems.PROUDSOUL_SPHERE.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.DOUTANUKI.identifier()).pattern("  P")
            .pattern(" B ").pattern("P  ")
            .define('B',
                SlashBladeIngredient.of(RequestDefinition.Builder.newInstance()
                    .name(SlashBladeBuiltInRegistry.SABIGATANA.identifier()).killCount(100).proudSoul(1000)
                    .refineCount(10).build()))
            .define('P', Ingredient.of(SlashBladeItems.PROUDSOUL_SPHERE.get()))
            .unlockedBy(getHasName(SlashBladeItems.PROUDSOUL_SPHERE.get()),
                has(SlashBladeItems.PROUDSOUL_SPHERE.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.SABIGATANA.identifier()).pattern("  P")
            .pattern(" P ").pattern("B  ")
            .define('B',
                SlashBladeIngredient.of(RequestDefinition.Builder.newInstance()
                    .name(SlashBladeBuiltInRegistry.SABIGATANA.identifier()).addSwordType(SwordType.BROKEN)
                    .addSwordType(SwordType.SEALED).build()))
            .define('P', Ingredient.of(SlashBladeItems.PROUDSOUL_INGOT.get()))
            .unlockedBy(getHasName(SlashBladeItems.PROUDSOUL_INGOT.get()),
                has(SlashBladeItems.PROUDSOUL_INGOT.get()))
            .save(output);
        
        SlashBladeShapedRecipeBuilder.shaped(SlashBladeBuiltInRegistry.TUKUMO.identifier()).pattern("ESD").pattern("RBL")
            .pattern("ISG").define('D', tag(Tags.Items.STORAGE_BLOCKS_DIAMOND))
            .define('L', tag(Tags.Items.STORAGE_BLOCKS_LAPIS)).define('G', tag(Tags.Items.STORAGE_BLOCKS_GOLD))
            .define('I', tag(Tags.Items.STORAGE_BLOCKS_IRON)).define('R', tag(Tags.Items.STORAGE_BLOCKS_REDSTONE))
            .define('E', tag(Tags.Items.STORAGE_BLOCKS_EMERALD))
            .define('B',
                SlashBladeIngredient.of(RequestDefinition.Builder.newInstance()
                    .addEnchantment(
                        new EnchantmentDefinition(getEnchantmentID(Enchantments.FIRE_ASPECT), 1))
                    .build()))
            .define('S', Ingredient.of(SlashBladeItems.PROUDSOUL_SPHERE.get()))
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE.get()), has(SlashBladeItems.SLASHBLADE.get()))
            .save(output);
        
        rodaiRecipe(SlashBladeBuiltInRegistry.RODAI_WOODEN.identifier(), Items.WOODEN_SWORD, output);
        rodaiRecipe(SlashBladeBuiltInRegistry.RODAI_STONE.identifier(), Items.STONE_SWORD, output);
        rodaiRecipe(SlashBladeBuiltInRegistry.RODAI_IRON.identifier(), Items.IRON_SWORD, output);
        rodaiRecipe(SlashBladeBuiltInRegistry.RODAI_GOLDEN.identifier(), Items.GOLDEN_SWORD, output);
        rodaiAdvRecipe(SlashBladeBuiltInRegistry.RODAI_DIAMOND.identifier(), Items.DIAMOND_SWORD, output);
        rodaiAdvRecipe(SlashBladeBuiltInRegistry.RODAI_NETHERITE.identifier(), Items.NETHERITE_SWORD, output);
    }
    
    private void rodaiRecipe(Identifier rodai, ItemLike sword, RecipeOutput output) {
        SlashBladeShapedRecipeBuilder.shaped(rodai).pattern("  P").pattern(" B ").pattern("WS ").define('B',
                SlashBladeIngredient.of(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get(),
                    RequestDefinition.Builder.newInstance().killCount(100).addSwordType(SwordType.BROKEN).build()))
            .define('W', Ingredient.of(sword)).define('S', tag(Tags.Items.STRINGS))
            .define('P', Ingredient.of(SlashBladeItems.PROUDSOUL_CRYSTAL.get()))
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()),
                has(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()))
            .save(output);
    }
    
    private void rodaiAdvRecipe(Identifier rodai, ItemLike sword, RecipeOutput output) {
        SlashBladeShapedRecipeBuilder.shaped(rodai).pattern("  P").pattern(" B ").pattern("WS ").define('B',
                SlashBladeIngredient.of(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get(),
                    RequestDefinition.Builder.newInstance().killCount(100).addSwordType(SwordType.BROKEN).build()))
            .define('W', Ingredient.of(sword)).define('S', tag(Tags.Items.STRINGS))
            .define('P', Ingredient.of(SlashBladeItems.PROUDSOUL_TRAPEZOHEDRON.get()))
            .unlockedBy(getHasName(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()),
                has(SlashBladeItems.SLASHBLADE_SILVERBAMBOO.get()))
            .save(output);
    }
    
    private Holder<Enchantment> getEnchantmentID(ResourceKey<Enchantment> enchantmentKey) {
        return this.registries.lookup(Registries.ENCHANTMENT).orElseThrow().getOrThrow(enchantmentKey);
    }
}
