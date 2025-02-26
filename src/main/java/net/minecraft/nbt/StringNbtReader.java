package net.minecraft.nbt;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import net.minecraft.class_10900;
import net.minecraft.command.argument.packrat.ArgumentParser;
import net.minecraft.text.Text;

/**
 * A class for reading a stringified NBT.
 * 
 * @apiNote Methods in this class throw {@code CommandSyntaxException} to indicate
 * syntax errors within the NBT representation.
 */
public class StringNbtReader<T> {
    public static final SimpleCommandExceptionType TRAILING = new SimpleCommandExceptionType(Text.translatable("argument.nbt.trailing"));
    public static final SimpleCommandExceptionType EXPECTED_COMPOUND = new SimpleCommandExceptionType(Text.translatable("argument.nbt.expected.compound"));
    public static final char COMMA = ',';
    public static final char COLON = ':';
    private static final StringNbtReader<NbtElement> field_58028 = method_68662(NbtOps.INSTANCE);
    public static final Codec<NbtCompound> STRINGIFIED_CODEC = Codec.STRING
        .comapFlatMap(
            snbt -> {
                try {
                    NbtElement nbtElement = field_58028.read(snbt);
                    return nbtElement instanceof NbtCompound nbtCompound
                        ? DataResult.success(nbtCompound, Lifecycle.stable())
                        : DataResult.error(() -> "Expected compound tag, got " + nbtElement);
                } catch (CommandSyntaxException commandSyntaxException) {
                    return DataResult.error(commandSyntaxException::getMessage);
                }
            },
            NbtCompound::toString
        );
    public static final Codec<NbtCompound> NBT_COMPOUND_CODEC = Codec.withAlternative(STRINGIFIED_CODEC, NbtCompound.CODEC);
    private final ArgumentParser<T> field_58029;

    public StringNbtReader(ArgumentParser<T> argumentParser) {
        this.field_58029 = argumentParser;
    }

    public static <T> StringNbtReader<T> method_68662(DynamicOps<T> dynamicOps) {
        return new StringNbtReader<>(class_10900.method_68618(dynamicOps));
    }

    private static NbtCompound expectCompound(StringReader reader, NbtElement nbtElement) throws CommandSyntaxException {
        if (nbtElement instanceof NbtCompound nbtCompound) {
            return nbtCompound;
        } else {
            throw EXPECTED_COMPOUND.createWithContext(reader);
        }
    }

    public static NbtCompound readCompound(String snbt) throws CommandSyntaxException {
        StringReader stringReader = new StringReader(snbt);
        return expectCompound(stringReader, field_58028.read(stringReader));
    }

    public T read(String snbt) throws CommandSyntaxException {
        return this.read(new StringReader(snbt));
    }

    public T read(StringReader reader) throws CommandSyntaxException {
        T object = this.field_58029.parse(reader);
        reader.skipWhitespace();
        if (reader.canRead()) {
            throw TRAILING.createWithContext(reader);
        } else {
            return object;
        }
    }

    public T readAsArgument(StringReader reader) throws CommandSyntaxException {
        return this.field_58029.parse(reader);
    }

    public static NbtCompound readCompoundAsArgument(StringReader reader) throws CommandSyntaxException {
        NbtElement nbtElement = field_58028.readAsArgument(reader);
        return expectCompound(reader, nbtElement);
    }
}

