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
    public static final SuggestionProvider<SharedSuggestionProvider> ASK_SERVER;
    public static final SuggestionProvider<CommandSourceStack> ALL_RECIPES;
    public static final SuggestionProvider<CommandSourceStack> AVAILABLE_SOUNDS;
    public static final SuggestionProvider<CommandSourceStack> AVAILABLE_BIOMES;
    public static final SuggestionProvider<CommandSourceStack> AVAILABLE_FEATURES;
    public static final SuggestionProvider<CommandSourceStack> AVAILABLE_STRUCTURES;
    public static final SuggestionProvider<CommandSourceStack> SUMMONABLE_ENTITIES;

    public static <S extends SharedSuggestionProvider> SuggestionProvider<S> register(ResourceLocation resourceLocation, SuggestionProvider<SharedSuggestionProvider> suggestionProvider) {
        if (PROVIDERS_BY_NAME.containsKey(resourceLocation)) {
            throw new IllegalArgumentException("A command suggestion provider is already registered with the name " + resourceLocation);
        } else {
            PROVIDERS_BY_NAME.put(resourceLocation, suggestionProvider);
            return new Wrapper(resourceLocation, suggestionProvider);
        }
    }

    public static SuggestionProvider<SharedSuggestionProvider> getProvider(ResourceLocation resourceLocation) {
        return (SuggestionProvider)PROVIDERS_BY_NAME.getOrDefault(resourceLocation, ASK_SERVER);
    }

    public static ResourceLocation getName(SuggestionProvider<SharedSuggestionProvider> suggestionProvider) {
        return suggestionProvider instanceof Wrapper ? ((Wrapper)suggestionProvider).name : DEFAULT_NAME;
    }

    public static SuggestionProvider<SharedSuggestionProvider> safelySwap(SuggestionProvider<SharedSuggestionProvider> suggestionProvider) {
        return suggestionProvider instanceof Wrapper ? suggestionProvider : ASK_SERVER;
    }

    static {
        ASK_SERVER = register(DEFAULT_NAME, (commandContext, suggestionsBuilder) -> {
            return ((SharedSuggestionProvider)commandContext.getSource()).customSuggestion(commandContext, suggestionsBuilder);
        });
        ALL_RECIPES = register(new ResourceLocation("all_recipes"), (commandContext, suggestionsBuilder) -> {
            return SharedSuggestionProvider.suggestResource(((SharedSuggestionProvider)commandContext.getSource()).getRecipeNames(), suggestionsBuilder);
        });
        AVAILABLE_SOUNDS = register(new ResourceLocation("available_sounds"), (commandContext, suggestionsBuilder) -> {
            return SharedSuggestionProvider.suggestResource((Iterable)((SharedSuggestionProvider)commandContext.getSource()).getAvailableSoundEvents(), suggestionsBuilder);
        });
        AVAILABLE_BIOMES = register(new ResourceLocation("available_biomes"), (commandContext, suggestionsBuilder) -> {
            return SharedSuggestionProvider.suggestResource((Iterable)((SharedSuggestionProvider)commandContext.getSource()).registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).keySet(), suggestionsBuilder);
        });
        AVAILABLE_FEATURES = register(new ResourceLocation("available_features"), (commandContext, suggestionsBuilder) -> {
            return SharedSuggestionProvider.suggestResource((Iterable)((SharedSuggestionProvider)commandContext.getSource()).registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY).keySet(), suggestionsBuilder);
        });
        AVAILABLE_STRUCTURES = register(new ResourceLocation("available_structures"), (commandContext, suggestionsBuilder) -> {
            return SharedSuggestionProvider.suggestResource((Iterable)((SharedSuggestionProvider)commandContext.getSource()).registryAccess().registryOrThrow(Registry.STRUCTURE_FEATURE_REGISTRY).keySet(), suggestionsBuilder);
        });
        SUMMONABLE_ENTITIES = register(new ResourceLocation("summonable_entities"), (commandContext, suggestionsBuilder) -> {
            return SharedSuggestionProvider.suggestResource(Registry.ENTITY_TYPE.stream().filter(EntityType::canSummon), suggestionsBuilder, EntityType::getKey, (entityType) -> {
                return new TranslatableComponent(Util.makeDescriptionId("entity", EntityType.getKey(entityType)));
            });
        });
    }

    protected static class Wrapper implements SuggestionProvider<SharedSuggestionProvider> {
        private final SuggestionProvider<SharedSuggestionProvider> delegate;
        final ResourceLocation name;

        public Wrapper(ResourceLocation resourceLocation, SuggestionProvider<SharedSuggestionProvider> suggestionProvider) {
            this.delegate = suggestionProvider;
            this.name = resourceLocation;
        }

        public CompletableFuture<Suggestions> getSuggestions(CommandContext<SharedSuggestionProvider> commandContext, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
            return this.delegate.getSuggestions(commandContext, suggestionsBuilder);
        }
    }
}

