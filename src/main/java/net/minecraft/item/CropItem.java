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

public class CropItem extends FoodItem {
    private final BlockState plant;

    public CropItem(int i, float f, Block block, Item.Properties properties) {
        super(i, f, false, properties);
        this.plant = block.defaultState();
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos().up();
        if (itemUseContext.getFace() == Direction.UP && world.isAir(blockPos) && this.plant.canSurvive(world, blockPos)) {
            world.setBlockState(blockPos, this.plant, 11);
            PlayerEntity playerEntity = itemUseContext.getPlayer();
            ItemStack itemStack = itemUseContext.getItem();
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
            }

            itemStack.decrease(1);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.PASS;
        }
    }
}

