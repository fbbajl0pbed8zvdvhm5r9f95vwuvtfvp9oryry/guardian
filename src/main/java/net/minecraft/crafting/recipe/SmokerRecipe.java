package net.minecraft.crafting.recipe;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SmokerBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public class SmokerRecipe extends SmeltingRecipe {
    public SmokerRecipe(Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack, float f, int i) {
        super(identifier, string, ingredient, itemStack, f, i);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        return inventory instanceof SmokerBlockEntity && this.ingredient.test(inventory.getItem(0));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getRecipeBlock() {
        return new ItemStack(Blocks.SMOKER);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.SMOKING;
    }

    public static class C_82075588 implements RecipeSerializer<SmokerRecipe> {
        public SmokerRecipe fromJson(Identifier identifier, JsonObject jsonObject) {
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
                int i = JsonUtils.getIntegerOrDefault(jsonObject, "cookingtime", 100);
                return new SmokerRecipe(identifier, string, ingredient, itemStack, f, i);
            } else {
                throw new IllegalStateException(string2 + " did not exist");
            }
        }

        public SmokerRecipe deserialize(Identifier identifier, PacketByteBuf packetByteBuf) {
            String string = packetByteBuf.readString(32767);
            Ingredient ingredient = Ingredient.deserialize(packetByteBuf);
            ItemStack itemStack = packetByteBuf.readItem();
            float f = packetByteBuf.readFloat();
            int i = packetByteBuf.readVarInt();
            return new SmokerRecipe(identifier, string, ingredient, itemStack, f, i);
        }

        public void serialize(PacketByteBuf packetByteBuf, SmokerRecipe smokerRecipe) {
            packetByteBuf.writeString(smokerRecipe.group);
            smokerRecipe.ingredient.serialize(packetByteBuf);
            packetByteBuf.writeItem(smokerRecipe.result);
            packetByteBuf.writeFloat(smokerRecipe.xp);
            packetByteBuf.writeVarInt(smokerRecipe.time);
        }

        @Override
        public String getName() {
            return "smoking";
        }
    }
}

