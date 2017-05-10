package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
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

public class KnowledgeBookItem extends Item {
    public KnowledgeBookItem() {
        this.setMaxStackSize(1);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand).copy();
        playerEntity.setItemInHand(interactionHand, ItemStack.EMPTY);
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && this.m_48071571(nbtCompound)) {
            NbtList nbtList = nbtCompound.getList("Recipes", 8);
            List<Recipe> list = Lists.newArrayList();

            for (int i = 0; i < nbtList.size(); i++) {
                Identifier identifier = new Identifier(nbtList.getString(i));
                if (this.m_00157395(identifier)) {
                    list.add(CraftingManager.getRecipe(identifier));
                }
            }

            playerEntity.unlockRecipes(list);
            playerEntity.incrementStat(Stats.itemUsed(this));
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
    }

    private boolean m_48071571(@Nullable NbtCompound nbtCompound) {
        return nbtCompound != null && nbtCompound.contains("Recipes");
    }

    private boolean m_00157395(@Nullable Identifier identifier) {
        return identifier != null && CraftingManager.getRecipe(identifier) != null;
    }
}

