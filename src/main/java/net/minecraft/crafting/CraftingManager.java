package net.minecraft.crafting;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.World;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CraftingManager implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final int PATH_PREFIX_LENGTH = "recipes/".length();
    public static final int PATH_SUFFIX_LENGTH = ".json".length();
    private final Map<Identifier, Recipe> recipes = Maps.newHashMap();
    private boolean loaded;

    @Override
    public void reload(ResourceManager resourceManager) {
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        this.loaded = false;
        this.recipes.clear();

        for (Identifier identifier : resourceManager.listResources("recipes", stringx -> stringx.endsWith(".json"))) {
            String string = identifier.getPath();
            Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring(PATH_PREFIX_LENGTH, string.length() - PATH_SUFFIX_LENGTH));

            try (Resource resource = resourceManager.getResource(identifier)) {
                JsonObject jsonObject = JsonUtils.fromJson(gson, IOUtils.toString(resource.asStream(), StandardCharsets.UTF_8), JsonObject.class);
                if (jsonObject == null) {
                    LOGGER.error("Couldn't load recipe " + identifier2 + " as it's null or empty");
                } else {
                    this.register(RecipeSerializers.fromJson(identifier2, jsonObject));
                }
            } catch (JsonParseException | IllegalArgumentException runtimeException) {
                LOGGER.error("Parsing error loading recipe " + identifier2, runtimeException);
                this.loaded = true;
            } catch (IOException iOException) {
                LOGGER.error("Couldn't read custom advancement " + identifier2 + " from " + identifier, iOException);
                this.loaded = true;
            }
        }

        LOGGER.info("Loaded {} recipes", this.recipes.size());
    }

    public boolean m_88838241() {
        return this.loaded;
    }

    public void register(Recipe recipe) {
        if (this.recipes.containsKey(recipe.getId())) {
            throw new IllegalStateException("Duplicate recipe ignored with ID " + recipe.getId());
        }

        this.recipes.put(recipe.getId(), recipe);
    }

    public ItemStack getResult(CraftingInventory craftingInventory, World world) {
        for (Recipe recipe : this.recipes.values()) {
            if (recipe.matches(craftingInventory, world)) {
                return recipe.getResult(craftingInventory);
            }
        }

        return ItemStack.EMPTY;
    }

    @Nullable
    public Recipe findRecipe(CraftingInventory craftingInventory, World world) {
        for (Recipe recipe : this.recipes.values()) {
            if (recipe.matches(craftingInventory, world)) {
                return recipe;
            }
        }

        return null;
    }

    public DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory, World world) {
        for (Recipe recipe : this.recipes.values()) {
            if (recipe.matches(craftingInventory, world)) {
                return recipe.getRemainder(craftingInventory);
            }
        }

        DefaultedList<ItemStack> defaultedList = DefaultedList.of(craftingInventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            defaultedList.set(i, craftingInventory.getItem(i));
        }

        return defaultedList;
    }

    @Nullable
    public Recipe getRecipe(Identifier identifier) {
        return this.recipes.get(identifier);
    }

    public Collection<Recipe> getRecipes() {
        return this.recipes.values();
    }

    public Collection<Identifier> getLocations() {
        return this.recipes.keySet();
    }

    @Environment(EnvType.CLIENT)
    public void clear() {
        this.recipes.clear();
    }
}

