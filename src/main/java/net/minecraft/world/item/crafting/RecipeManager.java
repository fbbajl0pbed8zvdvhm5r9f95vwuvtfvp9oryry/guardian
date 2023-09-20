package net.minecraft.world.item.crafting;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

public class RecipeManager extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Logger LOGGER = LogUtils.getLogger();
    private Map<RecipeType<?>, Map<ResourceLocation, RecipeHolder<?>>> recipes = ImmutableMap.of();
    private Map<ResourceLocation, RecipeHolder<?>> byName = ImmutableMap.of();
    private boolean hasErrors;

    public RecipeManager() {
        super(GSON, "recipes");
    }

    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler) {
        this.hasErrors = false;
        Map<RecipeType<?>, Builder<ResourceLocation, RecipeHolder<?>>> map = Maps.newHashMap();
        Builder<ResourceLocation, RecipeHolder<?>> builder = ImmutableMap.builder();

        for (Entry<ResourceLocation, JsonElement> entry : object.entrySet()) {
            ResourceLocation resourceLocation = entry.getKey();

            try {
                RecipeHolder<?> recipeHolder = fromJson(resourceLocation, GsonHelper.convertToJsonObject(entry.getValue(), "top element"));
                map.computeIfAbsent(recipeHolder.value().getType(), type -> ImmutableMap.builder()).put(resourceLocation, recipeHolder);
                builder.put(resourceLocation, recipeHolder);
            } catch (JsonParseException | IllegalArgumentException runtimeException) {
                LOGGER.error("Parsing error loading recipe {}", resourceLocation, runtimeException);
            }
        }

        this.recipes = map.entrySet().stream().collect(ImmutableMap.toImmutableMap(Entry::getKey, entryx -> ((Builder)entryx.getValue()).build()));
        this.byName = builder.build();
        LOGGER.info("Loaded {} recipes", map.size());
    }

    public boolean hadErrorsLoading() {
        return this.hasErrors;
    }

    public <C extends Container, T extends Recipe<C>> Optional<RecipeHolder<T>> getRecipeFor(RecipeType<T> recipeType, C inventory, Level level) {
        return this.byType(recipeType).values().stream().filter(recipeHolder -> recipeHolder.value().matches(inventory, level)).findFirst();
    }

    public <C extends Container, T extends Recipe<C>> Optional<Pair<ResourceLocation, RecipeHolder<T>>> getRecipeFor(
        RecipeType<T> recipeType, C inventory, Level level, @Nullable ResourceLocation lastRecipe
    ) {
        Map<ResourceLocation, RecipeHolder<T>> map = this.byType(recipeType);
        if (lastRecipe != null) {
            RecipeHolder<T> recipeHolder = map.get(lastRecipe);
            if (recipeHolder != null && recipeHolder.value().matches(inventory, level)) {
                return Optional.of(Pair.of(lastRecipe, recipeHolder));
            }
        }

        return map.entrySet()
            .stream()
            .filter(entry -> entry.getValue().value().matches(inventory, level))
            .findFirst()
            .map(entry -> Pair.of(entry.getKey(), entry.getValue()));
    }

    public <C extends Container, T extends Recipe<C>> List<RecipeHolder<T>> getAllRecipesFor(RecipeType<T> recipeType) {
        return List.copyOf(this.byType(recipeType).values());
    }

    public <C extends Container, T extends Recipe<C>> List<RecipeHolder<T>> getRecipesFor(RecipeType<T> recipeType, C inventory, Level level) {
        return this.byType(recipeType)
            .values()
            .stream()
            .filter(recipeHolder -> recipeHolder.value().matches(inventory, level))
            .sorted(Comparator.comparing(recipeHolder -> recipeHolder.value().getResultItem(level.registryAccess()).getDescriptionId()))
            .collect(Collectors.toList());
    }

    private <C extends Container, T extends Recipe<C>> Map<ResourceLocation, RecipeHolder<T>> byType(RecipeType<T> recipeType) {
        return (Map<ResourceLocation, RecipeHolder<T>>)this.recipes.getOrDefault(recipeType, Collections.emptyMap());
    }

    public <C extends Container, T extends Recipe<C>> NonNullList<ItemStack> getRemainingItemsFor(RecipeType<T> recipeType, C inventory, Level level) {
        Optional<RecipeHolder<T>> optional = this.getRecipeFor(recipeType, inventory, level);
        if (optional.isPresent()) {
            return optional.get().value().getRemainingItems(inventory);
        }

        NonNullList<ItemStack> nonNullList = NonNullList.withSize(inventory.getContainerSize(), ItemStack.EMPTY);

        for (int i = 0; i < nonNullList.size(); i++) {
            nonNullList.set(i, inventory.getItem(i));
        }

        return nonNullList;
    }

    public Optional<RecipeHolder<?>> byKey(ResourceLocation recipeId) {
        return Optional.ofNullable(this.byName.get(recipeId));
    }

    public Collection<RecipeHolder<?>> getRecipes() {
        return this.recipes.values().stream().flatMap(map -> map.values().stream()).collect(Collectors.toSet());
    }

    public Stream<ResourceLocation> getRecipeIds() {
        return this.recipes.values().stream().flatMap(map -> map.keySet().stream());
    }

    protected static RecipeHolder<?> fromJson(ResourceLocation recipeId, JsonObject json) {
        String string = GsonHelper.getAsString(json, "type");
        Codec<? extends Recipe<?>> codec = (Codec<? extends Recipe<?>>)BuiltInRegistries.RECIPE_SERIALIZER
            .getOptional(new ResourceLocation(string))
            .orElseThrow(() -> new JsonSyntaxException("Invalid or unsupported recipe type '" + string + "'"))
            .codec();
        Recipe<?> recipe = Util.getOrThrow((DataResult<Recipe<?>>)codec.parse(JsonOps.INSTANCE, json), JsonParseException::new);
        return new RecipeHolder<>(recipeId, recipe);
    }

    public void replaceRecipes(Iterable<RecipeHolder<?>> recipes) {
        this.hasErrors = false;
        Map<RecipeType<?>, Map<ResourceLocation, RecipeHolder<?>>> map = Maps.newHashMap();
        Builder<ResourceLocation, RecipeHolder<?>> builder = ImmutableMap.builder();
        recipes.forEach(recipeHolder -> {
            Map<ResourceLocation, RecipeHolder<?>> map2 = map.computeIfAbsent(recipeHolder.value().getType(), recipeType -> Maps.newHashMap());
            ResourceLocation resourceLocation = recipeHolder.id();
            RecipeHolder<?> recipeHolder2 = map2.put(resourceLocation, (RecipeHolder<?>)recipeHolder);
            builder.put(resourceLocation, (RecipeHolder<?>)recipeHolder);
            if (recipeHolder2 != null) {
                throw new IllegalStateException("Duplicate recipe ignored with ID " + resourceLocation);
            }
        });
        this.recipes = ImmutableMap.copyOf(map);
        this.byName = builder.build();
    }

    public static <C extends Container, T extends Recipe<C>> RecipeManager.CachedCheck<C, T> createCheck(final RecipeType<T> recipeType) {
        return new RecipeManager.CachedCheck<C, T>() {
            @Nullable
            private ResourceLocation lastRecipe;

            @Override
            public Optional<RecipeHolder<T>> getRecipeFor(C container, Level level) {
                RecipeManager recipeManager = level.getRecipeManager();
                Optional<Pair<ResourceLocation, RecipeHolder<T>>> optional = recipeManager.getRecipeFor(recipeType, container, level, this.lastRecipe);
                if (optional.isPresent()) {
                    Pair<ResourceLocation, RecipeHolder<T>> pair = optional.get();
                    this.lastRecipe = pair.getFirst();
                    return Optional.of(pair.getSecond());
                } else {
                    return Optional.empty();
                }
            }
        };
    }

    public interface CachedCheck<C extends Container, T extends Recipe<C>> {
        Optional<RecipeHolder<T>> getRecipeFor(C container, Level level);
    }
}

