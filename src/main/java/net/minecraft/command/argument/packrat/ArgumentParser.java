package net.minecraft.command.argument.packrat;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.class_10837;
import net.minecraft.class_10842;
import net.minecraft.class_10846;
import net.minecraft.command.CommandSource;

public record ArgumentParser<T>(ParsingRules<StringReader> rules, class_10842<StringReader, T> top) implements class_10846<T> {
    public ArgumentParser {
        rules.method_68205();
    }

    public Optional<T> startParsing(ParsingState<StringReader> state) {
        return state.startParsing(this.top);
    }

    @Override
    public T parse(StringReader stringReader) throws CommandSyntaxException {
        ParseErrorList.Impl<StringReader> impl = new ParseErrorList.Impl<>();
        ParsingStateImpl parsingStateImpl = new ParsingStateImpl(impl, stringReader);
        Optional<T> optional = this.startParsing(parsingStateImpl);
        if (optional.isPresent()) {
            return optional.get();
        }

        List<ParseError<StringReader>> list = impl.getErrors();
        List<Exception> list2 = list.stream().<Exception>mapMulti((parseError, consumer) -> {
            if (parseError.reason() instanceof class_10837<?> lvt3) {
                consumer.accept(lvt3.create(stringReader.getString(), parseError.cursor()));
            } else if (parseError.reason() instanceof Exception exceptionx) {
                consumer.accept(exceptionx);
            }
        }).toList();

        for (Exception exception : list2) {
            if (exception instanceof CommandSyntaxException commandSyntaxException) {
                throw commandSyntaxException;
            }
        }

        if (list2.size() == 1 && list2.get(0) instanceof RuntimeException runtimeException) {
            throw runtimeException;
        } else {
            throw new IllegalStateException("Failed to parse: " + list.stream().map(ParseError::toString).collect(Collectors.joining(", ")));
        }
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(SuggestionsBuilder suggestionsBuilder) {
        StringReader stringReader = new StringReader(suggestionsBuilder.getInput());
        stringReader.setCursor(suggestionsBuilder.getStart());
        ParseErrorList.Impl<StringReader> impl = new ParseErrorList.Impl<>();
        ParsingStateImpl parsingStateImpl = new ParsingStateImpl(impl, stringReader);
        this.startParsing(parsingStateImpl);
        List<ParseError<StringReader>> list = impl.getErrors();
        if (list.isEmpty()) {
            return suggestionsBuilder.buildFuture();
        }

        SuggestionsBuilder suggestionsBuilder2 = suggestionsBuilder.createOffset(impl.getCursor());

        for (ParseError<StringReader> parseError : list) {
            if (parseError.suggestions() instanceof IdentifierSuggestable identifierSuggestable) {
                CommandSource.suggestIdentifiers(identifierSuggestable.possibleIds(), suggestionsBuilder2);
            } else {
                CommandSource.suggestMatching(parseError.suggestions().possibleValues(parsingStateImpl), suggestionsBuilder2);
            }
        }

        return suggestionsBuilder2.buildFuture();
    }
}

