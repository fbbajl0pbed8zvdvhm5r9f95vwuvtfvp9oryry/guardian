package net.minecraft.command.argument;

import com.google.common.collect.Streams;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.dimension.DimensionType;

public class DimensionTypeArgument implements ArgumentType<DimensionType> {
    private static final Collection<String> EXAMPLES = Stream.of(DimensionType.OVERWORLD, DimensionType.NETHER)
        .map(dimensionType -> DimensionType.getKey(dimensionType).toString())
        .collect(Collectors.toList());
    public static final DynamicCommandExceptionType INVALID_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.dimension.invalid", object)
    );

    public <S> DimensionType parse(StringReader stringReader) throws CommandSyntaxException {
        Identifier identifier = Identifier.parse(stringReader);
        DimensionType dimensionType = DimensionType.byKey(identifier);
        if (dimensionType == null) {
            throw INVALID_EXCEPTION.create(identifier);
        } else {
            return dimensionType;
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestResource(Streams.stream(DimensionType.getAll()).map(DimensionType::getKey), suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static DimensionTypeArgument dimension() {
        return new DimensionTypeArgument();
    }

    public static DimensionType getDimension(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, DimensionType.class);
    }
}

