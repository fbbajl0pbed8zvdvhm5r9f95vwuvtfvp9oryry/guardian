package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.Iterator;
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
    private static final DynamicCommandExceptionType ERROR_ARGUMENT_NOT_COMPOUND = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("commands.function.error.argument_not_compound", object);
    });
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_FUNCTION = (commandContext, suggestionsBuilder) -> {
        ServerFunctionManager serverFunctionManager = ((CommandSourceStack)commandContext.getSource()).getServer().getFunctions();
        SharedSuggestionProvider.suggestResource(serverFunctionManager.getTagNames(), suggestionsBuilder, "#");
        return SharedSuggestionProvider.suggestResource(serverFunctionManager.getFunctionNames(), suggestionsBuilder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("with");
        Iterator var2 = DataCommands.SOURCE_PROVIDERS.iterator();

        while(var2.hasNext()) {
            DataCommands.DataProvider dataProvider = (DataCommands.DataProvider)var2.next();
            dataProvider.wrap(literalArgumentBuilder, (argumentBuilder) -> {
                return argumentBuilder.executes((commandContext) -> {
                    return runFunction((CommandSourceStack)commandContext.getSource(), FunctionArgument.getFunctions(commandContext, "name"), dataProvider.access(commandContext).getData());
                }).then(Commands.argument("path", NbtPathArgument.nbtPath()).executes((commandContext) -> {
                    return runFunction((CommandSourceStack)commandContext.getSource(), FunctionArgument.getFunctions(commandContext, "name"), getArgumentTag(NbtPathArgument.getPath(commandContext, "path"), dataProvider.access(commandContext)));
                }));
            });
        }

        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("function").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("name", FunctionArgument.functions()).suggests(SUGGEST_FUNCTION).executes((commandContext) -> {
            return runFunction((CommandSourceStack)commandContext.getSource(), (Collection)FunctionArgument.getFunctions(commandContext, "name"), (CompoundTag)null);
        })).then(Commands.argument("arguments", CompoundTagArgument.compoundTag()).executes((commandContext) -> {
            return runFunction((CommandSourceStack)commandContext.getSource(), FunctionArgument.getFunctions(commandContext, "name"), CompoundTagArgument.getCompoundTag(commandContext, "arguments"));
        }))).then(literalArgumentBuilder)));
    }

    private static CompoundTag getArgumentTag(NbtPathArgument.NbtPath nbtPath, DataAccessor dataAccessor) throws CommandSyntaxException {
        Tag tag = DataCommands.getSingleTag(nbtPath, dataAccessor);
        if (tag instanceof CompoundTag compoundTag) {
            return compoundTag;
        } else {
            throw ERROR_ARGUMENT_NOT_COMPOUND.create(tag.getType().getName());
        }
    }

    private static int runFunction(CommandSourceStack commandSourceStack, Collection<CommandFunction> collection, @Nullable CompoundTag compoundTag) {
        int i = 0;
        boolean bl = false;
        boolean bl2 = false;
        Iterator var6 = collection.iterator();

        while(var6.hasNext()) {
            CommandFunction commandFunction = (CommandFunction)var6.next();

            try {
                FunctionResult functionResult = runFunction(commandSourceStack, commandFunction, compoundTag);
                i += functionResult.value();
                bl |= functionResult.isReturn();
                bl2 = true;
            } catch (FunctionInstantiationException var9) {
                commandSourceStack.sendFailure(var9.messageComponent());
            }
        }

        if (bl2) {
            if (collection.size() == 1) {
                if (bl) {
                    commandSourceStack.sendSuccess(() -> {
                        return Component.translatable("commands.function.success.single.result", i, Component.translationArg(((CommandFunction)collection.iterator().next()).getId()));
                    }, true);
                } else {
                    commandSourceStack.sendSuccess(() -> {
                        return Component.translatable("commands.function.success.single", i, Component.translationArg(((CommandFunction)collection.iterator().next()).getId()));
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
        }

        return i;
    }

    public static FunctionResult runFunction(CommandSourceStack commandSourceStack, CommandFunction commandFunction, @Nullable CompoundTag compoundTag) throws FunctionInstantiationException {
        MutableObject<FunctionResult> mutableObject = new MutableObject();
        int i = commandSourceStack.getServer().getFunctions().execute(commandFunction, commandSourceStack.withSuppressedOutput().withMaximumPermission(2).withReturnValueConsumer((ix) -> {
            mutableObject.setValue(new FunctionResult(ix, true));
        }), (ServerFunctionManager.TraceCallbacks)null, compoundTag);
        FunctionResult functionResult = (FunctionResult)mutableObject.getValue();
        return functionResult != null ? functionResult : new FunctionResult(i, false);
    }

    public static record FunctionResult(int value, boolean isReturn) {
        public FunctionResult(int i, boolean bl) {
            this.value = i;
            this.isReturn = bl;
        }

        public int value() {
            return this.value;
        }

        public boolean isReturn() {
            return this.isReturn;
        }
    }
}

