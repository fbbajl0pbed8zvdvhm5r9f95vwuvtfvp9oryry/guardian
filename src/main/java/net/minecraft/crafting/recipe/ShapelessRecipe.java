package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.World;

public class ShapelessRecipe extends Recipe {
    private final ItemStack result;
    private final List<ItemStack> ingredients;

    public ShapelessRecipe(Identifier identifier, String string, ItemStack itemStack, List<ItemStack> list) {
        super(identifier, string);
        this.result = itemStack;
        this.ingredients = list;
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
    public List<ItemStack> getIngredients() {
        return this.ingredients;
    }

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        List<ItemStack> list = Lists.newArrayList(this.ingredients);

        for (int i = 0; i < craftingInventory.getHeight(); i++) {
            for (int j = 0; j < craftingInventory.getWidth(); j++) {
                ItemStack itemStack = craftingInventory.getItem(j, i);
                if (!itemStack.isEmpty()) {
                    boolean bl = false;

                    for (ItemStack itemStack2 : list) {
                        if (itemStack.getItem() == itemStack2.getItem()
                            && (itemStack2.getMetadata() == 32767 || itemStack.getMetadata() == itemStack2.getMetadata())) {
                            bl = true;
                            list.remove(itemStack2);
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

    @Override
    public int size() {
        return this.ingredients.size();
    }

    public static ShapelessRecipe fromJson(Identifier identifier, JsonObject jsonObject) {
        String string = JsonUtils.getStringOrDefault(jsonObject, "group", "");
        List<ItemStack> list = ingredientsFromJson(JsonUtils.getJsonArray(jsonObject, "ingredients"));
        ItemStack itemStack = ShapedRecipe.stackFromJson(JsonUtils.getJsonObject(jsonObject, "result"), true);
        return new ShapelessRecipe(identifier, string, itemStack, list);
    }

    private static List<ItemStack> ingredientsFromJson(JsonArray jsonArray) {
        List<ItemStack> list = Lists.newArrayList();

        for (int i = 0; i < jsonArray.size(); i++) {
            list.add(ShapedRecipe.stackFromJson(JsonUtils.asJsonObject(jsonArray.get(i), "ingredients[" + i + "]"), false));
        }

        return list;
    }
}

