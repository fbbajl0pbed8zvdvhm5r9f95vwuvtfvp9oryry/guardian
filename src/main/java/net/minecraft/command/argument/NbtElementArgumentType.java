package net.minecraft.command.argument;

import com.mojang.brigadier.context.CommandContext;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.class_10846;
import net.minecraft.class_10850;
import net.minecraft.class_10900;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;

public class NbtElementArgumentType extends class_10850<NbtElement> {
    private static final Collection<String> EXAMPLES = Arrays.asList("0", "0b", "0l", "0.0", "\"foo\"", "{foo=bar}", "[0]");
    private static final class_10846<NbtElement> field_57831 = class_10900.method_68618(NbtOps.INSTANCE);

    private NbtElementArgumentType() {
        super(field_57831);
    }

    public static NbtElementArgumentType nbtElement() {
        return new NbtElementArgumentType();
    }

    public static <S> NbtElement getNbtElement(CommandContext<S> context, String name) {
        return context.getArgument(name, NbtElement.class);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

