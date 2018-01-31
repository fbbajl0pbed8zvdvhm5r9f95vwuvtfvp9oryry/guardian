package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;

public class StatusEffectArgument implements ArgumentType<StatusEffect> {
    private static final Collection<String> EXAMPLES = Arrays.asList("spooky", "effect");
    public static final ParameterizedCommandExceptionType UNKNOWN_STATUS_EFFECT_EXCEPTION = new ParameterizedCommandExceptionType(
        "effect.effectNotFound", "Unknown effect: ${value}", "value"
    );

    public static StatusEffectArgument effect() {
        return new StatusEffectArgument();
    }

    public static StatusEffect getEffect(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, StatusEffect.class);
    }

    public <S> StatusEffect parse(StringReader stringReader) throws CommandSyntaxException {
        Identifier identifier = Identifier.parse(stringReader);
        StatusEffect statusEffect = StatusEffect.REGISTRY.get(identifier);
        if (statusEffect == null) {
            throw UNKNOWN_STATUS_EFFECT_EXCEPTION.create(identifier);
        } else {
            return statusEffect;
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestResource(StatusEffect.REGISTRY.m_64981899(), suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

