package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class KnowledgeBookItem extends Item {
    private static final Logger LOGGER = LogManager.getLogger();

    public KnowledgeBookItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        NbtCompound nbtCompound = itemStack.getNbt();
        if (!playerEntity.abilities.creativeMode) {
            playerEntity.setItemInHand(interactionHand, ItemStack.EMPTY);
        }

        if (nbtCompound != null && nbtCompound.contains("Recipes", 9)) {
            if (!world.isClient) {
                NbtList nbtList = nbtCompound.getList("Recipes", 8);
                List<Recipe<?>> list = Lists.newArrayList();
                CraftingManager craftingManager = world.getServer().getCraftingManager();

                for (int i = 0; i < nbtList.size(); i++) {
                    String string = nbtList.getString(i);
                    Optional<? extends Recipe<?>> optional = craftingManager.getRecipe(new Identifier(string));
                    if (!optional.isPresent()) {
                        LOGGER.error("Invalid recipe: {}", string);
                        return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
                    }

                    list.add((Recipe<?>)optional.get());
                }

                playerEntity.unlockRecipes(list);
                playerEntity.incrementStat(Stats.USED.get(this));
            }

            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            LOGGER.error("Tag not valid: {}", nbtCompound);
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
    }
}

