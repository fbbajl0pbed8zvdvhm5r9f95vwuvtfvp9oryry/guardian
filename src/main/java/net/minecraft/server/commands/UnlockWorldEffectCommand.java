package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceSelectorArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.mines.WorldEffect;

public class UnlockWorldEffectCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher, CommandBuildContext commandBuildContext) {
        commandDispatcher.register(
            Commands.literal("unlock_world_effect")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(
                    Commands.argument("effect", ResourceSelectorArgument.resourceSelector(commandBuildContext, Registries.WORLD_EFFECT))
                        .executes(
                            commandContext -> unlock(
                                commandContext.getSource(), ResourceSelectorArgument.getSelectedResources(commandContext, "effect", Registries.WORLD_EFFECT)
                            )
                        )
                )
        );
    }

    private static int unlock(CommandSourceStack commandSourceStack, Collection<Holder.Reference<WorldEffect>> collection) throws CommandSyntaxException {
        collection.forEach(reference -> commandSourceStack.getLevel().unlockEffect(reference.value()));
        return 1;
    }
}

