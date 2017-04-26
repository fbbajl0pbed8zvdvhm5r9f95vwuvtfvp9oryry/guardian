package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.crafting.CraftingManager;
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
    private static String f_65903537 = "Recipes";

    public KnowledgeBookItem() {
        this.setMaxStackSize(1);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && this.m_48071571(nbtCompound)) {
            NbtList nbtList = nbtCompound.getList(f_65903537, 8);
            Identifier[] identifiers = new Identifier[nbtList.size()];

            for (int i = 0; i < nbtList.size(); i++) {
                Identifier identifier = new Identifier(nbtList.getString(i));
                if (this.m_00157395(identifier)) {
                    identifiers[i] = identifier;
                }
            }

            playerEntity.unlockRecipes(identifiers);
            playerEntity.incrementStat(Stats.itemUsed(this));
            playerEntity.setItemInHand(interactionHand, ItemStack.EMPTY);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
    }

    private boolean m_48071571(@Nullable NbtCompound nbtCompound) {
        return nbtCompound != null && nbtCompound.contains(f_65903537);
    }

    private boolean m_00157395(@Nullable Identifier identifier) {
        return identifier != null && CraftingManager.getRecipe(identifier) != null;
    }
}

