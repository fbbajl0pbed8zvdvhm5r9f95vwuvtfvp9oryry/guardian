package net.minecraft.unmapped;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.SnbtParser;

public class C_33684738 implements ArgumentType<NbtElement> {
    private static final Collection<String> f_12853523 = Arrays.asList("0", "0b", "0l", "0.0", "\"foo\"", "{foo=bar}", "[0]");

    private C_33684738() {
    }

    public static C_33684738 m_95644536() {
        return new C_33684738();
    }

    public static <S> NbtElement m_43275321(CommandContext<S> commandContext, String string) {
        return commandContext.getArgument(string, NbtElement.class);
    }

    public NbtElement parse(StringReader stringReader) throws CommandSyntaxException {
        return new SnbtParser(stringReader).readValue();
    }

    @Override
    public Collection<String> getExamples() {
        return f_12853523;
    }
}

