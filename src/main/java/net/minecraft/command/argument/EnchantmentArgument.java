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
import net.minecraft.enchantment.Enchantment;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;

public class EnchantmentArgument implements ArgumentType<Enchantment> {
    private static final Collection<String> EXAMPLES = Arrays.asList("unbreaking", "silk_touch");
    public static final ParameterizedCommandExceptionType UNKNOWN_ENCHANTMENT_EXCEPTION = new ParameterizedCommandExceptionType(
        "enchantment.unknown", "Unknown enchantment: ${value}", "value"
    );

    public static EnchantmentArgument enchantment() {
        return new EnchantmentArgument();
    }

    public static Enchantment getEnchantment(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, Enchantment.class);
    }

    public <S> Enchantment parse(StringReader stringReader) throws CommandSyntaxException {
        Identifier identifier = Identifier.parse(stringReader);
        Enchantment enchantment = Enchantment.REGISTRY.get(identifier);
        if (enchantment == null) {
            throw UNKNOWN_ENCHANTMENT_EXCEPTION.create(identifier);
        } else {
            return enchantment;
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestResource(Enchantment.REGISTRY.entrySet(), suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

