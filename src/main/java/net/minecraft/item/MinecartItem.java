package net.minecraft.item;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.RailShape;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class MinecartItem extends Item {
    private static final DispenseBehavior DISPENSE_BEHAVIOR = new DispenseItemBehavior() {
        private final DispenseItemBehavior fallback = new DispenseItemBehavior();

        @Override
        public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
            Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
            World world = iBlockSource.getWorld();
            double d = iBlockSource.getX() + direction.getOffsetX() * 1.125;
            double e = Math.floor(iBlockSource.getY()) + direction.getOffsetY();
            double f = iBlockSource.getZ() + direction.getOffsetZ() * 1.125;
            BlockPos blockPos = iBlockSource.getPos().offset(direction);
            BlockState blockState = world.getBlockState(blockPos);
            RailShape railShape = blockState.getBlock() instanceof AbstractRailBlock
                ? blockState.get(((AbstractRailBlock)blockState.getBlock()).getShapeProperty())
                : RailShape.NORTH_SOUTH;
            double g;
            if (blockState.is(BlockTags.RAILS)) {
                if (railShape.isAscending()) {
                    g = 0.6;
                } else {
                    g = 0.1;
                }
            } else {
                if (!blockState.isAir() || !world.getBlockState(blockPos.down()).is(BlockTags.RAILS)) {
                    return this.fallback.dispense(iBlockSource, itemStack);
                }

                BlockState blockState2 = world.getBlockState(blockPos.down());
                RailShape railShape2 = blockState2.getBlock() instanceof AbstractRailBlock
                    ? blockState2.get(((AbstractRailBlock)blockState2.getBlock()).getShapeProperty())
                    : RailShape.NORTH_SOUTH;
                if (direction != Direction.DOWN && railShape2.isAscending()) {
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
            itemStack.decrease(1);
            return itemStack;
        }

        @Override
        protected void playSound(IBlockSource iBlockSource) {
            iBlockSource.getWorld().m_19194712(1000, iBlockSource.getPos(), 0);
        }
    };
    private final MinecartEntity.Type type;

    public MinecartItem(MinecartEntity.Type type, Item.Properties properties) {
        super(properties);
        this.type = type;
        DispenserBlock.registerDispenseBehavior(this, DISPENSE_BEHAVIOR);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        BlockState blockState = world.getBlockState(blockPos);
        if (!blockState.is(BlockTags.RAILS)) {
            return InteractionResult.FAIL;
        }

        ItemStack itemStack = itemUseContext.getItem();
        if (!world.isClient) {
            RailShape railShape = blockState.getBlock() instanceof AbstractRailBlock
                ? blockState.get(((AbstractRailBlock)blockState.getBlock()).getShapeProperty())
                : RailShape.NORTH_SOUTH;
            double d = 0.0;
            if (railShape.isAscending()) {
                d = 0.5;
            }

            MinecartEntity minecartEntity = MinecartEntity.create(world, blockPos.getX() + 0.5, blockPos.getY() + 0.0625 + d, blockPos.getZ() + 0.5, this.type);
            if (itemStack.hasCustomHoverName()) {
                minecartEntity.setCustomName(itemStack.getHoverName());
            }

            world.addEntity(minecartEntity);
        }

        itemStack.decrease(1);
        return InteractionResult.SUCCESS;
    }
}

