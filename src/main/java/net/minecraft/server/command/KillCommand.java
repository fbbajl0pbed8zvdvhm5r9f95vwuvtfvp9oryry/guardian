package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import java.util.Collection;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class KillCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("kill")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("targets", EntityArgument.entities())
                        .executes(commandContext -> kill(commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets")))
                )
        );
    }

    private static int kill(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection) {
        for (Entity entity : collection) {
            entity.discard();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.kill.success.single", collection.iterator().next().getDisplayName()), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.kill.success.multiple", collection.size()), true);
        }

        return collection.size();
    }
}

