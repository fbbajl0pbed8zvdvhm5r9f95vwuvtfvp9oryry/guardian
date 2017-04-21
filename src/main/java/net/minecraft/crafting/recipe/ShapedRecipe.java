package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.World;

public class ShapedRecipe extends Recipe {
    private final int width;
    private final int height;
    private final ItemStack[] ingredients;
    private final ItemStack result;
    private boolean copyNbt;

    public ShapedRecipe(Identifier identifier, String string, int i, int j, ItemStack[] itemStacks, ItemStack itemStack) {
        super(identifier, string);
        this.width = i;
        this.height = j;
        this.ingredients = itemStacks;

        for (int k = 0; k < this.ingredients.length; k++) {
            if (this.ingredients[k] == null) {
                this.ingredients[k] = ItemStack.EMPTY;
            }
        }

        this.result = itemStack;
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
        List<ItemStack> list = Lists.newArrayList();
        int i = 1;

        for (int j = 0; j < this.ingredients.length; j++) {
            list.add(this.ingredients[j]);
            if (i == this.width && i < 3) {
                list.add(ItemStack.EMPTY);
                if (i == 1) {
                    list.add(ItemStack.EMPTY);
                }

                i = 1;
            } else if (++i == 4) {
                i = 1;
            }
        }

        return list;
    }

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        for (int i = 0; i <= 3 - this.width; i++) {
            for (int j = 0; j <= 3 - this.height; j++) {
                if (this.matches(craftingInventory, i, j, true)) {
                    return true;
                }

                if (this.matches(craftingInventory, i, j, false)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean matches(CraftingInventory craftingInventory, int i, int j, boolean bl) {
        for (int k = 0; k < 3; k++) {
            for (int l = 0; l < 3; l++) {
                int m = k - i;
                int n = l - j;
                ItemStack itemStack = ItemStack.EMPTY;
                if (m >= 0 && n >= 0 && m < this.width && n < this.height) {
                    if (bl) {
                        itemStack = this.ingredients[this.width - m - 1 + n * this.width];
                    } else {
                        itemStack = this.ingredients[m + n * this.width];
                    }
                }

                ItemStack itemStack2 = craftingInventory.getItem(k, l);
                if (!itemStack2.isEmpty() || !itemStack.isEmpty()) {
                    if (itemStack2.isEmpty() != itemStack.isEmpty()) {
                        return false;
                    }

                    if (itemStack.getItem() != itemStack2.getItem()) {
                        return false;
                    }

                    if (itemStack.getMetadata() != 32767 && itemStack.getMetadata() != itemStack2.getMetadata()) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = this.getResult().copy();
        if (this.copyNbt) {
            for (int i = 0; i < craftingInventory.getSize(); i++) {
                ItemStack itemStack2 = craftingInventory.getItem(i);
                if (!itemStack2.isEmpty() && itemStack2.hasNbt()) {
                    itemStack.setNbt(itemStack2.getNbt().copy());
                }
            }
        }

        return itemStack;
    }

    @Override
    public int size() {
        return this.width * this.height;
    }

    @Environment(EnvType.CLIENT)
    public int getWidth() {
        return this.width;
    }

    @Environment(EnvType.CLIENT)
    public int getHeight() {
        return this.height;
    }

    public static ShapedRecipe fromJson(Identifier identifier, JsonObject jsonObject) {
        Map<String, ItemStack> map = keyFromJson(JsonUtils.getJsonObject(jsonObject, "key"));
        String string = JsonUtils.getStringOrDefault(jsonObject, "group", "");
        String[] strings = patternFromJson(JsonUtils.getJsonArray(jsonObject, "pattern"));
        int i = strings[0].length();
        int j = strings.length;
        ItemStack[] itemStacks = parsePattern(strings, map, i, j);
        ItemStack itemStack = stackFromJson(JsonUtils.getJsonObject(jsonObject, "result"), true);
        return new ShapedRecipe(identifier, string, i, j, itemStacks, itemStack);
    }

    private static ItemStack[] parsePattern(String[] strings, Map<String, ItemStack> map, int i, int j) {
        ItemStack[] itemStacks = new ItemStack[i * j];
        Set<String> set = Sets.newHashSet(map.keySet());
        set.remove(" ");

        for (int k = 0; k < strings.length; k++) {
            for (int l = 0; l < strings[k].length(); l++) {
                String string = strings[k].substring(l, l + 1);
                ItemStack itemStack = map.get(string);
                if (itemStack == null) {
                    throw new JsonSyntaxException("Pattern references symbol '" + string + "' but it's not defined in the key");
                }

                set.remove(string);
                itemStacks[l + i * k] = itemStack;
            }
        }

        if (!set.isEmpty()) {
            throw new JsonSyntaxException("Key defines symbols that aren't used in pattern: " + set.toString());
        } else {
            return itemStacks;
        }
    }

    private static String[] patternFromJson(JsonArray jsonArray) {
        String[] strings = new String[jsonArray.size()];
        if (strings.length > 3) {
            throw new JsonSyntaxException("Invalid pattern: too many rows, 3 is maximum");
        }

        if (strings.length == 0) {
            throw new JsonSyntaxException("Invalid pattern: empty pattern not allowed");
        }

        for (int i = 0; i < strings.length; i++) {
            String string = JsonUtils.asString(jsonArray.get(i), "pattern[" + i + "]");
            if (string.length() > 3) {
                throw new JsonSyntaxException("Invalid pattern: too many columns, 3 is maximum");
            }

            if (i > 0 && strings[0].length() != string.length()) {
                throw new JsonSyntaxException("Invalid pattern: each row must be the same width");
            }

            strings[i] = string;
        }

        return strings;
    }

    private static Map<String, ItemStack> keyFromJson(JsonObject jsonObject) {
        Map<String, ItemStack> map = Maps.newHashMap();

        for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            if (entry.getKey().length() != 1) {
                throw new JsonSyntaxException("Invalid key entry: '" + entry.getKey() + "' is an invalid symbol (must be 1 character only).");
            }

            if (entry.getKey().equals(" ")) {
                throw new JsonSyntaxException("Invalid key entry: ' ' is a reserved symbol.");
            }

            map.put(entry.getKey(), ingredientFromJson(entry.getValue())[0]);
        }

        map.put(" ", ItemStack.EMPTY);
        return map;
    }

    public static ItemStack[] ingredientFromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement == null || jsonElement.isJsonNull()) {
            throw new JsonSyntaxException("Item cannot be null");
        }

        if (jsonElement.isJsonObject()) {
            return new ItemStack[]{stackFromJson(jsonElement.getAsJsonObject(), false)};
        }

        if (!jsonElement.isJsonArray()) {
            throw new JsonSyntaxException("Expected item to be object or array of objects");
        }

        JsonArray jsonArray = jsonElement.getAsJsonArray();
        if (jsonArray.size() == 0) {
            throw new JsonSyntaxException("Item array cannot be empty, at least one item must be defined");
        }

        ItemStack[] itemStacks = new ItemStack[jsonArray.size()];

        for (int i = 0; i < jsonArray.size(); i++) {
            itemStacks[i] = stackFromJson(JsonUtils.asJsonObject(jsonArray.get(i), "item"), false);
        }

        return itemStacks;
    }

    public static ItemStack stackFromJson(JsonObject jsonObject, boolean bl) {
        String string = JsonUtils.getString(jsonObject, "item");
        Item item = Item.REGISTRY.get(new Identifier(string));
        if (item == null) {
            throw new JsonSyntaxException("Unknown item '" + string + "'");
        }

        int i = JsonUtils.getIntegerOrDefault(jsonObject, "data", bl ? 0 : 32767);
        int j = bl ? JsonUtils.getIntegerOrDefault(jsonObject, "count", 1) : 1;
        return new ItemStack(item, j, i);
    }
}

