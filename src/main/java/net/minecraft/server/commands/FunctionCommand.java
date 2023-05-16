package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.Iterator;
import java.util.OptionalInt;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerFunctionManager;
import org.apache.commons.lang3.mutable.MutableObject;

public class FunctionCommand {
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_FUNCTION = (commandContext, suggestionsBuilder) -> {
        ServerFunctionManager serverFunctionManager = ((CommandSourceStack)commandContext.getSource()).getServer().getFunctions();
        SharedSuggestionProvider.suggestResource(serverFunctionManager.getTagNames(), suggestionsBuilder, "#");
        return SharedSuggestionProvider.suggestResource(serverFunctionManager.getFunctionNames(), suggestionsBuilder);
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
        boolean bl = false;

        OptionalInt optionalInt;
        for(Iterator var4 = collection.iterator(); var4.hasNext(); bl |= optionalInt.isPresent()) {
            CommandFunction commandFunction = (CommandFunction)var4.next();
            MutableObject<OptionalInt> mutableObject = new MutableObject(OptionalInt.empty());
            int j = commandSourceStack.getServer().getFunctions().execute(commandFunction, commandSourceStack.withSuppressedOutput().withMaximumPermission(2).withReturnValueConsumer((ix) -> {
                mutableObject.setValue(OptionalInt.of(ix));
            }));
            optionalInt = (OptionalInt)mutableObject.getValue();
            i += optionalInt.orElse(j);
        }

        if (collection.size() == 1) {
            if (bl) {
                commandSourceStack.sendSuccess(() -> {
                    return Component.translatable("commands.function.success.single.result", i, ((CommandFunction)collection.iterator().next()).getId());
                }, true);
            } else {
                commandSourceStack.sendSuccess(() -> {
                    return Component.translatable("commands.function.success.single", i, ((CommandFunction)collection.iterator().next()).getId());
                }, true);
            }
        } else if (bl) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.function.success.multiple.result", collection.size());
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.function.success.multiple", i, collection.size());
            }, true);
        }

        return i;
    }
}

