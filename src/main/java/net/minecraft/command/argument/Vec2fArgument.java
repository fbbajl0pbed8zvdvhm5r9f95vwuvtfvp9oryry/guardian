package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class Vec2fArgument implements ArgumentType<Coordinates> {
    private static final Collection<String> EXAMPLES = Arrays.asList("0 0", "~ ~", "0.1 -0.5", "~1 ~-2");
    public static final SimpleCommandExceptionType INCOMPLETE_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.pos2d.incomplete"));
    private final boolean centerCorrect;

    public Vec2fArgument(boolean bl) {
        this.centerCorrect = bl;
    }

    public static Vec2fArgument vec2f() {
        return new Vec2fArgument(true);
    }

    public static Vec2f getVec2f(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Vec3d vec3d = commandContext.getArgument(string, Coordinates.class).getPosition(commandContext.getSource());
        return new Vec2f((float)vec3d.x, (float)vec3d.z);
    }

    public Coordinates parse(StringReader stringReader) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        if (!stringReader.canRead()) {
            throw INCOMPLETE_EXCEPTION.createWithContext(stringReader);
        } else {
            Coordinate coordinate = Coordinate.parseDouble(stringReader, this.centerCorrect);
            if (stringReader.canRead() && stringReader.peek() == ' ') {
                stringReader.skip();
                Coordinate coordinate2 = Coordinate.parseDouble(stringReader, this.centerCorrect);
                return new GlobalCoordinates(coordinate, new Coordinate(true, 0.0), coordinate2);
            } else {
                stringReader.setCursor(i);
                throw INCOMPLETE_EXCEPTION.createWithContext(stringReader);
            }
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        if (!(commandContext.getSource() instanceof SuggestionProvider)) {
            return Suggestions.empty();
        }

        String string = suggestionsBuilder.getRemaining();
        Collection<SuggestionProvider.Coordinate> collection;
        if (!string.isEmpty() && string.charAt(0) == '^') {
            collection = Collections.singleton(SuggestionProvider.Coordinate.DEFAULT_LOCAL);
        } else {
            collection = ((SuggestionProvider)commandContext.getSource()).getCoordinates(true);
        }

        return SuggestionProvider.suggestHorizontalCoordinates(string, collection, suggestionsBuilder, CommandManager.validator(this::parse));
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

