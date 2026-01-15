package io.github.cgau3.world_progress.init;

import dev.anvilcraft.lib.init.LibRegistries;
import dev.anvilcraft.lib.recipe.predicate.IRecipePredicate;
import io.github.cgau3.world_progress.WorldProgress;
import io.github.cgau3.world_progress.core.CompletedProgress;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipePredicateTypes {
    public static final DeferredRegister<IRecipePredicate.Type<?>> PREDICATE_TYPE = DeferredRegister
        .create(LibRegistries.PREDICATE_TYPE_REGISTRY, WorldProgress.MOD_ID);

    public static final DeferredHolder<IRecipePredicate.Type<?>, CompletedProgress.Type> COMPELTED_PROGRESS =
        PREDICATE_TYPE.register(
        "complete_progress",
            CompletedProgress.Type::new
        );
}
