package net.minecraft.crafting.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.World;

public class ShapelessRecipe implements CraftingRecipe {
    private final Identifier location;
    private final String group;
    private final ItemStack result;
    private final DefaultedList<Ingredient> ingredients;

    public ShapelessRecipe(Identifier identifier, String string, ItemStack itemStack, DefaultedList<Ingredient> defaultedList) {
        this.location = identifier;
        this.group = string;
        this.result = itemStack;
        this.ingredients = defaultedList;
    }

    @Override
    public Identifier getId() {
        return this.location;
    }

    @Override
    public RecipeSerializers<?> getSerializer() {
        return RecipeSerializers.SHAPELESS_RECIPE;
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
    public DefaultedList<Ingredient> getIngredients() {
        return this.ingredients;
    }

    public boolean matches(CraftingInventory craftingInventory, World world) {
        StackedContents stackedContents = new StackedContents();
        int i = 0;

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack = craftingInventory.getItem(j);
            if (!itemStack.isEmpty()) {
                i++;
                stackedContents.m_32241134(itemStack, 1);
            }
        }

        return i == this.ingredients.size() && stackedContents.canCraft(this, null);
    }

    public ItemStack getResult(CraftingInventory craftingInventory) {
        return this.result.copy();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean fits(int i, int j) {
        return i * j >= this.ingredients.size();
    }

    public static class Serializer implements RecipeSerializers<ShapelessRecipe> {
        public ShapelessRecipe m_25437233(Identifier identifier, JsonObject jsonObject) {
            String string = JsonUtils.getStringOrDefault(jsonObject, "group", "");
            DefaultedList<Ingredient> defaultedList = ingredientsFromJson(JsonUtils.getJsonArray(jsonObject, "ingredients"));
            if (defaultedList.isEmpty()) {
                throw new JsonParseException("No ingredients for shapeless recipe");
            }

            if (defaultedList.size() > 9) {
                throw new JsonParseException("Too many ingredients for shapeless recipe");
            }

            ItemStack itemStack = ShapedRecipe.stackFromJson(JsonUtils.getJsonObject(jsonObject, "result"));
            return new ShapelessRecipe(identifier, string, itemStack, defaultedList);
        }

        private static DefaultedList<Ingredient> ingredientsFromJson(JsonArray jsonArray) {
            DefaultedList<Ingredient> defaultedList = DefaultedList.ofNull();

            for (int i = 0; i < jsonArray.size(); i++) {
                Ingredient ingredient = Ingredient.fromJson(jsonArray.get(i));
                if (!ingredient.isEmpty()) {
                    defaultedList.add(ingredient);
                }
            }

            return defaultedList;
        }

        public ShapelessRecipe m_41325740(Identifier identifier, PacketByteBuf packetByteBuf) {
            String string = packetByteBuf.readString(32767);
            int i = packetByteBuf.readVarInt();
            DefaultedList<Ingredient> defaultedList = DefaultedList.of(i, Ingredient.EMPTY);

            for (int j = 0; j < defaultedList.size(); j++) {
                defaultedList.set(j, Ingredient.deserialize(packetByteBuf));
            }

            ItemStack itemStack = packetByteBuf.readItem();
            return new ShapelessRecipe(identifier, string, itemStack, defaultedList);
        }

        public void m_83687248(PacketByteBuf packetByteBuf, ShapelessRecipe shapelessRecipe) {
            packetByteBuf.writeString(shapelessRecipe.group);
            packetByteBuf.writeVarInt(shapelessRecipe.ingredients.size());

            for (Ingredient ingredient : shapelessRecipe.ingredients) {
                ingredient.serialize(packetByteBuf);
            }

            packetByteBuf.writeItem(shapelessRecipe.result);
        }
    }
}

