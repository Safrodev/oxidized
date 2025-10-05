package safro.oxidized.rei;

import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.plugin.common.displays.cooking.DefaultCookingDisplay;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.util.Identifier;
import safro.oxidized.recipe.CopperKilnRecipe;

import java.util.List;
import java.util.Optional;

public class KilnSmeltingDisplay extends DefaultCookingDisplay {
    public static DisplaySerializer<KilnSmeltingDisplay> SERIALIZER = serializer(KilnSmeltingDisplay::new);

    public KilnSmeltingDisplay(RecipeEntry<CopperKilnRecipe> recipe) {
        super(recipe);
    }

    public KilnSmeltingDisplay(List<EntryIngredient> input, List<EntryIngredient> output, Optional<Identifier> id, float xp, double cookTime) {
        super(input, output, id, xp, cookTime);
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return OxidizedREIPlugin.KILN_SMELTING;
    }

    @Override
    public DisplaySerializer<? extends Display> getSerializer() {
        return SERIALIZER;
    }
}