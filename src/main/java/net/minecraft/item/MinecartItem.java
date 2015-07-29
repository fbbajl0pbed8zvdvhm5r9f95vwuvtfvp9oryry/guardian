package net.minecraft.item;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class MinecartItem extends Item {
    private static final DispenseBehavior DISPENSE_BEHAVIOR = new DispenseItemBehavior() {
        private final DispenseItemBehavior fallback = new DispenseItemBehavior();

        @Override
        public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
            Direction direction = DispenserBlock.getDirection(iBlockSource.getBlockMetadata());
            World world = iBlockSource.getWorld();
            double d = iBlockSource.getX() + direction.getOffsetX() * 1.125;
            double e = Math.floor(iBlockSource.getY()) + direction.getOffsetY();
            double f = iBlockSource.getZ() + direction.getOffsetZ() * 1.125;
            BlockPos blockPos = iBlockSource.getPos().offset(direction);
            BlockState blockState = world.getBlockState(blockPos);
            AbstractRailBlock.Shape shape = blockState.getBlock() instanceof AbstractRailBlock
                ? blockState.get(((AbstractRailBlock)blockState.getBlock()).getShapeProperty())
                : AbstractRailBlock.Shape.NORTH_SOUTH;
            double g;
            if (AbstractRailBlock.isRail(blockState)) {
                if (shape.isAscending()) {
                    g = 0.6;
                } else {
                    g = 0.1;
                }
            } else {
                if (blockState.getBlock().getMaterial() != Material.AIR || !AbstractRailBlock.isRail(world.getBlockState(blockPos.down()))) {
                    return this.fallback.dispense(iBlockSource, itemStack);
                }

                BlockState blockState2 = world.getBlockState(blockPos.down());
                AbstractRailBlock.Shape shape2 = blockState2.getBlock() instanceof AbstractRailBlock
                    ? blockState2.get(((AbstractRailBlock)blockState2.getBlock()).getShapeProperty())
                    : AbstractRailBlock.Shape.NORTH_SOUTH;
                if (direction != Direction.DOWN && shape2.isAscending()) {
                    g = -0.4;
                } else {
                    g = -0.9;
                }
            }

            MinecartEntity minecartEntity = MinecartEntity.create(world, d, e + g, f, ((MinecartItem)itemStack.getItem()).type);
            if (itemStack.hasCustomHoverName()) {
                minecartEntity.setCustomName(itemStack.getHoverName());
            }

            world.addEntity(minecartEntity);
            itemStack.split(1);
            return itemStack;
        }

        @Override
        protected void playSound(IBlockSource iBlockSource) {
            iBlockSource.getWorld().doEvent(1000, iBlockSource.getPos(), 0);
        }
    };
    private final MinecartEntity.Type type;

    public MinecartItem(MinecartEntity.Type type) {
        this.maxStackSize = 1;
        this.type = type;
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
        DispenserBlock.BEHAVIORS.put(this, DISPENSE_BEHAVIOR);
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        BlockState blockState = world.getBlockState(blockPos);
        if (AbstractRailBlock.isRail(blockState)) {
            if (!world.isClient) {
                AbstractRailBlock.Shape shape = blockState.getBlock() instanceof AbstractRailBlock
                    ? blockState.get(((AbstractRailBlock)blockState.getBlock()).getShapeProperty())
                    : AbstractRailBlock.Shape.NORTH_SOUTH;
                double d = 0.0;
                if (shape.isAscending()) {
                    d = 0.5;
                }

                MinecartEntity minecartEntity = MinecartEntity.create(
                    world, blockPos.getX() + 0.5, blockPos.getY() + 0.0625 + d, blockPos.getZ() + 0.5, this.type
                );
                if (itemStack.hasCustomHoverName()) {
                    minecartEntity.setCustomName(itemStack.getHoverName());
                }

                world.addEntity(minecartEntity);
            }

            itemStack.size--;
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.CANT_USE;
        }
    }
}

