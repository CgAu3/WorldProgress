package io.github.cgau3.world_progress.core;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.anvilcraft.lib.recipe.predicate.IRecipePredicate;
import dev.anvilcraft.lib.recipe.util.InWorldRecipeContext;
import io.github.cgau3.world_progress.init.ModRecipePredicateTypes;
import lombok.Getter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

@Getter
public class CompletedProgress implements IRecipePredicate<CompletedProgress> {

    public ResourceLocation progressId;

    public CompletedProgress(ResourceLocation progressId) {
        this.progressId = progressId;
    }

    @Override
    public @NotNull Type getType() {
        return ModRecipePredicateTypes.COMPELTED_PROGRESS.get();
    }

    @Override
    public boolean test(InWorldRecipeContext inWorldRecipeContext) {
        WorldProgressData wpd = WorldProgressData.get(inWorldRecipeContext.getLevel().getServer());
        return wpd.test(progressId);
    }

    public static class Type implements IRecipePredicate.Type<CompletedProgress> {
        public final MapCodec<CompletedProgress> codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("progress_id").forGetter(CompletedProgress::getProgressId)
            ).apply(instance, CompletedProgress::new)
        );

        public final StreamCodec<RegistryFriendlyByteBuf, CompletedProgress> mapCodec = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            CompletedProgress::getProgressId,
            CompletedProgress::new
        );

        @Override
        public @NotNull MapCodec<CompletedProgress> codec() {
            return this.codec;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, CompletedProgress> streamCodec() {
            return this.mapCodec;
        }
    }
}
