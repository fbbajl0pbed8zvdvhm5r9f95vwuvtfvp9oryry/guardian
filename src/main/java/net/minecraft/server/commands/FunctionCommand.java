package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.commands.data.DataAccessor;
import net.minecraft.server.commands.data.DataCommands;
import org.apache.commons.lang3.mutable.MutableObject;

public class FunctionCommand {
    private static final DynamicCommandExceptionType ERROR_ARGUMENT_NOT_COMPOUND = new DynamicCommandExceptionType(
        object -> Component.translatable("commands.function.error.argument_not_compound", object)
    );
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_FUNCTION = (commandContext, suggestionsBuilder) -> {
        ServerFunctionManager serverFunctionManager = commandContext.getSource().getServer().getFunctions();
        SharedSuggestionProvider.suggestResource(serverFunctionManager.getTagNames(), suggestionsBuilder, "#");
        return SharedSuggestionProvider.suggestResource(serverFunctionManager.getFunctionNames(), suggestionsBuilder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("with");

        for (DataCommands.DataProvider dataProvider : DataCommands.SOURCE_PROVIDERS) {
            dataProvider.wrap(
                literalArgumentBuilder,
                argumentBuilder -> argumentBuilder.executes(
                        commandContext -> runFunction(
                            commandContext.getSource(), FunctionArgument.getFunctions(commandContext, "name"), dataProvider.access(commandContext).getData()
                        )
                    )
                    .then(
                        Commands.argument("path", NbtPathArgument.nbtPath())
                            .executes(
                                commandContext -> runFunction(
                                    commandContext.getSource(),
                                    FunctionArgument.getFunctions(commandContext, "name"),
                                    getArgumentTag(NbtPathArgument.getPath(commandContext, "path"), dataProvider.access(commandContext))
                                )
                            )
                    )
            );
        }

        dispatcher.register(
            Commands.literal("function")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(
                    Commands.argument("name", FunctionArgument.functions())
                        .suggests(SUGGEST_FUNCTION)
                        .executes(commandContext -> runFunction(commandContext.getSource(), FunctionArgument.getFunctions(commandContext, "name"), null))
                        .then(
                            Commands.argument("arguments", CompoundTagArgument.compoundTag())
                                .executes(
                                    commandContext -> runFunction(
                                        commandContext.getSource(),
                                        FunctionArgument.getFunctions(commandContext, "name"),
                                        CompoundTagArgument.getCompoundTag(commandContext, "arguments")
                                    )
                                )
                        )
                        .then(literalArgumentBuilder)
                )
        );
    }

    private static CompoundTag getArgumentTag(NbtPathArgument.NbtPath nbtPath, DataAccessor dataAccessor) throws CommandSyntaxException {
        Tag tag = DataCommands.getSingleTag(nbtPath, dataAccessor);
        if (tag instanceof CompoundTag compoundTag) {
            return compoundTag;
        } else {
            throw ERROR_ARGUMENT_NOT_COMPOUND.create(tag.getType().getName());
        }
    }

    private static int runFunction(CommandSourceStack source, Collection<CommandFunction> functions, @Nullable CompoundTag arguments) {
        int i = 0;
        boolean bl = false;
        boolean bl2 = false;

        for (CommandFunction commandFunction : functions) {
            try {
                FunctionCommand.FunctionResult functionResult = runFunction(source, commandFunction, arguments);
                i += functionResult.value();
                bl |= functionResult.isReturn();
                bl2 = true;
            } catch (FunctionInstantiationException functionInstantiationException) {
                source.sendFailure(functionInstantiationException.messageComponent());
            }
        }

        if (bl2) {
            int j = i;
            if (functions.size() == 1) {
                if (bl) {
                    source.sendSuccess(() -> Component.translatable("commands.function.success.single.result", j, functions.iterator().next().getId()), true);
                } else {
                    source.sendSuccess(() -> Component.translatable("commands.function.success.single", j, functions.iterator().next().getId()), true);
                }
            } else if (bl) {
                source.sendSuccess(() -> Component.translatable("commands.function.success.multiple.result", functions.size()), true);
            } else {
                source.sendSuccess(() -> Component.translatable("commands.function.success.multiple", j, functions.size()), true);
            }
        }

        return i;
    }

    public static FunctionCommand.FunctionResult runFunction(CommandSourceStack source, CommandFunction function, @Nullable CompoundTag arguments) throws FunctionInstantiationException {
        MutableObject<FunctionCommand.FunctionResult> mutableObject = new MutableObject<>();
        int i = source.getServer()
            .getFunctions()
            .execute(
                function,
                source.withSuppressedOutput()
                    .withMaximumPermission(2)
                    .withReturnValueConsumer(ix -> mutableObject.setValue(new FunctionCommand.FunctionResult(ix, true))),
                null,
                arguments
            );
        FunctionCommand.FunctionResult functionResult = mutableObject.getValue();
        return functionResult != null ? functionResult : new FunctionCommand.FunctionResult(i, false);
    }

    public record FunctionResult(int value, boolean isReturn) {
    }
}

