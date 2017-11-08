package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import net.minecraft.resource.Identifier;

public class StatusEffectArgument implements ArgumentType<Identifier> {
    public static final ParameterizedCommandExceptionType UNKNOWN_STATUS_EFFECT_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.id.unknown", "Unknown ID: ${value}", "value"
    );

    private StatusEffectArgument() {
    }

    public static StatusEffectArgument effect() {
        return new StatusEffectArgument();
    }

    public <S> Identifier parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        return Identifier.parse(stringReader);
    }
}

