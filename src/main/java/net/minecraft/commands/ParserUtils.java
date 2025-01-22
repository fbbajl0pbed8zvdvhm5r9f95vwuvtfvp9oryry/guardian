package net.minecraft.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import net.minecraft.CharPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;

public class ParserUtils {
    public static <T> T parseSnbtWithCodec(
        Codec<T> codec, HolderLookup.Provider provider, DynamicCommandExceptionType dynamicCommandExceptionType, StringReader stringReader
    ) throws CommandSyntaxException {
        return parseSnbtWithCodec(JavaOps.INSTANCE, codec, provider, dynamicCommandExceptionType, stringReader);
    }

    public static <T, O> T parseSnbtWithCodec(
        DynamicOps<O> dynamicOps,
        Codec<T> codec,
        HolderLookup.Provider provider,
        DynamicCommandExceptionType dynamicCommandExceptionType,
        StringReader stringReader
    ) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        RegistryOps<O> registryOps = provider.createSerializationContext(dynamicOps);
        O object = TagParser.parseAsArgument(registryOps, stringReader);
        DataResult<T> dataResult = codec.parse(registryOps, object);
        return dataResult.getOrThrow(string -> {
            stringReader.setCursor(i);
            return dynamicCommandExceptionType.createWithContext(stringReader, string);
        });
    }

    public static String readWhile(StringReader stringReader, CharPredicate charPredicate) {
        int i = stringReader.getCursor();

        while (stringReader.canRead() && charPredicate.test(stringReader.peek())) {
            stringReader.skip();
        }

        return stringReader.getString().substring(i, stringReader.getCursor());
    }
}

