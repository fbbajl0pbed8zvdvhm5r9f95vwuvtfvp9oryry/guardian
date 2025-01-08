package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.function.CharPredicate;

public class ArgumentReaderUtils {
    public static <T> T readSnbtCodec(Codec<T> codec, RegistryWrapper.WrapperLookup registries, DynamicCommandExceptionType exceptionType, StringReader reader) throws CommandSyntaxException {
        int i = reader.getCursor();
        NbtElement nbtElement = new StringNbtReader(reader).parseElement();
        DataResult<T> dataResult = codec.parse(registries.getOps(NbtOps.INSTANCE), nbtElement);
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

