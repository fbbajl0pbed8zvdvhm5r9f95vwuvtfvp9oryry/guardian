package net.minecraft.crafting;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_79338360;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CraftingManager extends C_79338360 {
    private static final Gson f_81314305 = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Logger LOGGER = LogManager.getLogger();
    private Map<RecipeType<?>, Map<Identifier, Recipe<?>>> recipes = ImmutableMap.of();
    private boolean loaded;

    public CraftingManager() {
        super(f_81314305, "recipes");
    }

    protected void m_44072894(Map<Identifier, JsonObject> map, ResourceManager resourceManager, C_74621486 c_74621486) {
        this.loaded = false;
        Map<RecipeType<?>, Builder<Identifier, Recipe<?>>> map2 = Maps.newHashMap();

        for (Entry<Identifier, JsonObject> entry : map.entrySet()) {
            Identifier identifier = entry.getKey();

            try {
                Recipe<?> recipe = m_18715979(identifier, entry.getValue());
                map2.computeIfAbsent(recipe.getRecipeType(), recipeType -> ImmutableMap.builder()).put(identifier, recipe);
            } catch (JsonParseException | IllegalArgumentException runtimeException) {
                LOGGER.error("Parsing error loading recipe {}", identifier, runtimeException);
            }
        }

        this.recipes = map2.entrySet().stream().collect(ImmutableMap.toImmutableMap(Entry::getKey, entryx -> ((Builder)entryx.getValue()).build()));
        LOGGER.info("Loaded {} recipes", map2.size());
    }

    public <C extends Inventory, T extends Recipe<C>> Optional<T> findRecipe(RecipeType<T> recipeType, C inventory, World world) {
        return this.m_02707392(recipeType)
            .values()
            .stream()
            .flatMap(recipe -> Utils.m_96782896(recipeType.m_29061376((Recipe<C>)recipe, world, inventory)))
            .findFirst();
    }

    public <C extends Inventory, T extends Recipe<C>> List<T> m_61163827(RecipeType<T> recipeType, C inventory, World world) {
        return this.m_02707392(recipeType)
            .values()
            .stream()
            .flatMap(recipe -> Utils.m_96782896(recipeType.m_29061376((Recipe<C>)recipe, world, inventory)))
            .sorted(Comparator.comparing(recipe -> recipe.getResult().getTranslationKey()))
            .collect(Collectors.toList());
    }

    private <C extends Inventory, T extends Recipe<C>> Map<Identifier, Recipe<C>> m_02707392(RecipeType<T> recipeType) {
        return (Map<Identifier, Recipe<C>>)this.recipes.getOrDefault(recipeType, Collections.emptyMap());
    }

    public <C extends Inventory, T extends Recipe<C>> DefaultedList<ItemStack> getRemainder(RecipeType<T> recipeType, C inventory, World world) {
        Optional<T> optional = this.findRecipe(recipeType, inventory, world);
        if (optional.isPresent()) {
            return optional.get().getRemainder(inventory);
        }

        DefaultedList<ItemStack> defaultedList = DefaultedList.of(inventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            defaultedList.set(i, inventory.getItem(i));
        }

        return defaultedList;
    }

    public Optional<? extends Recipe<?>> getRecipe(Identifier identifier) {
        return this.recipes.values().stream().map(map -> map.get(identifier)).filter(Objects::nonNull).findFirst();
    }

    public Collection<Recipe<?>> getRecipes() {
        return this.recipes.values().stream().flatMap(map -> map.values().stream()).collect(Collectors.toSet());
    }

    public Stream<Identifier> getLocations() {
        return this.recipes.values().stream().flatMap(map -> map.keySet().stream());
    }

    public static Recipe<?> m_18715979(Identifier identifier, JsonObject jsonObject) {
        String string = JsonUtils.getString(jsonObject, "type");
        return Registry.RECIPE_SERIALIZER
            .m_45772998(new Identifier(string))
            .orElseThrow(() -> new JsonSyntaxException("Invalid or unsupported recipe type '" + string + "'"))
            .m_25437233(identifier, jsonObject);
    }

    @Environment(EnvType.CLIENT)
    public void m_12041444(Iterable<Recipe<?>> iterable) {
        this.loaded = false;
        Map<RecipeType<?>, Map<Identifier, Recipe<?>>> map = Maps.newHashMap();
        iterable.forEach(recipe -> {
            Map<Identifier, Recipe<?>> map2 = map.computeIfAbsent(recipe.getRecipeType(), recipeType -> Maps.newHashMap());
            Recipe<?> recipe2 = map2.put(recipe.getId(), (Recipe<?>)recipe);
            if (recipe2 != null) {
                throw new IllegalStateException("Duplicate recipe ignored with ID " + recipe.getId());
            }
        });
        this.recipes = ImmutableMap.copyOf(map);
    }
}

