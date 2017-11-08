package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.command.argument.StatusEffectArgument;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class FunctionCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("function")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("name", StatusEffectArgument.effect())
                        .executes(commandContext -> run(commandContext.getSource(), IdentifierArgument.m_44499310(commandContext, "name")))
                )
        );
    }

    private static int run(CommandSourceStack commandSourceStack, CommandFunction commandFunction) {
        int i = commandSourceStack.getServer().getFunctions().run(commandFunction, commandSourceStack.silent().withMaxPermissions(2));
        commandSourceStack.sendSuccess(new TranslatableText("commands.function.success", i, commandFunction.getLocation()), true);
        return i;
    }
}

