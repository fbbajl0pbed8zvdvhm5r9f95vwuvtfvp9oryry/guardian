package net.minecraft.command.argument;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.command.serdes.ArgumentSerializer;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.command.source.CommandSourceStack;

public interface RangeArgument<T extends NumberPredicate<?>> extends ArgumentType<T> {
    static RangeArgument.Ints intRange() {
        return new RangeArgument.Ints();
    }

    class Floats implements RangeArgument<NumberPredicate.Floats> {
        private static final Collection<String> EXAMPLES = Arrays.asList("0..5.2", "0", "-5.4", "-100.76..", "..100");

        public NumberPredicate.Floats parse(StringReader stringReader) throws CommandSyntaxException {
            return NumberPredicate.Floats.fromString(stringReader);
        }

        @Override
        public Collection<String> getExamples() {
            return EXAMPLES;
        }

        public static class Serializer extends RangeArgument.Serializer<RangeArgument.Floats> {
            public RangeArgument.Floats deserialize(PacketByteBuf packetByteBuf) {
                return new RangeArgument.Floats();
            }
        }
    }

    class Ints implements RangeArgument<NumberPredicate.Ints> {
        private static final Collection<String> EXAMPLES = Arrays.asList("0..5", "0", "-5", "-100..", "..100");

        public static NumberPredicate.Ints getRange(CommandContext<CommandSourceStack> commandContext, String string) {
            return commandContext.getArgument(string, NumberPredicate.Ints.class);
        }

        public NumberPredicate.Ints parse(StringReader stringReader) throws CommandSyntaxException {
            return NumberPredicate.Ints.fromString(stringReader);
        }

        @Override
        public Collection<String> getExamples() {
            return EXAMPLES;
        }

        public static class Serializer extends RangeArgument.Serializer<RangeArgument.Ints> {
            public RangeArgument.Ints deserialize(PacketByteBuf packetByteBuf) {
                return new RangeArgument.Ints();
            }
        }
    }

    abstract class Serializer<T extends RangeArgument<?>> implements ArgumentSerializer<T> {
        public void serialize(T rangeArgument, PacketByteBuf packetByteBuf) {
        }

        public void serialize(T rangeArgument, JsonObject jsonObject) {
        }
    }
}

