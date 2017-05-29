package net.minecraft.crafting.recipe;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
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

public class ShapedRecipe implements Recipe {
    private final int width;
    private final int height;
    private final DefaultedList<Ingredient> ingredients;
    private final ItemStack result;
    private final String group;

    public ShapedRecipe(String string, int i, int j, DefaultedList<Ingredient> defaultedList, ItemStack itemStack) {
        this.group = string;
        this.width = i;
        this.height = j;
        this.ingredients = defaultedList;
        this.result = itemStack;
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

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i >= this.width && j >= this.height;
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
                Ingredient ingredient = Ingredient.EMPTY;
                if (m >= 0 && n >= 0 && m < this.width && n < this.height) {
                    if (bl) {
                        ingredient = this.ingredients.get(this.width - m - 1 + n * this.width);
                    } else {
                        ingredient = this.ingredients.get(m + n * this.width);
                    }
                }

                if (!ingredient.apply(craftingInventory.getItem(k, l))) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        return this.getResult().copy();
    }

    public static ShapedRecipe fromJson(JsonObject jsonObject) {
        String string = JsonUtils.getStringOrDefault(jsonObject, "group", "");
        Map<String, Ingredient> map = keyFromJson(JsonUtils.getJsonObject(jsonObject, "key"));
        String[] strings = shrink(patternFromJson(JsonUtils.getJsonArray(jsonObject, "pattern")));
        int i = strings[0].length();
        int j = strings.length;
        DefaultedList<Ingredient> defaultedList = parsePattern(strings, map, i, j);
        ItemStack itemStack = stackFromJson(JsonUtils.getJsonObject(jsonObject, "result"), true);
        return new ShapedRecipe(string, i, j, defaultedList, itemStack);
    }

    @Environment(EnvType.CLIENT)
    public int getWidth() {
        return this.width;
    }

    @Environment(EnvType.CLIENT)
    public int getHeight() {
        return this.height;
    }

    private static DefaultedList<Ingredient> parsePattern(String[] strings, Map<String, Ingredient> map, int i, int j) {
        DefaultedList<Ingredient> defaultedList = DefaultedList.of(i * j, Ingredient.EMPTY);
        Set<String> set = Sets.newHashSet(map.keySet());
        set.remove(" ");

        for (int k = 0; k < strings.length; k++) {
            for (int l = 0; l < strings[k].length(); l++) {
                String string = strings[k].substring(l, l + 1);
                Ingredient ingredient = map.get(string);
                if (ingredient == null) {
                    throw new JsonSyntaxException("Pattern references symbol '" + string + "' but it's not defined in the key");
                }

                set.remove(string);
                defaultedList.set(l + i * k, ingredient);
            }
        }

        if (!set.isEmpty()) {
            throw new JsonSyntaxException("Key defines symbols that aren't used in pattern: " + set);
        } else {
            return defaultedList;
        }
    }

    @VisibleForTesting
    static String[] shrink(String... strings) {
        int i = Integer.MAX_VALUE;
        int j = 0;
        int k = 0;
        int l = 0;

        for (int m = 0; m < strings.length; m++) {
            String string = strings[m];
            i = Math.min(i, indexOfFirstNonSpace(string));
            int n = indexOfLastNonSpace(string);
            j = Math.max(j, n);
            if (n < 0) {
                if (k == m) {
                    k++;
                }

                l++;
            } else {
                l = 0;
            }
        }

        if (strings.length == l) {
            return new String[0];
        }

        String[] strings2 = new String[strings.length - l - k];

        for (int o = 0; o < strings2.length; o++) {
            strings2[o] = strings[o + k].substring(i, j + 1);
        }

        return strings2;
    }

    private static int indexOfFirstNonSpace(String string) {
        int i = 0;

        while (i < string.length() && string.charAt(i) == ' ') {
            i++;
        }

        return i;
    }

    private static int indexOfLastNonSpace(String string) {
        int i = string.length() - 1;

        while (i >= 0 && string.charAt(i) == ' ') {
            i--;
        }

        return i;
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

    private static Map<String, Ingredient> keyFromJson(JsonObject jsonObject) {
        Map<String, Ingredient> map = Maps.newHashMap();

        for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            if (entry.getKey().length() != 1) {
                throw new JsonSyntaxException("Invalid key entry: '" + entry.getKey() + "' is an invalid symbol (must be 1 character only).");
            }

            if (" ".equals(entry.getKey())) {
                throw new JsonSyntaxException("Invalid key entry: ' ' is a reserved symbol.");
            }

            map.put(entry.getKey(), ingredientFromJson(entry.getValue()));
        }

        map.put(" ", Ingredient.EMPTY);
        return map;
    }

    public static Ingredient ingredientFromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement == null || jsonElement.isJsonNull()) {
            throw new JsonSyntaxException("Item cannot be null");
        }

        if (jsonElement.isJsonObject()) {
            return Ingredient.of(new ItemStack[]{stackFromJson(jsonElement.getAsJsonObject(), false)});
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

        return Ingredient.of(itemStacks);
    }

    public static ItemStack stackFromJson(JsonObject jsonObject, boolean bl) {
        String string = JsonUtils.getString(jsonObject, "item");
        Item item = Item.REGISTRY.get(new Identifier(string));
        if (item == null) {
            throw new JsonSyntaxException("Unknown item '" + string + "'");
        }

        if (item.hasCustomData() && !jsonObject.has("data")) {
            throw new JsonParseException("Missing data for item '" + string + "'");
        }

        int i = JsonUtils.getIntegerOrDefault(jsonObject, "data", 0);
        int j = bl ? JsonUtils.getIntegerOrDefault(jsonObject, "count", 1) : 1;
        return new ItemStack(item, j, i);
    }
}

