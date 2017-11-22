package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class FunctionCommand {
    private static final SuggestionProvider<CommandSourceStack> SUGGESTIONS = (commandContext, suggestionsBuilder) -> net.minecraft.command.SuggestionProvider.suggestResource(
        commandContext.getSource().getServer().getFunctions().getFunctions().keySet(), suggestionsBuilder
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("function")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("name", IdentifierArgument.identifier())
                        .suggests(SUGGESTIONS)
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

