package net.minecraft.command;

import com.google.common.collect.Maps;
import com.mojang.brigadier.CommandSuggestions.Provider;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.Entities;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;

public class SuggestionProviders {
    private static final Map<Identifier, Provider<SuggestionProvider>> BY_NAME = Maps.newHashMap();
    private static final Identifier DEFAULT_NAME = new Identifier("minecraft:ask_server");
    public static final Provider<SuggestionProvider> ASK_SERVER = register(
        DEFAULT_NAME, (commandContext, string) -> commandContext.getSource().suggest(commandContext, string)
    );
    public static final Provider<CommandSourceStack> ALL_RECIPES = register(
        new Identifier("minecraft:all_recipes"), (commandContext, string) -> SuggestionProvider.suggestResource(CraftingManager.REGISTRY.keySet(), string)
    );
    public static final Provider<CommandSourceStack> AVAILABLE_SOUNDS = register(
        new Identifier("minecraft:available_sounds"),
        (commandContext, string) -> SuggestionProvider.suggestResource(commandContext.getSource().getAvailableSounds(), string)
    );
    public static final Provider<CommandSourceStack> SUMMONABLE_ENTITIES = register(
        new Identifier("minecraft:summonable_entities"), (commandContext, string) -> SuggestionProvider.suggestResource(Entities.getKeys(), string)
    );

    public static <S extends SuggestionProvider> Provider<S> register(Identifier identifier, Provider<SuggestionProvider> provider) {
        if (BY_NAME.containsKey(identifier)) {
            throw new IllegalArgumentException("A command suggestion provider is already registered with the name " + identifier);
        }

        BY_NAME.put(identifier, provider);
        return new SuggestionProviders.Wrapper(identifier, provider);
    }

    public static Provider<SuggestionProvider> get(Identifier identifier) {
        return BY_NAME.getOrDefault(identifier, ASK_SERVER);
    }

    public static Identifier getName(Provider<SuggestionProvider> provider) {
        return provider instanceof SuggestionProviders.Wrapper ? ((SuggestionProviders.Wrapper)provider).name : DEFAULT_NAME;
    }

    public static Provider<SuggestionProvider> orDefault(Provider<SuggestionProvider> provider) {
        return provider instanceof SuggestionProviders.Wrapper ? provider : ASK_SERVER;
    }

    public static class Wrapper implements Provider<SuggestionProvider> {
        private final Provider<SuggestionProvider> provider;
        private final Identifier name;

        public Wrapper(Identifier identifier, Provider<SuggestionProvider> provider) {
            this.provider = provider;
            this.name = identifier;
        }

        @Override
        public CompletableFuture<Collection<String>> getSuggestions(CommandContext<SuggestionProvider> commandContext, String string) throws CommandSyntaxException {
            return this.provider.getSuggestions(commandContext, string);
        }
    }
}

