package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.function.CharPredicate;

public class ArgumentReaderUtils {
    public static <T> T readSnbtCodec(Codec<T> codec, RegistryWrapper.WrapperLookup registries, DynamicCommandExceptionType exceptionType, StringReader reader) throws CommandSyntaxException {
        return readSnbtCodec(JavaOps.INSTANCE, codec, registries, exceptionType, reader);
    }

    public static <T, O> T readSnbtCodec(
        DynamicOps<O> ops, Codec<T> codec, RegistryWrapper.WrapperLookup registries, DynamicCommandExceptionType exceptionType, StringReader reader
    ) throws CommandSyntaxException {
        int i = reader.getCursor();
        RegistryOps<O> registryOps = registries.getOps(ops);
        O object = StringNbtReader.readAsArgument(registryOps, reader);
        DataResult<T> dataResult = codec.parse(registryOps, object);
        return dataResult.getOrThrow(error -> {
            reader.setCursor(i);
            return exceptionType.createWithContext(reader, error);
        });
    }

    public static String readWhileMatching(StringReader stringReader, CharPredicate predicate) {
        int i = stringReader.getCursor();

        while (stringReader.canRead() && predicate.test(stringReader.peek())) {
            stringReader.skip();
        }

        return stringReader.getString().substring(i, stringReader.getCursor());
    }
}

