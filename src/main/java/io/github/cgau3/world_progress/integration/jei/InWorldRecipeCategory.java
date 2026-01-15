package io.github.cgau3.world_progress.integration.jei;

import dev.anvilcraft.lib.init.reicpe.LibRecipeTriggers;
import dev.anvilcraft.lib.init.reicpe.LibRecipeTypes;
import dev.anvilcraft.lib.recipe.InWorldRecipe;
import dev.anvilcraft.lib.recipe.component.BlockStatePredicate;
import dev.anvilcraft.lib.recipe.component.ChanceItemStack;
import dev.anvilcraft.lib.recipe.component.ItemIngredientPredicate;
import dev.anvilcraft.lib.recipe.component.ItemPredicate;
import dev.anvilcraft.lib.recipe.outcome.ChooseOneOutcome;
import dev.anvilcraft.lib.recipe.outcome.IRecipeOutcome;
import dev.anvilcraft.lib.recipe.outcome.ProduceExplosion;
import dev.anvilcraft.lib.recipe.outcome.SetBlock;
import dev.anvilcraft.lib.recipe.outcome.SpawnItem;
import dev.anvilcraft.lib.recipe.predicate.IRecipePredicate;
import dev.anvilcraft.lib.recipe.predicate.block.HasBlock;
import dev.anvilcraft.lib.recipe.predicate.block.HasBlockIngredient;
import dev.anvilcraft.lib.recipe.predicate.item.HasItem;
import dev.anvilcraft.lib.recipe.predicate.item.HasItemIngredient;
import io.github.cgau3.world_progress.api.WorldProgressAPI;
import io.github.cgau3.world_progress.core.CompletedProgress;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InWorldRecipeCategory implements IRecipeCategory<RecipeHolder<InWorldRecipe>> {
    public static final int WIDTH = 162;
    public static final int HEIGHT = 162;

    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable arrow;
    private final Component title;

    public InWorldRecipeCategory(IGuiHelper helper) {
        slot = helper.getSlotDrawable();
        icon = helper.createDrawableItemStack(new ItemStack(Blocks.SCULK_SHRIEKER.asItem()));
        arrow = helper.getRecipeArrow();
        title = Component.translatable("jei.world_progress.category.in_world_recipe");
    }

    @Override
    public @NotNull RecipeType<RecipeHolder<InWorldRecipe>> getRecipeType() {
        return WorldProgressJeiPlugin.IN_WORLD_RECIPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return title;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
        @NotNull IRecipeLayoutBuilder builder,
        @NotNull RecipeHolder<InWorldRecipe> recipeHolder,
        @NotNull IFocusGroup focuses
    ) {
        List<ItemPredicate> itemInputs = new ArrayList<>();
        List<ItemIngredientPredicate> itemIngredientInputs = new ArrayList<>();
        List<BlockStatePredicate> blockInputs = new ArrayList<>();

        List<IRecipePredicate<?>> allPredicates = new ArrayList<>();
        allPredicates.addAll(recipeHolder.value().conflicting());
        allPredicates.addAll(recipeHolder.value().nonConflicting());
        for (IRecipePredicate<?> predicate : allPredicates) {
            if (
                Objects.equals(
                    predicate.getType().getId(),
                    ResourceLocation.fromNamespaceAndPath("anvilcraft", "has_cauldron")
                )
            ) {
                blockInputs.add(
                    BlockStatePredicate.builder().of(Blocks.CAULDRON).build()
                );
                continue;
            }
            switch (predicate) {
                case HasItem hasItem -> itemInputs.add(hasItem.getItem());
                case HasItemIngredient hasItemIngredient -> itemIngredientInputs.add(hasItemIngredient.getItem());
                case HasBlock hasBlock -> blockInputs.add(hasBlock.getPredicate());
                case HasBlockIngredient hasBlockIngredient -> blockInputs.add(hasBlockIngredient.getPredicate());
                default -> {}
            }
        }

        int inputSize = itemInputs.size() + itemIngredientInputs.size() + blockInputs.size();
        List<ItemIngredientPredicate> mergedIngredients = new ArrayList<>();
        for (ItemPredicate itemPredicate : itemInputs) {
            if (itemPredicate.count().min().isEmpty()) continue;
            ItemIngredientPredicate p = new ItemIngredientPredicate(
                itemPredicate.items(),
                itemPredicate.count().min().get(),
                DataComponentPredicate.EMPTY,
                Map.of()
            );
            mergedIngredients.add(p);
        }
        mergedIngredients.addAll(itemIngredientInputs);
        for (BlockStatePredicate blockStatePredicate : blockInputs) {
            List<Holder<Item>> itemList = new ArrayList<>();
            for (int i = 0; i < blockStatePredicate.getBlocks().size(); i++) {
                itemList.add(
                    Holder.direct(
                        blockStatePredicate.getBlocks().get(i).value().asItem()
                    )
                );
            }
            HolderSet<Item> items = HolderSet.direct(itemList);
            ItemIngredientPredicate p = new ItemIngredientPredicate(
                Optional.of(items),
                1,
                DataComponentPredicate.EMPTY,
                Map.of()
            );
            mergedIngredients.add(p);
        }

        List<IRecipeOutcome<?>> outcomes = new ArrayList<>(recipeHolder.value().outcomes());
        List<Object> mixedOutcomes = new ArrayList<>();
        for (IRecipeOutcome<?> outcome : outcomes) {
            recursiveDealWithOutComes(outcome, mixedOutcomes);
        }
        List<String> stringOutcomes = new ArrayList<>();
        List<ChanceItemStack> itemOutcomes = new ArrayList<>();
        for (Object outcome : mixedOutcomes) {
            if (outcome instanceof ChanceItemStack itemStack) {
                itemOutcomes.add(itemStack);
            } else if (outcome instanceof String string) {
                stringOutcomes.add(string);
            }
        }

        int startX = 1;
        int startY = 6;
        for (int index = 0; index < inputSize; index++) {
            if (index > 12) break;
            int row = index / 3;
            int col = index % 3;
            addSlotWithCount(builder, startX + 19 * col, startY + 19 * row, mergedIngredients.get(index));
        }

        startX = 107;
        startY = 6 + 8 * stringOutcomes.size();
        for (int index = 0; index < itemOutcomes.size(); index++) {
            if (index > 12) break;
            int row = index / 3;
            int col = index % 3;
            ChanceItemStack stack = itemOutcomes.get(index);
            ItemStack itemStack = stack.stack().copy();
            if (stack.count() instanceof ConstantValue) {
                itemStack.setCount(stack.getMaxCount());
            }
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.OUTPUT, startX + 19 * col, startY + 19 * row)
                .addItemStack(itemStack);
            //JeiRecipeUtil.addTooltips(slot, stack.getMaxCount(), stack.count());
        }
    }

    public static void recursiveDealWithOutComes(IRecipeOutcome<?> outcome, List<Object> outcomeContentList) {
        switch (outcome) {
            case SpawnItem spawnItem -> outcomeContentList.add(
                ChanceItemStack.of(spawnItem.item(), spawnItem.count())
            );
            case SetBlock setBlock -> outcomeContentList.add(
                ChanceItemStack.of(setBlock.state().getBlock().asItem().getDefaultInstance(), 1)
            );
            case ChooseOneOutcome chooseOneOutcome -> {
                for (ChooseOneOutcome.Choice choice : chooseOneOutcome.choices()) {
                    recursiveDealWithOutComes(choice.outcome(), outcomeContentList);
                }
            }
            default -> {
                ResourceLocation id = outcome.getType().getId();
                if (id == null) break;
                String key = "outcome.in_world_recipe." + id.getNamespace() + "." + id.getPath();
                outcomeContentList.add(
                    Component.translatableWithFallback(key, id.toString()).getString()
                );
            }
        }
    }

    public static void addSlotWithCount(
        IRecipeLayoutBuilder builder,
        int slotX,
        int slotY,
        ItemIngredientPredicate entry
    ) {
        IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT, slotX, slotY);
        slot.addIngredients(Ingredient.of(entry.getItems()));
    }

    public static void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        //Do Nothing since it does not include a same catalyst
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        List<RecipeHolder<InWorldRecipe>> inWorldRecipes = new ArrayList<>(
            Objects.requireNonNull(Minecraft.getInstance().getConnection())
                .getRecipeManager()
                .getAllRecipesFor(LibRecipeTypes.IN_WORLD_RECIPE.get())
            );
        inWorldRecipes.removeIf(recipe -> recipe.value().getType() != LibRecipeTypes.IN_WORLD_RECIPE.get());
        registration.addRecipes(
            WorldProgressJeiPlugin.IN_WORLD_RECIPE,
            inWorldRecipes
        );
    }

    @Override
    public void draw(
        RecipeHolder<InWorldRecipe> recipeHolder,
        @NotNull IRecipeSlotsView recipeSlotsView,
        @NotNull GuiGraphics guiGraphics,
        double mouseX,
        double mouseY) {
        InWorldRecipe recipe = recipeHolder.value();
        arrow.draw(guiGraphics, 75, 80);

        List<IRecipePredicate<?>> allPredicates = new ArrayList<>();
        allPredicates.addAll(recipeHolder.value().conflicting());
        allPredicates.addAll(recipeHolder.value().nonConflicting());
        List<ResourceLocation> completedProgresses = new ArrayList<>();
        List<String> otherPredicates = new ArrayList<>();
        for (IRecipePredicate<?> predicate : allPredicates) {
            if (
                Objects.equals(
                    predicate.getType().getId(),
                    ResourceLocation.fromNamespaceAndPath("anvilcraft", "has_cauldron")
                )
            ) continue;
            switch (predicate) {
                case HasItem ignored3 -> {}
                case HasItemIngredient ignored2 -> {}
                case HasBlock ignored1 -> {}
                case HasBlockIngredient ignored -> {}
                case CompletedProgress completedProgress -> completedProgresses.add(completedProgress.progressId);
                default -> {
                    ResourceLocation id = predicate.getType().getId();
                    if (id == null) continue;
                    String key = "predicate.in_world_recipe." + id.getNamespace() + "." + id.getPath();
                    otherPredicates.add(
                        Component.translatableWithFallback(key, id.toString()).getString()
                    );
                }
            }
        }

        List<IRecipeOutcome<?>> outcomes = new ArrayList<>(recipeHolder.value().outcomes());
        List<Object> mixedOutcomes = new ArrayList<>();
        for (IRecipeOutcome<?> outcome : outcomes) {
            recursiveDealWithOutComes(outcome, mixedOutcomes);
        }
        List<String> stringOutcomes = new ArrayList<>();
        for (Object outcome : mixedOutcomes) {
            if (outcome instanceof String string) {
                stringOutcomes.add(string);
            }
        }

        int startX = 1;
        int startY = 5;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 3; j++) {
                slot.draw(guiGraphics, startX + j * 19, startY + i * 19);
            }
        }

        startX = 107;
        startY = 5 + 8 * stringOutcomes.size();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 3; j++) {
                slot.draw(guiGraphics, startX + j * 19, startY + i * 19);
            }
        }

        startX = 1;
        startY = 82;
        int index = 0;
        for (index = 0; index < completedProgresses.size(); index++) {
            guiGraphics.drawString(
                Minecraft.getInstance().font,
                Component.translatable("jei.world_progress.text.need_world_progress").getString()
                    + WorldProgressAPI.getProgressString(completedProgresses.get(index)),
                startX,
                startY + index * 5,
                0xFF505050,
                false
            );
        }
        startY = startY + index * 8;
        for (index = 0; index < otherPredicates.size(); index++) {
            guiGraphics.drawString(
                Minecraft.getInstance().font,
                String.valueOf(otherPredicates.get(index)),
                startX,
                startY + index * 5,
                0xFF505050,
                false
            );
        }

        startX = 107;
        startY = 5;
        for (index = 0; index < stringOutcomes.size(); index++) {
            guiGraphics.drawString(
                Minecraft.getInstance().font,
                stringOutcomes.get(index),
                startX,
                startY + index * 8,
                0xFF505050,
                false
            );
        }

        //the trigger of the recipe
        ResourceLocation triggerId = recipe.trigger().getId();
        if (triggerId != null) {
            String triggerKey = "trigger.in_world_recipe." + triggerId.getNamespace() + "." + triggerId.getPath();
            guiGraphics.drawString(
                Minecraft.getInstance().font,
                Component.translatableWithFallback(
                    triggerKey,
                    String.valueOf(triggerId)
                ),
                60,
                70,
                0xFF050505,
                false
            );
        }

    }
}
