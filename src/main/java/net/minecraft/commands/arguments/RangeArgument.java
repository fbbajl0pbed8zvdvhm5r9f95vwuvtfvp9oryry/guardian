package net.minecraft.commands.arguments;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.synchronization.ArgumentSerializer;
import net.minecraft.network.FriendlyByteBuf;

public interface RangeArgument<T extends MinMaxBounds<?>> extends ArgumentType<T> {
    static Ints intRange() {
        return new Ints();
    }

    public abstract static class Serializer<T extends RangeArgument<?>> implements ArgumentSerializer<T> {
        public void serializeToNetwork(T rangeArgument, FriendlyByteBuf friendlyByteBuf) {
        }

        public void serializeToJson(T rangeArgument, JsonObject jsonObject) {
        }
    }

    public static class Floats implements RangeArgument<MinMaxBounds.Floats> {
        private static final Collection<String> EXAMPLES = Arrays.asList("0..5.2", "0", "-5.4", "-100.76..", "..100");

        public MinMaxBounds.Floats parse(StringReader stringReader) throws CommandSyntaxException {
            return MinMaxBounds.Floats.fromReader(stringReader);
        }

        public Collection<String> getExamples() {
            return EXAMPLES;
        }

        public static class Serializer extends Serializer<Floats> {
            public Floats deserializeFromNetwork(FriendlyByteBuf friendlyByteBuf) {
                return new Floats();
            }
        }
    }

    public static class Ints implements RangeArgument<MinMaxBounds.Ints> {
        private static final Collection<String> EXAMPLES = Arrays.asList("0..5", "0", "-5", "-100..", "..100");

        public static MinMaxBounds.Ints getRange(CommandContext<CommandSourceStack> commandContext, String string) {
            return (MinMaxBounds.Ints)commandContext.getArgument(string, MinMaxBounds.Ints.class);
        }

        public MinMaxBounds.Ints parse(StringReader stringReader) throws CommandSyntaxException {
            return MinMaxBounds.Ints.fromReader(stringReader);
        }

        public Collection<String> getExamples() {
            return EXAMPLES;
        }

        public static class Serializer extends Serializer<Ints> {
            public Ints deserializeFromNetwork(FriendlyByteBuf friendlyByteBuf) {
                return new Ints();
            }
        }
    }
}

