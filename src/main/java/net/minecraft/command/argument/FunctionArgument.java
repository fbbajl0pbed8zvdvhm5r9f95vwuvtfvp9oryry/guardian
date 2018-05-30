package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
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
            Identifier identifier = Identifier.parse(stringReader);
            return commandContext -> {
                Tag<CommandFunction> tag = ((CommandSourceStack)commandContext.getSource()).getServer().getFunctions().getFunctionTags().get(identifier);
                if (tag == null) {
                    throw UNKNOWN_FUNCTION_TAG_EXCEPTION.create(identifier.toString());
                } else {
                    return tag.values();
                }
            };
        } else {
            Identifier identifier2 = Identifier.parse(stringReader);
            return commandContext -> {
                CommandFunction commandFunction = ((CommandSourceStack)commandContext.getSource()).getServer().getFunctions().get(identifier2);
                if (commandFunction == null) {
                    throw UNKNOWN_FUNCTION_EXCEPTION.create(identifier2.toString());
                } else {
                    return Collections.singleton(commandFunction);
                }
            };
        }
    }

    public static Collection<CommandFunction> getFunctions(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, FunctionArgument.Result.class).getFunctions(commandContext);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        StringReader stringReader = new StringReader(suggestionsBuilder.getInput());
        stringReader.setCursor(suggestionsBuilder.getStart());
        ItemParser itemParser = new ItemParser(stringReader, true);

        try {
            itemParser.parse();
        } catch (CommandSyntaxException var6) {
        }

        return itemParser.addSuggestions(suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public interface Result {
        Collection<CommandFunction> getFunctions(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException;
    }
}

