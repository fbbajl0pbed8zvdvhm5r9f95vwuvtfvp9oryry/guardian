package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.util.Optional;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

public class SmeltItemFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();

    SmeltItemFunction(LootItemCondition[] lootItemConditions) {
        super(lootItemConditions);
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.FURNACE_SMELT;
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.isEmpty()) {
            return itemStack;
        } else {
            Optional<SmeltingRecipe> optional = lootContext.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(new ItemStack[]{itemStack}), lootContext.getLevel());
            if (optional.isPresent()) {
                ItemStack itemStack2 = ((SmeltingRecipe)optional.get()).getResultItem(lootContext.getLevel().registryAccess());
                if (!itemStack2.isEmpty()) {
                    ItemStack itemStack3 = itemStack2.copy();
                    itemStack3.setCount(itemStack.getCount());
                    return itemStack3;
                }
            }

            LOGGER.warn((String)"Couldn't smelt {} because there is no smelting recipe", (Object)itemStack);
            return itemStack;
        }
    }

    public static LootItemConditionalFunction.Builder<?> smelted() {
        return simpleBuilder(SmeltItemFunction::new);
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SmeltItemFunction> {
        public SmeltItemFunction deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            return new SmeltItemFunction(lootItemConditions);
        }
    }
}

