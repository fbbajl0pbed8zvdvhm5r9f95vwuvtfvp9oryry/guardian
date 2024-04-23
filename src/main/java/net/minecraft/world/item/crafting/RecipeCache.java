package net.minecraft.world.item.crafting;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RecipeCache {
    private final RecipeCache.Entry[] entries;
    private WeakReference<RecipeManager> cachedRecipeManager = new WeakReference<>(null);

    public RecipeCache(int size) {
        this.entries = new RecipeCache.Entry[size];
    }

    public Optional<RecipeHolder<CraftingRecipe>> get(Level level, CraftingContainer container) {
        if (container.isEmpty()) {
            return Optional.empty();
        }

        this.validateRecipeManager(level);

        for (int i = 0; i < this.entries.length; i++) {
            RecipeCache.Entry entry = this.entries[i];
            if (entry != null && entry.matches(container.getItems())) {
                this.moveEntryToFront(i);
                return Optional.ofNullable(entry.value());
            }
        }

        return this.compute(container, level);
    }

    private void validateRecipeManager(Level level) {
        RecipeManager recipeManager = level.getRecipeManager();
        if (recipeManager != this.cachedRecipeManager.get()) {
            this.cachedRecipeManager = new WeakReference<>(recipeManager);
            Arrays.fill(this.entries, null);
        }
    }

    private Optional<RecipeHolder<CraftingRecipe>> compute(CraftingContainer container, Level level) {
        Optional<RecipeHolder<CraftingRecipe>> optional = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, container, level);
        this.insert(container.getItems(), optional.orElse(null));
        return optional;
    }

    private void moveEntryToFront(int index) {
        if (index > 0) {
            RecipeCache.Entry entry = this.entries[index];
            System.arraycopy(this.entries, 0, this.entries, 1, index);
            this.entries[0] = entry;
        }
    }

    private void insert(List<ItemStack> items, @Nullable RecipeHolder<CraftingRecipe> recipe) {
        NonNullList<ItemStack> nonNullList = NonNullList.withSize(items.size(), ItemStack.EMPTY);

        for (int i = 0; i < items.size(); i++) {
            nonNullList.set(i, items.get(i).copyWithCount(1));
        }

        System.arraycopy(this.entries, 0, this.entries, 1, this.entries.length - 1);
        this.entries[0] = new RecipeCache.Entry(nonNullList, recipe);
    }

    record Entry(NonNullList<ItemStack> key, @Nullable RecipeHolder<CraftingRecipe> value) {
        public boolean matches(List<ItemStack> key) {
            if (this.key.size() != key.size()) {
                return false;
            }

            for (int i = 0; i < this.key.size(); i++) {
                if (!ItemStack.isSameItemSameComponents(this.key.get(i), key.get(i))) {
                    return false;
                }
            }

            return true;
        }
    }
}

