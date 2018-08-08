package net.minecraft.command;

import com.google.common.collect.Maps;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;

public class SuggestionProviders {
    private static final Map<Identifier, com.mojang.brigadier.suggestion.SuggestionProvider<SuggestionProvider>> BY_NAME = Maps.newHashMap();
    private static final Identifier DEFAULT_NAME = new Identifier("minecraft:ask_server");
    public static final com.mojang.brigadier.suggestion.SuggestionProvider<SuggestionProvider> ASK_SERVER = register(
        DEFAULT_NAME, (commandContext, suggestionsBuilder) -> commandContext.getSource().suggest(commandContext, suggestionsBuilder)
    );
    public static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> ALL_RECIPES = register(
        new Identifier("minecraft:all_recipes"),
        (commandContext, suggestionsBuilder) -> SuggestionProvider.suggestResource(commandContext.getSource().getAvailableRecipes(), suggestionsBuilder)
    );
    public static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> AVAILABLE_SOUNDS = register(
        new Identifier("minecraft:available_sounds"),
        (commandContext, suggestionsBuilder) -> SuggestionProvider.suggestResource(commandContext.getSource().getAvailableSounds(), suggestionsBuilder)
    );
    public static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> SUMMONABLE_ENTITIES = register(
        new Identifier("minecraft:summonable_entities"),
        (commandContext, suggestionsBuilder) -> SuggestionProvider.suggestResource(
            Registry.ENTITY_TYPE.stream().filter(EntityType::isSummonable),
            suggestionsBuilder,
            EntityType::getKey,
            entityType -> new TranslatableText(Utils.makeTranslationKey("entity", EntityType.getKey(entityType)))
        )
    );

    public static <S extends SuggestionProvider> com.mojang.brigadier.suggestion.SuggestionProvider<S> register(
        Identifier identifier, com.mojang.brigadier.suggestion.SuggestionProvider<SuggestionProvider> suggestionProvider
    ) {
        if (BY_NAME.containsKey(identifier)) {
            throw new IllegalArgumentException("A command suggestion provider is already registered with the name " + identifier);
        }

        BY_NAME.put(identifier, suggestionProvider);
        return new SuggestionProviders.Wrapper(identifier, suggestionProvider);
    }

    public static com.mojang.brigadier.suggestion.SuggestionProvider<SuggestionProvider> get(Identifier identifier) {
        return BY_NAME.getOrDefault(identifier, ASK_SERVER);
    }

    public static Identifier getName(com.mojang.brigadier.suggestion.SuggestionProvider<SuggestionProvider> suggestionProvider) {
        return suggestionProvider instanceof SuggestionProviders.Wrapper ? ((SuggestionProviders.Wrapper)suggestionProvider).name : DEFAULT_NAME;
    }

    public static com.mojang.brigadier.suggestion.SuggestionProvider<SuggestionProvider> orDefault(
        com.mojang.brigadier.suggestion.SuggestionProvider<SuggestionProvider> suggestionProvider
    ) {
        return suggestionProvider instanceof SuggestionProviders.Wrapper ? suggestionProvider : ASK_SERVER;
    }

    public static class Wrapper implements com.mojang.brigadier.suggestion.SuggestionProvider<SuggestionProvider> {
        private final com.mojang.brigadier.suggestion.SuggestionProvider<SuggestionProvider> provider;
        private final Identifier name;

        public Wrapper(Identifier identifier, com.mojang.brigadier.suggestion.SuggestionProvider<SuggestionProvider> suggestionProvider) {
            this.provider = suggestionProvider;
            this.name = identifier;
        }

        @Override
        public CompletableFuture<Suggestions> getSuggestions(CommandContext<SuggestionProvider> commandContext, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
            return this.provider.getSuggestions(commandContext, suggestionsBuilder);
        }
    }
}

