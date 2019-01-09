package net.minecraft.crafting.recipe;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public class BlastFurnaceRecipe extends SmeltingRecipe {
    public BlastFurnaceRecipe(Identifier identifier, String string, Ingredient ingredient, ItemStack itemStack, float f, int i) {
        super(identifier, string, ingredient, itemStack, f, i);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        return inventory instanceof BlastFurnaceBlockEntity && this.ingredient.test(inventory.getItem(0));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getRecipeBlock() {
        return new ItemStack(Blocks.BLAST_FURNACE);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.BLASTING;
    }

    public static class C_72477394 implements RecipeSerializer<BlastFurnaceRecipe> {
        public BlastFurnaceRecipe fromJson(Identifier identifier, JsonObject jsonObject) {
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
                return new BlastFurnaceRecipe(identifier, string, ingredient, itemStack, f, i);
            } else {
                throw new IllegalStateException(string2 + " did not exist");
            }
        }

        public BlastFurnaceRecipe deserialize(Identifier identifier, PacketByteBuf packetByteBuf) {
            String string = packetByteBuf.readString(32767);
            Ingredient ingredient = Ingredient.deserialize(packetByteBuf);
            ItemStack itemStack = packetByteBuf.readItem();
            float f = packetByteBuf.readFloat();
            int i = packetByteBuf.readVarInt();
            return new BlastFurnaceRecipe(identifier, string, ingredient, itemStack, f, i);
        }

        public void serialize(PacketByteBuf packetByteBuf, BlastFurnaceRecipe blastFurnaceRecipe) {
            packetByteBuf.writeString(blastFurnaceRecipe.group);
            blastFurnaceRecipe.ingredient.serialize(packetByteBuf);
            packetByteBuf.writeItem(blastFurnaceRecipe.result);
            packetByteBuf.writeFloat(blastFurnaceRecipe.xp);
            packetByteBuf.writeVarInt(blastFurnaceRecipe.time);
        }

        @Override
        public String getName() {
            return "blasting";
        }
    }
}

