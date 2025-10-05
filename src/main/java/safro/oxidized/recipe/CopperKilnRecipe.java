package safro.oxidized.recipe;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.*;
import net.minecraft.recipe.book.CookingRecipeCategory;
import net.minecraft.recipe.book.RecipeBookCategories;
import net.minecraft.recipe.book.RecipeBookCategory;
import net.minecraft.util.Identifier;
import safro.oxidized.registry.BlockRegistry;
import safro.oxidized.registry.ItemRegistry;

public class CopperKilnRecipe extends AbstractCookingRecipe {
    public CopperKilnRecipe(String group, CookingRecipeCategory category, Ingredient input, ItemStack output, float experience, int cookTime) {
        super(group, category, input, output, experience, cookTime);
    }

    @Override
    protected Item getCookerItem() {
        return BlockRegistry.COPPER_KILN.asItem();
    }

    @Override
    public RecipeType<CopperKilnRecipe> getType() {
        return BlockRegistry.COPPER_KILN_RECIPE_TYPE;
    }

    @Override
    public RecipeSerializer<CopperKilnRecipe> getSerializer() {
        return BlockRegistry.COPPER_KILN_RECIPE_SERIALIZER;
    }

    @Override
    public RecipeBookCategory getRecipeBookCategory() { //TODO : custom category
        return RecipeBookCategories.CRAFTING_BUILDING_BLOCKS;
    }
}