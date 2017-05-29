package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.World;

public class ShapelessRecipe implements Recipe {
    private final ItemStack result;
    private final DefaultedList<Ingredient> ingredients;
    private final String group;

    public ShapelessRecipe(String string, ItemStack itemStack, DefaultedList<Ingredient> defaultedList) {
        this.group = string;
        this.result = itemStack;
        this.ingredients = defaultedList;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getGroup() {
        return this.group;
    }

    @Override
    public ItemStack getResult() {
        return this.result;
    }

    @Override
    public DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory) {
        DefaultedList<ItemStack> defaultedList = DefaultedList.of(craftingInventory.getSize(), ItemStack.EMPTY);

        for (int i = 0; i < defaultedList.size(); i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (itemStack.getItem().hasRecipeRemainder()) {
                defaultedList.set(i, new ItemStack(itemStack.getItem().getRecipeRemainder()));
            }
        }

        return defaultedList;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public DefaultedList<Ingredient> getIngredients() {
        return this.ingredients;
    }

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        List<Ingredient> list = Lists.newArrayList(this.ingredients);

        for (int i = 0; i < craftingInventory.getHeight(); i++) {
            for (int j = 0; j < craftingInventory.getWidth(); j++) {
                ItemStack itemStack = craftingInventory.getItem(j, i);
                if (!itemStack.isEmpty()) {
                    boolean bl = false;

                    for (Ingredient ingredient : list) {
                        if (ingredient.apply(itemStack)) {
                            bl = true;
                            list.remove(ingredient);
                            break;
                        }
                    }

                    if (!bl) {
                        return false;
                    }
                }
            }
        }

        return list.isEmpty();
    }

    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        return this.result.copy();
    }

    public static ShapelessRecipe fromJson(JsonObject jsonObject) {
        String string = JsonUtils.getStringOrDefault(jsonObject, "group", "");
        DefaultedList<Ingredient> defaultedList = ingredientsFromJson(JsonUtils.getJsonArray(jsonObject, "ingredients"));
        if (defaultedList.isEmpty()) {
            throw new JsonParseException("No ingredients for shapeless recipe");
        }

        if (defaultedList.size() > 9) {
            throw new JsonParseException("Too many ingredients for shapeless recipe");
        }

        ItemStack itemStack = ShapedRecipe.stackFromJson(JsonUtils.getJsonObject(jsonObject, "result"), true);
        return new ShapelessRecipe(string, itemStack, defaultedList);
    }

    private static DefaultedList<Ingredient> ingredientsFromJson(JsonArray jsonArray) {
        DefaultedList<Ingredient> defaultedList = DefaultedList.ofNull();

        for (int i = 0; i < jsonArray.size(); i++) {
            Ingredient ingredient = ShapedRecipe.ingredientFromJson(jsonArray.get(i));
            if (ingredient != Ingredient.EMPTY) {
                defaultedList.add(ingredient);
            }
        }

        return defaultedList;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i * j >= this.ingredients.size();
    }
}

