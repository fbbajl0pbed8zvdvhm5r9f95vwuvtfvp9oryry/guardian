package net.minecraft;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.command.argument.packrat.Literals;

public interface class_10837<T extends Exception> {
    T create(String string, int i);

    static class_10837<CommandSyntaxException> method_68203(SimpleCommandExceptionType simpleCommandExceptionType) {
        return (string, i) -> simpleCommandExceptionType.createWithContext(Literals.method_68249(string, i));
    }

    static class_10837<CommandSyntaxException> method_68201(DynamicCommandExceptionType dynamicCommandExceptionType, String string) {
        return (string2, i) -> dynamicCommandExceptionType.createWithContext(Literals.method_68249(string2, i), string);
    }
}

