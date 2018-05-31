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
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.Vec3d;

public class Vec3dArgument implements ArgumentType<Coordinates> {
    private static final Collection<String> EXAMPLES = Arrays.asList("0 0 0", "~ ~ ~", "^ ^ ^", "^1 ^ ^-5", "0.1 -0.5 .9", "~0.5 ~1 ~-5");
    public static final SimpleCommandExceptionType INCOMPLETE_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.pos.incomplete"));
    public static final SimpleCommandExceptionType MIXED_TYPE_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.pos.mixed"));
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

    public static Vec3d getVec3d(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, Coordinates.class).getPosition(commandContext.getSource());
    }

    public static Coordinates getCoordinates(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, Coordinates.class);
    }

    public Coordinates parse(StringReader stringReader) throws CommandSyntaxException {
        return stringReader.canRead() && stringReader.peek() == '^'
            ? LocalCoordinates.parse(stringReader)
            : GlobalCoordinates.parseDouble(stringReader, this.centered);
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

        return SuggestionProvider.suggestCoordinates(string, collection, suggestionsBuilder, stringx -> {
            try {
                this.parse(new StringReader(stringx));
                return true;
            } catch (CommandSyntaxException commandSyntaxException) {
                return false;
            }
        });
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

