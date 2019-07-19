package net.minecraft;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.predicate.NumberRange;

@FunctionalInterface
public interface class_2096$class_2098<T extends Number, R extends NumberRange<T>> {
    R create(StringReader stringReader, @Nullable T number, @Nullable T number2) throws CommandSyntaxException;
}

