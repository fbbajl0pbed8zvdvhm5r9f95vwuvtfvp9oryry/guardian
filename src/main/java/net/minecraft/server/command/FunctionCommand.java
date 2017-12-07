package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import net.minecraft.command.argument.FunctionArgument;
import net.minecraft.server.FunctionManager;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class FunctionCommand {
    public static final SuggestionProvider<CommandSourceStack> SUGGESTIONS = (commandContext, suggestionsBuilder) -> {
        FunctionManager functionManager = commandContext.getSource().getServer().getFunctions();
        net.minecraft.command.SuggestionProvider.suggestResource(functionManager.getFunctionTags().getKeys(), suggestionsBuilder, "#");
        return net.minecraft.command.SuggestionProvider.suggestResource(functionManager.getFunctions().keySet(), suggestionsBuilder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("function")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("name", FunctionArgument.functions())
                        .suggests(SUGGESTIONS)
                        .executes(commandContext -> run(commandContext.getSource(), FunctionArgument.getFunctions(commandContext, "name")))
                )
        );
    }

    private static int run(CommandSourceStack commandSourceStack, Collection<CommandFunction> collection) {
        int i = 0;

        for (CommandFunction commandFunction : collection) {
            i += commandSourceStack.getServer().getFunctions().run(commandFunction, commandSourceStack.silent().withMaxPermissions(2));
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.function.success.single", i, collection.iterator().next().getLocation()), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.function.success.multiple", i, collection.size()), true);
        }

        return i;
    }
}

