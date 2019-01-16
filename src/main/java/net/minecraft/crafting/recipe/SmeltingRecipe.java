package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public abstract class SmeltingRecipe implements Recipe<Inventory> {
    protected final RecipeType<?> recipeType;
    protected final Identifier location;
    protected final String group;
    protected final Ingredient ingredient;
    protected final ItemStack result;
    protected final float xp;
    protected final int time;

    public SmeltingRecipe(RecipeType<?> recipeType, Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack, float f, int i) {
        this.recipeType = recipeType;
        this.location = identifier;
        this.group = string;
        this.ingredient = ingredient;
        this.result = itemStack;
        this.xp = f;
        this.time = i;
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        return this.ingredient.test(inventory.getItem(0));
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

    @Override
    public RecipeType<?> getRecipeType() {
        return this.recipeType;
    }
}

