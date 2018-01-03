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
    public static final SimpleCommandExceptionType MIXED_TYPE_EXCEPTION = new SimpleCommandExceptionType(
        "argument.pos.mixed", "Cannot mix world & local coordinates (everything must either use ^ or not)"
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

    public static Vec3d getVec3d(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, Coordinates.class).getPosition(commandContext.getSource());
    }

    public static Coordinates getCoordinates(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, Coordinates.class);
    }

    public <S> Coordinates parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        return stringReader.canRead() && stringReader.peek() == '^'
            ? LocalCoordinates.parse(stringReader)
            : GlobalCoordinates.parseDouble(stringReader, this.centered);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return commandContext.getSource() instanceof SuggestionProvider
            ? SuggestionProvider.suggestMatching(((SuggestionProvider)commandContext.getSource()).getCoordinates(true), suggestionsBuilder)
            : Suggestions.empty();
    }
}

