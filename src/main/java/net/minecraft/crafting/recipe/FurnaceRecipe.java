package net.minecraft.crafting.recipe;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_79922544;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public class FurnaceRecipe extends SmeltingRecipe {
    public FurnaceRecipe(Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack, float f, int i) {
        super(identifier, string, ingredient, itemStack, f, i);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        return inventory instanceof C_79922544 && this.ingredient.test(inventory.getItem(0));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getRecipeBlock() {
        return new ItemStack(Blocks.FURNACE);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.SMELTING;
    }

    public static class C_78139962 implements RecipeSerializer<FurnaceRecipe> {
        public FurnaceRecipe fromJson(Identifier identifier, JsonObject jsonObject) {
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
                return new FurnaceRecipe(identifier, string, ingredient, itemStack, f, i);
            } else {
                throw new IllegalStateException(string2 + " did not exist");
            }
        }

        public FurnaceRecipe deserialize(Identifier identifier, PacketByteBuf packetByteBuf) {
            String string = packetByteBuf.readString(32767);
            Ingredient ingredient = Ingredient.deserialize(packetByteBuf);
            ItemStack itemStack = packetByteBuf.readItem();
            float f = packetByteBuf.readFloat();
            int i = packetByteBuf.readVarInt();
            return new FurnaceRecipe(identifier, string, ingredient, itemStack, f, i);
        }

        public void serialize(PacketByteBuf packetByteBuf, FurnaceRecipe furnaceRecipe) {
            packetByteBuf.writeString(furnaceRecipe.group);
            furnaceRecipe.ingredient.serialize(packetByteBuf);
            packetByteBuf.writeItem(furnaceRecipe.result);
            packetByteBuf.writeFloat(furnaceRecipe.xp);
            packetByteBuf.writeVarInt(furnaceRecipe.time);
        }

        @Override
        public String getName() {
            return "smelting";
        }
    }
}

