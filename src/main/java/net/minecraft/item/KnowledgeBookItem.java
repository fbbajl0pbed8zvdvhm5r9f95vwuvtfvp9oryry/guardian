package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.List;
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
            List<Identifier> list = Lists.newArrayList();
            NbtList nbtList = nbtCompound.getList(f_65903537, 8);

            for (int i = 0; i < nbtList.size(); i++) {
                Identifier identifier = new Identifier(nbtList.getString(i));
                if (this.m_00157395(identifier)) {
                    list.add(identifier);
                }
            }

            playerEntity.unlockRecipes(list);
            playerEntity.incrementStat(Stats.itemUsed(this));
            playerEntity.setItemInHand(interactionHand, ItemStack.EMPTY);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
    }

    private boolean m_48071571(NbtCompound nbtCompound) {
        return nbtCompound == null ? false : nbtCompound.contains(f_65903537);
    }

    private boolean m_00157395(Identifier identifier) {
        return identifier == null ? false : CraftingManager.getInstance().getRecipe(identifier) != null;
    }
}

