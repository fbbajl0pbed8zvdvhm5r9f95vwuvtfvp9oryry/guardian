package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;

public abstract class SmeltingRecipe implements Recipe {
    protected final Identifier location;
    protected final String group;
    protected final Ingredient ingredient;
    protected final ItemStack result;
    protected final float xp;
    protected final int time;

    public SmeltingRecipe(Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack, float f, int i) {
        this.location = identifier;
        this.group = string;
        this.ingredient = ingredient;
        this.result = itemStack;
        this.xp = f;
        this.time = i;
    }

    @Override
    public ItemStack getResult(Inventory inventory) {
        return this.result.copy();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return true;
    }

    @Override
    public DefaultedList<Ingredient> getIngredients() {
        DefaultedList<Ingredient> defaultedList = DefaultedList.ofNull();
        defaultedList.add(this.ingredient);
        return defaultedList;
    }

    public float getXp() {
        return this.xp;
    }

    @Override
    public ItemStack getResult() {
        return this.result;
    }

    public int getTime() {
        return this.time;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getGroup() {
        return this.group;
    }

    @Override
    public Identifier getId() {
        return this.location;
    }
}

