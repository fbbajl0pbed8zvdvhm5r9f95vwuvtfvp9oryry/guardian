package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.SnbtParser;

public class NbtCompoundArgument implements ArgumentType<NbtCompound> {
    public static final ParameterizedCommandExceptionType INVALID_NBT_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.nbt.invalid", "Invalid NBT: ${message}", "message"
    );

    private NbtCompoundArgument() {
    }

    public static NbtCompoundArgument nbtCompound() {
        return new NbtCompoundArgument();
    }

    public static <S> NbtCompound getNbtCompound(CommandContext<S> commandContext, String string) {
        return commandContext.getArgument(string, NbtCompound.class);
    }

    public <S> NbtCompound parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        return new SnbtParser(stringReader).readCompound();
    }
}

