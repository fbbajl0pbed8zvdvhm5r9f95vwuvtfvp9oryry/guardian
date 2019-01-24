package net.minecraft.crafting;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CraftingManager implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final int PATH_PREFIX_LENGTH = "recipes/".length();
    public static final int PATH_SUFFIX_LENGTH = ".json".length();
    private final Map<RecipeType<?>, Map<Identifier, Recipe<?>>> recipes = Utils.make(Maps.newHashMap(), CraftingManager::m_76800808);
    private boolean loaded;

    @Override
    public void reload(ResourceManager resourceManager) {
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        this.loaded = false;
        m_76800808(this.recipes);

        for (Identifier identifier : resourceManager.listResources("recipes", stringx -> stringx.endsWith(".json"))) {
            String string = identifier.getPath();
            Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring(PATH_PREFIX_LENGTH, string.length() - PATH_SUFFIX_LENGTH));

            try (Resource resource = resourceManager.getResource(identifier)) {
                JsonObject jsonObject = JsonUtils.fromJson(gson, IOUtils.toString(resource.asStream(), StandardCharsets.UTF_8), JsonObject.class);
                if (jsonObject == null) {
                    LOGGER.error("Couldn't load recipe {} as it's null or empty", identifier2);
                } else {
                    this.register(m_18715979(identifier2, jsonObject));
                }
            } catch (JsonParseException | IllegalArgumentException runtimeException) {
                LOGGER.error("Parsing error loading recipe {}", identifier2, runtimeException);
                this.loaded = true;
            } catch (IOException iOException) {
                LOGGER.error("Couldn't read custom advancement {} from {}", identifier2, identifier, iOException);
                this.loaded = true;
            }
        }

        LOGGER.info("Loaded {} recipes", this.recipes.size());
    }

    public void register(Recipe<?> recipe) {
        Map<Identifier, Recipe<?>> map = this.recipes.get(recipe.getRecipeType());
        if (map.containsKey(recipe.getId())) {
            throw new IllegalStateException("Duplicate recipe ignored with ID " + recipe.getId());
        }

        map.put(recipe.getId(), recipe);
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
        return (Map<Identifier, Recipe<C>>)this.recipes.getOrDefault(recipeType, Maps.newHashMap());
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

    @Environment(EnvType.CLIENT)
    public void clear() {
        m_76800808(this.recipes);
    }

    public static Recipe<?> m_18715979(Identifier identifier, JsonObject jsonObject) {
        String string = JsonUtils.getString(jsonObject, "type");
        return Registry.RECIPE_SERIALIZER
            .m_45772998(new Identifier(string))
            .orElseThrow(() -> new JsonSyntaxException("Invalid or unsupported recipe type '" + string + "'"))
            .m_25437233(identifier, jsonObject);
    }

    private static void m_76800808(Map<RecipeType<?>, Map<Identifier, Recipe<?>>> map) {
        map.clear();

        for (RecipeType<?> recipeType : Registry.RECIPE_TYPE) {
            map.put(recipeType, Maps.newHashMap());
        }
    }
}

