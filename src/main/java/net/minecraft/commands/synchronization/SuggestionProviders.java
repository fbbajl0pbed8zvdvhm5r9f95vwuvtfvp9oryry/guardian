package net.minecraft.commands.synchronization;

import com.google.common.collect.Maps;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

public class SuggestionProviders {
    private static final Map<ResourceLocation, SuggestionProvider<SharedSuggestionProvider>> PROVIDERS_BY_NAME = Maps.newHashMap();
    private static final ResourceLocation DEFAULT_NAME = new ResourceLocation("ask_server");
    public static final SuggestionProvider<SharedSuggestionProvider> ASK_SERVER = register(
        DEFAULT_NAME, (commandContext, suggestionsBuilder) -> commandContext.getSource().customSuggestion(commandContext, suggestionsBuilder)
    );
    public static final SuggestionProvider<CommandSourceStack> ALL_RECIPES = register(
        new ResourceLocation("all_recipes"),
        (commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggestResource(commandContext.getSource().getRecipeNames(), suggestionsBuilder)
    );
    public static final SuggestionProvider<CommandSourceStack> AVAILABLE_SOUNDS = register(
        new ResourceLocation("available_sounds"),
        (commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggestResource(
            commandContext.getSource().getAvailableSoundEvents(), suggestionsBuilder
        )
    );
    public static final SuggestionProvider<CommandSourceStack> AVAILABLE_BIOMES = register(
        new ResourceLocation("available_biomes"),
        (commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggestResource(
            commandContext.getSource().registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).keySet(), suggestionsBuilder
        )
    );
    public static final SuggestionProvider<CommandSourceStack> SUMMONABLE_ENTITIES = register(
        new ResourceLocation("summonable_entities"),
        (commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggestResource(
            Registry.ENTITY_TYPE.stream().filter(EntityType::canSummon),
            suggestionsBuilder,
            EntityType::getKey,
            entityType -> new TranslatableComponent(Util.makeDescriptionId("entity", EntityType.getKey(entityType)))
        )
    );

    public static <S extends SharedSuggestionProvider> SuggestionProvider<S> register(
        ResourceLocation id, SuggestionProvider<SharedSuggestionProvider> provider
    ) {
        if (PROVIDERS_BY_NAME.containsKey(id)) {
            throw new IllegalArgumentException("A command suggestion provider is already registered with the name " + id);
        }

        PROVIDERS_BY_NAME.put(id, provider);
        return new SuggestionProviders.Wrapper(id, provider);
    }

    public static SuggestionProvider<SharedSuggestionProvider> getProvider(ResourceLocation id) {
        return PROVIDERS_BY_NAME.getOrDefault(id, ASK_SERVER);
    }

    /**
     * Gets the ID for the given provider. If the provider is not a wrapped one created via {@link #register}, then it returns {@link #ASK_SERVER_ID} instead, as there is no known ID but ASK_SERVER always works.
     */
    public static ResourceLocation getName(SuggestionProvider<SharedSuggestionProvider> provider) {
        return provider instanceof SuggestionProviders.Wrapper ? ((SuggestionProviders.Wrapper)provider).name : DEFAULT_NAME;
    }

    /**
     * Checks to make sure that the given suggestion provider is a wrapped one that was created via {@link #register}. If not, returns {@link #ASK_SERVER}. Needed because custom providers don't have a known ID to send to the client, but ASK_SERVER always works.
     */
    public static SuggestionProvider<SharedSuggestionProvider> safelySwap(SuggestionProvider<SharedSuggestionProvider> provider) {
        return provider instanceof SuggestionProviders.Wrapper ? provider : ASK_SERVER;
    }

    protected static class Wrapper implements SuggestionProvider<SharedSuggestionProvider> {
        private final SuggestionProvider<SharedSuggestionProvider> delegate;
        final ResourceLocation name;

        public Wrapper(ResourceLocation resourceLocation, SuggestionProvider<SharedSuggestionProvider> suggestionProvider) {
            this.delegate = suggestionProvider;
            this.name = resourceLocation;
        }

        @Override
        public CompletableFuture<Suggestions> getSuggestions(CommandContext<SharedSuggestionProvider> commandContext, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
            return this.delegate.getSuggestions(commandContext, suggestionsBuilder);
        }
    }
}

