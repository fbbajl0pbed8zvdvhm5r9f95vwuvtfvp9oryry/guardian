package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

public class SmeltItemFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<SmeltItemFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).apply(instance, (Function)(SmeltItemFunction::new));
    });

    private SmeltItemFunction(List<LootItemCondition> list) {
        super(list);
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.FURNACE_SMELT;
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.isEmpty()) {
            return itemStack;
        } else {
            Optional<RecipeHolder<SmeltingRecipe>> optional = lootContext.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(new ItemStack[]{itemStack}), lootContext.getLevel());
            if (optional.isPresent()) {
                ItemStack itemStack2 = ((SmeltingRecipe)((RecipeHolder)optional.get()).value()).getResultItem(lootContext.getLevel().registryAccess());
                if (!itemStack2.isEmpty()) {
                    return itemStack2.copyWithCount(itemStack.getCount());
                }
            }

            LOGGER.warn((String)"Couldn't smelt {} because there is no smelting recipe", (Object)itemStack);
            return itemStack;
        }
    }

    public static LootItemConditionalFunction.Builder<?> smelted() {
        return simpleBuilder(SmeltItemFunction::new);
    }
}

