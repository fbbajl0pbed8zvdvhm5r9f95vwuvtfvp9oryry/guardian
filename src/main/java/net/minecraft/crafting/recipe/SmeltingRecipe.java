package net.minecraft.crafting.recipe;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public class SmeltingRecipe implements Recipe {
    private final Identifier location;
    private final String group;
    private final Ingredient ingredient;
    private final ItemStack result;
    private final float xp;
    private final int time;

    public SmeltingRecipe(Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack, float f, int i) {
        this.location = identifier;
        this.group = string;
        this.ingredient = ingredient;
        this.result = itemStack;
        this.xp = f;
        this.time = i;
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        return inventory instanceof FurnaceBlockEntity && this.ingredient.test(inventory.getItem(0));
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
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.SMELTING;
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

    @Environment(EnvType.CLIENT)
    @Override
    public String getGroup() {
        return this.group;
    }

    public int getTime() {
        return this.time;
    }

    @Override
    public Identifier getId() {
        return this.location;
    }

    public static class Serializer implements RecipeSerializer<SmeltingRecipe> {
        public SmeltingRecipe fromJson(Identifier identifier, JsonObject jsonObject) {
            String string = JsonUtils.getStringOrDefault(jsonObject, "group", "");
            Ingredient ingredient;
            if (JsonUtils.hasJsonArray(jsonObject, "ingredient")) {
                ingredient = Ingredient.fromJson(JsonUtils.getJsonArray(jsonObject, "ingredient"));
            } else {
                ingredient = Ingredient.fromJson(JsonUtils.getJsonObject(jsonObject, "ingredient"));
            }

            String string2 = JsonUtils.getString(jsonObject, "result");
            Item item = Registry.ITEM.getOrDefault(new Identifier(string2));
            if (item != null) {
                ItemStack itemStack = new ItemStack(item);
                float f = JsonUtils.getFloatOrDefault(jsonObject, "experience", 0.0F);
                int i = JsonUtils.getIntegerOrDefault(jsonObject, "cookingtime", 200);
                return new SmeltingRecipe(identifier, string, ingredient, itemStack, f, i);
            } else {
                throw new IllegalStateException(string2 + " did not exist");
            }
        }

        public SmeltingRecipe deserialize(Identifier identifier, PacketByteBuf packetByteBuf) {
            String string = packetByteBuf.readString(32767);
            Ingredient ingredient = Ingredient.deserialize(packetByteBuf);
            ItemStack itemStack = packetByteBuf.readItem();
            float f = packetByteBuf.readFloat();
            int i = packetByteBuf.readVarInt();
            return new SmeltingRecipe(identifier, string, ingredient, itemStack, f, i);
        }

        public void serialize(PacketByteBuf packetByteBuf, SmeltingRecipe smeltingRecipe) {
            packetByteBuf.writeString(smeltingRecipe.group);
            smeltingRecipe.ingredient.serialize(packetByteBuf);
            packetByteBuf.writeItem(smeltingRecipe.result);
            packetByteBuf.writeFloat(smeltingRecipe.xp);
            packetByteBuf.writeVarInt(smeltingRecipe.time);
        }

        @Override
        public String getName() {
            return "smelting";
        }
    }
}

