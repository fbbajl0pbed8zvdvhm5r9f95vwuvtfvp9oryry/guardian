package net.minecraft.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.CharPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;

public class ParserUtils {
    public static <T> T parseSnbtWithCodec(
        Codec<T> codec, HolderLookup.Provider provider, DynamicCommandExceptionType dynamicCommandExceptionType, StringReader stringReader
    ) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        Tag tag = new TagParser(stringReader).readValue();
        DataResult<T> dataResult = codec.parse(provider.createSerializationContext(NbtOps.INSTANCE), tag);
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

