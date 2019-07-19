package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.ServerFunctionManager;

public class FunctionCommand {
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_FUNCTION = (commandContext, suggestionsBuilder) -> {
        ServerFunctionManager serverFunctionManager = ((CommandSourceStack)commandContext.getSource()).getServer().getFunctions();
        SharedSuggestionProvider.suggestResource(serverFunctionManager.getTags().getAvailableTags(), suggestionsBuilder, "#");
        return SharedSuggestionProvider.suggestResource((Iterable)serverFunctionManager.getFunctions().keySet(), suggestionsBuilder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("function").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("name", FunctionArgument.functions()).suggests(SUGGEST_FUNCTION).executes((commandContext) -> {
            return runFunction((CommandSourceStack)commandContext.getSource(), FunctionArgument.getFunctions(commandContext, "name"));
        })));
    }

    private static int runFunction(CommandSourceStack commandSourceStack, Collection<CommandFunction> collection) {
        int i = 0;

        CommandFunction commandFunction;
        for(Iterator var3 = collection.iterator(); var3.hasNext(); i += commandSourceStack.getServer().getFunctions().execute(commandFunction, commandSourceStack.withSuppressedOutput().withMaximumPermission(2))) {
            commandFunction = (CommandFunction)var3.next();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.function.success.single", new Object[]{i, ((CommandFunction)collection.iterator().next()).getId()}), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.function.success.multiple", new Object[]{i, collection.size()}), true);
        }

        return i;
    }
}

