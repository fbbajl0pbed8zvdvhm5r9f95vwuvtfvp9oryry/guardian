package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.math.Direction;

public class AxesArgument implements ArgumentType<EnumSet<Direction.Axis>> {
    private static final Collection<String> EXAMPLES = Arrays.asList("xyz", "x");
    private static final SimpleCommandExceptionType INVALID_EXCEPTION = new SimpleCommandExceptionType(
        "arguments.swizzle.invalid", "Invalid swizzle, expected combination of 'x' 'y' and 'z'"
    );

    public static AxesArgument axes() {
        return new AxesArgument();
    }

    public static EnumSet<Direction.Axis> getAxes(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, EnumSet.class);
    }

    public <S> EnumSet<Direction.Axis> parse(StringReader stringReader) throws CommandSyntaxException {
        EnumSet<Direction.Axis> enumSet = EnumSet.noneOf(Direction.Axis.class);

        while (stringReader.canRead() && stringReader.peek() != ' ') {
            char c = stringReader.read();
            Direction.Axis axis;
            switch (c) {
                case 'x':
                    axis = Direction.Axis.X;
                    break;
                case 'y':
                    axis = Direction.Axis.Y;
                    break;
                case 'z':
                    axis = Direction.Axis.Z;
                    break;
                default:
                    throw INVALID_EXCEPTION.create();
            }

            if (enumSet.contains(axis)) {
                throw INVALID_EXCEPTION.create();
            }

            enumSet.add(axis);
        }

        return enumSet;
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

