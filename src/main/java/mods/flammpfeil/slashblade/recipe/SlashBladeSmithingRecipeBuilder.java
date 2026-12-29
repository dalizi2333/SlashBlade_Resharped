package mods.flammpfeil.slashblade.recipe;

import net.minecraft.world.item.crafting.Recipe;

import net.minecraft.core.registries.Registries;

import net.minecraft.resources.ResourceKey;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.LinkedHashMap;
import java.util.Map;

public class SlashBladeSmithingRecipeBuilder {

    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final RecipeCategory category;
    private final Identifier result;
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

    public SlashBladeSmithingRecipeBuilder(Ingredient template, Ingredient base,
                                            Ingredient addition, RecipeCategory category, Identifier result) {
        this.category = category;
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.result = result;
    }

    public static SlashBladeSmithingRecipeBuilder smithing(Ingredient template, Ingredient base,
                                                             Ingredient addition, RecipeCategory category, Identifier result) {
        return new SlashBladeSmithingRecipeBuilder(template, base, addition,
                category, result);
    }

    public SlashBladeSmithingRecipeBuilder unlocks(String name, Criterion<?> trigger) {
        this.criteria.put(name, trigger);
        this.advancement.addCriterion(name, trigger);
        return this;
    }

    public void save(RecipeOutput output, String name) {
        this.save(output, Identifier.parse(name));
    }

    public void save(RecipeOutput output, Identifier id) {
        save(output, ResourceKey.create(Registries.RECIPE, id));
    }

    public void save(RecipeOutput output, ResourceKey<Recipe<?>> key) {
        var id = key.identifier();
        this.ensureValid(id);
        Advancement.Builder advancementBuilder = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(key))
                .rewards(AdvancementRewards.Builder.recipe(key))
                .requirements(AdvancementRequirements.Strategy.OR);
        this.criteria.forEach(advancementBuilder::addCriterion);

        SlashBladeSmithingRecipe recipe = new SlashBladeSmithingRecipe(
                id, this.result, this.template, this.base, this.addition
        );

        output.accept(key, recipe, advancementBuilder.build(
                id.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    private void ensureValid(Identifier id) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }
    }
}
