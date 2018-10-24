package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.Registry;

public class StatusEffectArgument implements ArgumentType<StatusEffect> {
    private static final Collection<String> EXAMPLES = Arrays.asList("spooky", "effect");
    public static final DynamicCommandExceptionType UNKNOWN_STATUS_EFFECT_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("effect.effectNotFound", object)
    );

    public static StatusEffectArgument effect() {
        return new StatusEffectArgument();
    }

    public static StatusEffect getEffect(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, StatusEffect.class);
    }

    public StatusEffect parse(StringReader stringReader) throws CommandSyntaxException {
        Identifier identifier = Identifier.parse(stringReader);
        StatusEffect statusEffect = Registry.STATUS_EFFECT.getOrDefault(identifier);
        if (statusEffect == null) {
            throw UNKNOWN_STATUS_EFFECT_EXCEPTION.create(identifier);
        } else {
            return statusEffect;
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestResource(Registry.STATUS_EFFECT.keySet(), suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

