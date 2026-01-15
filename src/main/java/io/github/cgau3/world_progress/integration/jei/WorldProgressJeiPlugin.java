package io.github.cgau3.world_progress.integration.jei;

import dev.anvilcraft.lib.recipe.InWorldRecipe;
import io.github.cgau3.world_progress.WorldProgress;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.NotNull;

import static mezz.jei.api.recipe.RecipeType.createRecipeHolderType;

@JeiPlugin
public class WorldProgressJeiPlugin implements IModPlugin {
    public static final RecipeType<RecipeHolder<InWorldRecipe>> IN_WORLD_RECIPE =
        createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(WorldProgress.MOD_ID, "in_world_recipe"));

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(WorldProgress.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        InWorldRecipeCategory.registerRecipes(registration);
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        InWorldRecipeCategory.registerRecipeCatalysts(registration);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IJeiHelpers jeiHelpers = registration.getJeiHelpers();
        IGuiHelper guiHelper = jeiHelpers.getGuiHelper();

        registration.addRecipeCategories(new InWorldRecipeCategory(guiHelper));
    }

}
