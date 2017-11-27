package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.math.Vec3d;

public class Vec3dArgument implements ArgumentType<Coordinates> {
    public static final SimpleCommandExceptionType INCOMPLETE_EXCEPTION = new SimpleCommandExceptionType(
        "argument.pos.incomplete", "Incomplete (expected 3 coordinates)"
    );
    private final boolean centered;

    public Vec3dArgument(boolean bl) {
        this.centered = bl;
    }

    public static Vec3dArgument vec3d() {
        return new Vec3dArgument(true);
    }

    public static Vec3dArgument vec3d(boolean bl) {
        return new Vec3dArgument(bl);
    }

    public static Vec3d getVec3d(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, Coordinates.class).getPosition(commandContext.getSource());
    }

    public <S> Coordinates parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        if (!stringReader.canRead()) {
            throw INCOMPLETE_EXCEPTION.createWithContext(stringReader);
        }

        Coordinate coordinate = Coordinate.parseDouble(stringReader, this.centered);
        if (stringReader.canRead() && stringReader.peek() == ' ') {
            stringReader.skip();
            Coordinate coordinate2 = Coordinate.parseDouble(stringReader, false);
            if (stringReader.canRead() && stringReader.peek() == ' ') {
                stringReader.skip();
                Coordinate coordinate3 = Coordinate.parseDouble(stringReader, this.centered);
                return new GlobalCoordinates(coordinate, coordinate2, coordinate3);
            } else {
                stringReader.setCursor(i);
                throw INCOMPLETE_EXCEPTION.createWithContext(stringReader);
            }
        } else {
            stringReader.setCursor(i);
            throw INCOMPLETE_EXCEPTION.createWithContext(stringReader);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return commandContext.getSource() instanceof SuggestionProvider
            ? SuggestionProvider.suggestMatching(((SuggestionProvider)commandContext.getSource()).getCoordinates(true), suggestionsBuilder)
            : Suggestions.empty();
    }
}

