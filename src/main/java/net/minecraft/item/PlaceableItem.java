package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class PlaceableItem extends Item {
    private final BlockState block;

    public PlaceableItem(Block block) {
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
        this.block = block.defaultState();
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos().up();
        if (itemUseContext.getFace() == Direction.UP && world.isAir(blockPos) && this.block.getOutlineShape(world, blockPos)) {
            world.setBlockState(blockPos, this.block, 11);
            ItemStack itemStack = itemUseContext.getItem();
            PlayerEntity playerEntity = itemUseContext.getPlayer();
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
            }

            itemStack.decrease(1);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }
}

