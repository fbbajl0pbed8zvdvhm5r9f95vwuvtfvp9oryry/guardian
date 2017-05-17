package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.crafting.SmeltingManager;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FurnaceSmeltFunction extends LootItemFunction {
    private static final Logger LOGGER = LogManager.getLogger();

    public FurnaceSmeltFunction(LootItemCondition[] lootItemConditions) {
        super(lootItemConditions);
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        if (itemStack.isEmpty()) {
            return itemStack;
        } else {
            ItemStack itemStack2 = SmeltingManager.getInstance().getResult(itemStack);
            if (itemStack2.isEmpty()) {
                LOGGER.warn("Couldn't smelt {} because there is no smelting recipe", itemStack);
                return itemStack;
            } else {
                ItemStack itemStack3 = itemStack2.copy();
                itemStack3.setSize(itemStack.getSize());
                return itemStack3;
            }
        }
    }

    public static class Serializer extends LootItemFunction.Serializer<FurnaceSmeltFunction> {
        protected Serializer() {
            super(new Identifier("furnace_smelt"), FurnaceSmeltFunction.class);
        }

        public void serialize(JsonObject jsonObject, FurnaceSmeltFunction furnaceSmeltFunction, JsonSerializationContext jsonSerializationContext) {
        }

        public FurnaceSmeltFunction deserialize(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions
        ) {
            return new FurnaceSmeltFunction(lootItemConditions);
        }
    }
}

