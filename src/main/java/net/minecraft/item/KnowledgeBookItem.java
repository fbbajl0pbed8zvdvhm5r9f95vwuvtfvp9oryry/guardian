package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.List;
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

    public KnowledgeBookItem() {
        this.setMaxStackSize(1);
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
                List<Recipe> list = Lists.newArrayList();

                for (int i = 0; i < nbtList.size(); i++) {
                    Recipe recipe = CraftingManager.getRecipe(new Identifier(nbtList.getString(i)));
                    if (recipe != null) {
                        list.add(recipe);
                    }
                }

                playerEntity.unlockRecipes(list);
                playerEntity.incrementStat(Stats.itemUsed(this));
            }

            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
    }
}

