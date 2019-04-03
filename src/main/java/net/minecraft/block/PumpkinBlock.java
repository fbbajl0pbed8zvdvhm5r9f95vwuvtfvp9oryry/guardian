package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class PumpkinBlock extends GrowableBlock {
    protected PumpkinBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.SHEARS) {
            if (!world.isClient) {
                Direction direction = blockHitResult.getFace();
                Direction direction2 = direction.getAxis() == Direction.Axis.Y ? playerEntity.getHorizontalFacing().getOpposite() : direction;
                world.playSound(null, blockPos, SoundEvents.BLOCK_PUMPKIN_CARVE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                world.setBlockState(blockPos, Blocks.CARVED_PUMPKIN.defaultState().set(CarvedPumpkinBlock.FACING, direction2), 11);
                ItemEntity itemEntity = new ItemEntity(
                    world,
                    blockPos.getX() + 0.5 + direction2.getOffsetX() * 0.65,
                    blockPos.getY() + 0.1,
                    blockPos.getZ() + 0.5 + direction2.getOffsetZ() * 0.65,
                    new ItemStack(Items.PUMPKIN_SEEDS, 4)
                );
                itemEntity.m_32166403(
                    0.05 * direction2.getOffsetX() + world.random.nextDouble() * 0.02, 0.05, 0.05 * direction2.getOffsetZ() + world.random.nextDouble() * 0.02
                );
                world.addEntity(itemEntity);
                itemStack.takeDamageAndBreak(1, playerEntity, playerEntityx -> playerEntityx.m_93838015(interactionHand));
            }

            return true;
        } else {
            return super.use(blockState, world, blockPos, playerEntity, interactionHand, blockHitResult);
        }
    }

    @Override
    public StemBlock getStemBlock() {
        return (StemBlock)Blocks.PUMPKIN_STEM;
    }

    @Override
    public AttachedPlantStem getAttachedPlantStem() {
        return (AttachedPlantStem)Blocks.ATTACHED_PUMPKIN_STEM;
    }
}

