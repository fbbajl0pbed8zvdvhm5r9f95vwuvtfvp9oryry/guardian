package net.minecraft.inventory;

import javax.annotation.Nullable;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeUnlocker;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.DefaultedList;

public class ResultInventory implements RecipeUnlocker, Inventory {
    private final DefaultedList<ItemStack> items = DefaultedList.of(1, ItemStack.EMPTY);
    private Recipe recipe;

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int i) {
        return this.items.get(0);
    }

    @Override
    public Text getName() {
        return new LiteralText("Result");
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Nullable
    @Override
    public Text getCustomName() {
        return null;
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        return InventoryHelper.remove(this.items, 0);
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        return InventoryHelper.remove(this.items, 0);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.items.set(0, itemStack);
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return true;
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        return true;
    }

    @Override
    public int getData(int i) {
        return 0;
    }

    @Override
    public void setData(int i, int j) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        this.items.clear();
    }

    @Override
    public void setRecipe(@Nullable Recipe recipe) {
        this.recipe = recipe;
    }

    @Nullable
    @Override
    public Recipe getRecipe() {
        return this.recipe;
    }
}

