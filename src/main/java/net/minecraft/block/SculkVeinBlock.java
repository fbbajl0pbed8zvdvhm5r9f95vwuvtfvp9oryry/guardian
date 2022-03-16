package net.minecraft.block;

import java.util.Collection;
import java.util.Random;
import net.minecraft.class_7118;
import net.minecraft.class_7124;
import net.minecraft.class_7128;
import net.minecraft.class_7130$class_7131;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.TagKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;

public class SculkVeinBlock extends AbstractLichenBlock implements class_7124, Waterloggable {
    private static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    private final class_7118 field_37632 = new class_7118(new class_7130$class_7131(this, class_7118.field_37595));
    private final class_7118 field_37633 = new class_7118(new class_7130$class_7131(this, class_7118.class_7123.SAME_POSITION));

    public SculkVeinBlock(AbstractBlock.Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(WATERLOGGED, false));
    }

    @Override
    public class_7118 method_41432() {
        return this.field_37632;
    }

    public class_7118 method_41516() {
        return this.field_37633;
    }

    public static boolean method_41514(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Collection<Direction> collection) {
        boolean bl = false;
        BlockState blockState2 = Blocks.SCULK_VEIN.getDefaultState();

        for (Direction direction : collection) {
            BlockPos blockPos2 = blockPos.offset(direction);
            if (canGrowOn(worldAccess, direction, blockPos2, worldAccess.getBlockState(blockPos2))) {
                blockState2 = blockState2.with(getProperty(direction), true);
                bl = true;
            }
        }

        if (!bl) {
            return false;
        }

        if (!blockState.getFluidState().isEmpty()) {
            blockState2 = blockState2.with(WATERLOGGED, true);
        }

        worldAccess.setBlockState(blockPos, blockState2, Block.NOTIFY_ALL);
        return true;
    }

    @Override
    public void method_41468(WorldAccess worldAccess, BlockState blockState, BlockPos blockPos, Random random) {
        if (blockState.isOf(this)) {
            for (Direction direction : DIRECTIONS) {
                BooleanProperty booleanProperty = getProperty(direction);
                if (blockState.get(booleanProperty) && worldAccess.getBlockState(blockPos.offset(direction)).isOf(Blocks.SCULK)) {
                    blockState = blockState.with(booleanProperty, false);
                }
            }

            if (!hasAnyDirection(blockState)) {
                FluidState fluidState = worldAccess.getFluidState(blockPos);
                blockState = (fluidState.isEmpty() ? Blocks.AIR : Blocks.WATER).getDefaultState();
            }

            worldAccess.setBlockState(blockPos, blockState, Block.NOTIFY_ALL);
            class_7124.super.method_41468(worldAccess, blockState, blockPos, random);
        }
    }

    @Override
    public int method_41471(class_7128.class_7129 lvt1, WorldAccess worldAccess, BlockPos blockPos, Random random, class_7128 lvt5, boolean bl) {
        if (bl && this.method_41515(lvt5, worldAccess, lvt1.method_41495(), random)) {
            return lvt1.method_41508() - 1;
        } else {
            return random.nextInt(lvt5.method_41490()) == 0 ? MathHelper.floor(lvt1.method_41508() * 0.5F) : lvt1.method_41508();
        }
    }

    private boolean method_41515(class_7128 lvt1, WorldAccess worldAccess, BlockPos blockPos, Random random) {
        BlockState blockState = worldAccess.getBlockState(blockPos);
        TagKey<Block> tagKey = lvt1.method_41487();

        for (Direction direction : Direction.shuffle(random)) {
            if (hasDirection(blockState, direction)) {
                BlockPos blockPos2 = blockPos.offset(direction);
                if (worldAccess.getBlockState(blockPos2).isIn(tagKey)) {
                    BlockState blockState2 = Blocks.SCULK.getDefaultState();
                    worldAccess.setBlockState(blockPos2, blockState2, Block.NOTIFY_ALL);
                    worldAccess.playSound(null, blockPos2, SoundEvents.BLOCK_SCULK_SPREAD, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    this.field_37632.method_41452(blockState2, worldAccess, blockPos2, lvt1.method_41492());
                    Direction direction2 = direction.getOpposite();

                    for (Direction direction3 : DIRECTIONS) {
                        if (direction3 != direction2) {
                            BlockPos blockPos3 = blockPos2.offset(direction3);
                            BlockState blockState3 = worldAccess.getBlockState(blockPos3);
                            if (blockState3.isOf(this)) {
                                this.method_41468(worldAccess, blockState3, blockPos3, random);
                            }
                        }
                    }

                    return true;
                }
            }
        }

        return false;
    }

    public static boolean method_41513(WorldAccess worldAccess, BlockState blockState, BlockPos blockPos) {
        if (!blockState.isOf(Blocks.SCULK_VEIN)) {
            return false;
        }

        for (Direction direction : DIRECTIONS) {
            if (hasDirection(blockState, direction) && worldAccess.getBlockState(blockPos.offset(direction)).isIn(BlockTags.SCULK_REPLACEABLE)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlockState getStateForNeighborUpdate(
        BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos
    ) {
        if (state.get(WATERLOGGED)) {
            world.createAndScheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }

        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(WATERLOGGED);
    }

    @Override
    public boolean canReplace(BlockState state, ItemPlacementContext context) {
        return !context.getStack().isOf(Items.SCULK_VEIN) || super.canReplace(state, context);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public PistonBehavior getPistonBehavior(BlockState state) {
        return PistonBehavior.DESTROY;
    }
}

