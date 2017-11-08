package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.math.Vec2f;

public class RotationArgument implements ArgumentType<Coordinates> {
    public static final SimpleCommandExceptionType INCOMPLETE_EXCEPTION = new SimpleCommandExceptionType(
        "argument.rotation.incomplete", "Incomplete (expected 2 coordinates)"
    );

    public static RotationArgument rotation() {
        return new RotationArgument();
    }

    public static Vec2f getRotation(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Coordinates coordinates = commandContext.getArgument(string, Coordinates.class);
        return coordinates.getRotation(commandContext.getSource());
    }

    public <S> Coordinates parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        if (!stringReader.canRead()) {
            throw INCOMPLETE_EXCEPTION.createWithContext(stringReader);
        } else {
            Coordinate coordinate = Coordinate.parseDouble(stringReader, false);
            if (stringReader.canRead() && stringReader.peek() == ' ') {
                stringReader.skip();
                Coordinate coordinate2 = Coordinate.parseDouble(stringReader, false);
                return new GlobalCoordinates(coordinate, coordinate2, new Coordinate(true, 0.0));
            } else {
                stringReader.setCursor(i);
                throw INCOMPLETE_EXCEPTION.createWithContext(stringReader);
            }
        }
    }
}

