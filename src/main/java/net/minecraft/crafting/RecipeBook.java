package net.minecraft.crafting;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RecipeBook {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Map<Identifier, RecipeBook.Status> recipes = Maps.newHashMap();

    public Map<Identifier, RecipeBook.Status> getRecipes() {
        return this.recipes;
    }

    public boolean add(Identifier identifier) {
        return this.add(identifier, true, false);
    }

    public boolean add(Identifier identifier, boolean bl, boolean bl2) {
        Recipe recipe = CraftingManager.getInstance().getRecipe(identifier);
        if (recipe == null) {
            LOGGER.info("[RecipeBook] Tried to add unrecognized recipe: " + identifier);
            return false;
        }

        if (recipe.isSpecial()) {
            return false;
        }

        if (this.recipes.containsKey(identifier) && bl && this.recipes.get(identifier).unlocked) {
            return false;
        }

        this.recipes.put(identifier, new RecipeBook.Status(bl, bl2));
        return true;
    }

    public boolean contains(Identifier identifier) {
        return this.recipes.get(identifier).unlocked;
    }

    public boolean exists(Identifier identifier) {
        return this.recipes.containsKey(identifier);
    }

    public void grant(Identifier identifier) {
        this.recipes.get(identifier).exists = true;
    }

    public static class Status {
        public boolean unlocked;
        public boolean exists;

        public Status(boolean bl, boolean bl2) {
            this.unlocked = bl;
            this.exists = bl2;
        }
    }
}

