package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.datafixers.util.Either;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.tag.Tag;
import net.minecraft.text.TranslatableText;

public class FunctionArgument implements ArgumentType<FunctionArgument.Result> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "#foo");
    private static final DynamicCommandExceptionType UNKNOWN_FUNCTION_TAG_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("arguments.function.tag.unknown", object)
    );
    private static final DynamicCommandExceptionType UNKNOWN_FUNCTION_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("arguments.function.unknown", object)
    );

    public static FunctionArgument functions() {
        return new FunctionArgument();
    }

    public FunctionArgument.Result parse(StringReader stringReader) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '#') {
            stringReader.skip();
            final Identifier identifier = Identifier.parse(stringReader);
            return new FunctionArgument.Result() {
                @Override
                public Collection<CommandFunction> getFunctions(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
                    Tag<CommandFunction> tag = FunctionArgument.getFunctionTag(commandContext, identifier);
                    return tag.values();
                }

                @Override
                public Either<CommandFunction, Tag<CommandFunction>> getFunctionOrTag(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
                    return Either.right(FunctionArgument.getFunctionTag(commandContext, identifier));
                }
            };
        } else {
            final Identifier identifier2 = Identifier.parse(stringReader);
            return new FunctionArgument.Result() {
                @Override
                public Collection<CommandFunction> getFunctions(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
                    return Collections.singleton(FunctionArgument.getFunction(commandContext, identifier2));
                }

                @Override
                public Either<CommandFunction, Tag<CommandFunction>> getFunctionOrTag(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
                    return Either.left(FunctionArgument.getFunction(commandContext, identifier2));
                }
            };
        }
    }

    private static CommandFunction getFunction(CommandContext<CommandSourceStack> commandContext, Identifier identifier) throws CommandSyntaxException {
        CommandFunction commandFunction = commandContext.getSource().getServer().getFunctions().get(identifier);
        if (commandFunction == null) {
            throw UNKNOWN_FUNCTION_EXCEPTION.create(identifier.toString());
        } else {
            return commandFunction;
        }
    }

    private static Tag<CommandFunction> getFunctionTag(CommandContext<CommandSourceStack> commandContext, Identifier identifier) throws CommandSyntaxException {
        Tag<CommandFunction> tag = commandContext.getSource().getServer().getFunctions().getFunctionTags().get(identifier);
        if (tag == null) {
            throw UNKNOWN_FUNCTION_TAG_EXCEPTION.create(identifier.toString());
        } else {
            return tag;
        }
    }

    public static Collection<CommandFunction> getFunctions(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, FunctionArgument.Result.class).getFunctions(commandContext);
    }

    public static Either<CommandFunction, Tag<CommandFunction>> getTags(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, FunctionArgument.Result.class).getFunctionOrTag(commandContext);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public interface Result {
        Collection<CommandFunction> getFunctions(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException;

        Either<CommandFunction, Tag<CommandFunction>> getFunctionOrTag(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException;
    }
}

