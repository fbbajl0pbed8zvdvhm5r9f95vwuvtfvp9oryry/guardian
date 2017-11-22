package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class PumpkinBlock extends GrowableBlock {
    protected PumpkinBlock() {
        super(Material.PUMPKIN, MapColor.ORANGE);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.SHEARS) {
            if (!world.isClient) {
                Direction direction2 = direction.getAxis() == Direction.Axis.Y ? playerEntity.getHorizontalFacing().getOpposite() : direction;
                world.playSound(playerEntity, blockPos, SoundEvents.BLOCK_PUMPKIN_CARVE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                world.setBlockState(blockPos, Blocks.CARVED_PUMPKIN.defaultState().set(CarvedPumpkinBlock.FACING, direction2), 11);
                ItemEntity itemEntity = new ItemEntity(
                    world,
                    blockPos.getX() + 0.5 + direction2.getOffsetX() * 0.65,
                    blockPos.getY() + 0.1,
                    blockPos.getZ() + 0.5 + direction2.getOffsetZ() * 0.65,
                    new ItemStack(Items.PUMPKIN_SEEDS, 4)
                );
                itemEntity.velocityX = 0.05 * direction2.getOffsetX() + world.random.nextDouble() * 0.02;
                itemEntity.velocityY = 0.05;
                itemEntity.velocityZ = 0.05 * direction2.getOffsetZ() + world.random.nextDouble() * 0.02;
                world.addEntity(itemEntity);
                itemStack.takeDamageAndBreak(1, playerEntity);
            }

            return true;
        } else {
            return super.use(blockState, world, blockPos, playerEntity, interactionHand, direction, f, g, h);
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

