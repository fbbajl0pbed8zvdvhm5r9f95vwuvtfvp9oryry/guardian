package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class BookAndQuillItem extends Item {
    public BookAndQuillItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == Blocks.LECTERN) {
            return LecternBlock.m_25650105(world, blockPos, blockState, itemUseContext.getItem()) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        } else {
            return InteractionResult.PASS;
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        playerEntity.openEditBookScreen(itemStack, interactionHand);
        playerEntity.incrementStat(Stats.USED.get(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    public static boolean isValid(@Nullable NbtCompound nbtCompound) {
        if (nbtCompound == null) {
            return false;
        }

        if (!nbtCompound.contains("pages", 9)) {
            return false;
        }

        NbtList nbtList = nbtCompound.getList("pages", 8);

        for (int i = 0; i < nbtList.size(); i++) {
            String string = nbtList.getString(i);
            if (string.length() > 32767) {
                return false;
            }
        }

        return true;
    }
}

