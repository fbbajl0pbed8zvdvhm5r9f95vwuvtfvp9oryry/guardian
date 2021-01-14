package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * LootItemFunction that tries to smelt any items using {@link RecipeType.SMELTING}.
 */
public class SmeltItemFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogManager.getLogger();

    private SmeltItemFunction(LootItemCondition[] lootItemConditions) {
        super(lootItemConditions);
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.FURNACE_SMELT;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (stack.isEmpty()) {
            return stack;
        }

        Optional<SmeltingRecipe> optional = context.getLevel()
            .getRecipeManager()
            .getRecipeFor(RecipeType.SMELTING, new SimpleContainer(stack), context.getLevel());
        if (optional.isPresent()) {
            ItemStack itemStack = optional.get().getResultItem();
            if (!itemStack.isEmpty()) {
                ItemStack itemStack2 = itemStack.copy();
                itemStack2.setCount(stack.getCount());
                return itemStack2;
            }
        }

        LOGGER.warn("Couldn't smelt {} because there is no smelting recipe", stack);
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> smelted() {
        return simpleBuilder(SmeltItemFunction::new);
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SmeltItemFunction> {
        public SmeltItemFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            return new SmeltItemFunction(conditions);
        }
    }
}

