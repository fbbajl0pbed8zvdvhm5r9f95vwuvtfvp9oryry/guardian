package net.minecraft.crafting;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RecipeBook {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Map<Identifier, RecipeBook.Status> recipes = Maps.newHashMap();
    protected boolean guiOpen;
    protected boolean filteringCraftable;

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

        RecipeBook.Status status = this.recipes.get(identifier);
        if (status == null) {
            this.recipes.put(identifier, new RecipeBook.Status(bl, bl2));
        } else {
            if (bl && status.m_80629001()) {
                return false;
            }

            status.m_55165776(bl);
            status.m_32571139(bl2);
        }

        return true;
    }

    public boolean contains(Identifier identifier) {
        RecipeBook.Status status = this.recipes.get(identifier);
        return status != null && status.unlocked;
    }

    public boolean exists(Identifier identifier) {
        return this.recipes.containsKey(identifier);
    }

    public void grant(Identifier identifier) {
        this.recipes.get(identifier).exists = true;
    }

    @Environment(EnvType.CLIENT)
    public boolean isGuiOpen() {
        return this.guiOpen;
    }

    public void setGuiOpen(boolean bl) {
        this.guiOpen = bl;
    }

    public void setFilteringCraftable(boolean bl) {
        this.filteringCraftable = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFilteringCraftable() {
        return this.filteringCraftable;
    }

    public static class Status {
        private boolean unlocked;
        private boolean exists;

        public Status(boolean bl, boolean bl2) {
            this.unlocked = bl;
            this.exists = bl2;
        }

        public boolean m_80629001() {
            return this.unlocked;
        }

        public void m_55165776(boolean bl) {
            this.unlocked = bl;
        }

        public boolean m_10177786() {
            return this.exists;
        }

        public void m_32571139(boolean bl) {
            this.exists = bl;
        }
    }
}

