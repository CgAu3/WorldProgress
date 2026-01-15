package io.github.cgau3.world_progress.core;

import com.mojang.brigadier.CommandDispatcher;
import io.github.cgau3.world_progress.api.WorldProgressAPI;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class WorldProgressCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("worldprogress")
                .requires(cs -> cs.hasPermission(2))
                .then(Commands.literal("list")
                    .executes(ctx -> list(ctx.getSource()))
                )
                .then(Commands.literal("test")
                    .then(Commands.argument("id", ResourceLocationArgument.id())
                        .executes(ctx -> test(ctx.getSource(),
                            ResourceLocationArgument.getId(ctx, "id")))
                    )
                )
                .then(Commands.literal("achieve")
                    .then(Commands.argument("id", ResourceLocationArgument.id())
                        .executes(ctx -> achieve(ctx.getSource(),
                            ResourceLocationArgument.getId(ctx, "id")))
                    )
                )
                .then(Commands.literal("remove")
                    .then(Commands.argument("id", ResourceLocationArgument.id())
                        .executes(ctx -> remove(ctx.getSource(),
                            ResourceLocationArgument.getId(ctx, "id")))
                    )
                )
        );
    }

    private static int list(CommandSourceStack source) {
        WorldProgressData wpd = WorldProgressData.get(source.getServer());
        source.sendSuccess(
            () -> Component.nullToEmpty(
                wpd.progress.stream()
                .map(WorldProgressAPI::getProgressString)
                .reduce((a, b) -> a + ", " + b)
                .map(s -> Component.translatable("command.world_progress.list_contains").getString() + s)
                .orElse(Component.translatable("command.world_progress.list_empty").getString())
            ), false
        );
        return 1;
    }

    private static int test(CommandSourceStack source, ResourceLocation id) {
        if (WorldProgressAPI.testProgress(source.getServer(), id)) {
            source.sendSuccess(
                () -> Component.translatable(
                    "command.world_progress.test_true",
                    WorldProgressAPI.getProgressString(id)
                )
                , false
            );
        }
        else {
            source.sendSuccess(
                () -> Component.translatable(
                    "command.world_progress.test_false",
                    WorldProgressAPI.getProgressString(id)
                )
                , false
            );
        }
        return 1;
    }

    private static int achieve(CommandSourceStack source, ResourceLocation id) {
        if(WorldProgressAPI.achieveProgress(source.getServer(), id)) {
            source.sendSuccess(() -> Component.translatable(
                "command.world_progress.achieve",
                WorldProgressAPI.getProgressString(id)
            ), false);
        }
        else {
            source.sendSuccess(
                () -> Component.translatable("command.world_progress.achieve_fail", WorldProgressAPI.getProgressString(id)), true
            );
        }
        return 1;
    }

    private static int remove(CommandSourceStack source, ResourceLocation id) {
        if (WorldProgressAPI.removeProgress(source.getServer(), id)){
            source.sendSuccess(() -> Component.translatable("command.world_progress.remove", WorldProgressAPI.getProgressString(id)), false);
        }
        else {
            source.sendSuccess(
                () -> Component.translatable("command.world_progress.remove_fail", WorldProgressAPI.getProgressString(id)), true
            );
        }
        return 1;
    }
}
