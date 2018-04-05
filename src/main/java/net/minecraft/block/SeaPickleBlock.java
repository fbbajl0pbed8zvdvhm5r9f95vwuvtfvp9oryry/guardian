package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class SeaPickleBlock extends PlantBlock implements Fertilizable, Bucketable, LiquidBlockContainer {
    public static final IntegerProperty PICKLES = IntegerProperty.of("pickles", 1, 4);
    public static final BooleanProperty WATERLOGGED = BooleanProperty.of("waterlogged");
    protected static final VoxelShape ONE_SHAPE = VoxelShapes.block(0.3125, 0.0, 0.3125, 0.625, 0.375, 0.625);
    protected static final VoxelShape TWO_SHAPE = VoxelShapes.block(0.19375, 0.0, 0.19375, 0.78125, 0.375, 0.78125);
    protected static final VoxelShape THREE_SHAPE = VoxelShapes.block(0.1125, 0.0, 0.1125, 0.825, 0.375, 0.825);
    protected static final VoxelShape FOUR_SHAPE = VoxelShapes.block(0.125, 0.0, 0.145, 0.885, 0.4375, 0.885);

    protected SeaPickleBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(PICKLES, 1).set(WATERLOGGED, true));
    }

    @Override
    public int getLight(BlockState blockState) {
        if (this.isDead(blockState)) {
            return 0;
        }

        int i = blockState.get(PICKLES);
        return super.getLight(blockState) + 2 * i + (i - 2);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        return super.getPlacementState(blockPlaceContext).set(WATERLOGGED, fluidState.isFalling() && fluidState.getFluid() == Fluids.EMPTY);
    }

    private boolean isDead(BlockState blockState) {
        return !blockState.get(WATERLOGGED);
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.isSolid();
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        return this.canBePlacedOn(worldView.getBlockState(blockPos2), worldView, blockPos2);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (!blockState.canSurvive(worldAccess, blockPos)) {
            return Blocks.AIR.defaultState();
        }

        if (blockState.get(WATERLOGGED)) {
            worldAccess.scheduleTick(blockPos, this, Fluids.EMPTY.getTickRate(worldAccess));
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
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
        if (itemStack.getItem() == Blocks.SEA_PICKLE.asItem()) {
            int i = blockState.get(PICKLES);
            if (i < 4) {
                world.setBlockState(blockPos, blockState.set(PICKLES, i + 1), 2);
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.decrease(1);
                }

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        switch (blockState.get(PICKLES)) {
            case 1:
                return ONE_SHAPE;
            case 2:
                return TWO_SHAPE;
            case 3:
                return THREE_SHAPE;
            case 4:
                return FOUR_SHAPE;
            default:
                return ONE_SHAPE;
        }
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, false), 3);
            return Fluids.EMPTY;
        } else {
            return Fluids.LAVA;
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.EMPTY.createState(8, false, true) : super.getFluidState(blockState);
    }

    @Override
    public boolean canPlaceLiquid(WorldView worldView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return !blockState.get(WATERLOGGED) && fluid == Fluids.EMPTY;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (!blockState.get(WATERLOGGED) && fluidState.getFluid() == Fluids.EMPTY) {
            if (!worldAccess.isClient()) {
                worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, true), 3);
                worldAccess.scheduleTick(blockPos, this, fluidState.getFluid().getTickRate(worldAccess));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, PICKLES, WATERLOGGED);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return blockState.get(PICKLES);
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(WATERLOGGED)) {
            this.getFluidState(blockState).m_75674090(world, blockPos);
        }
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        if (!this.isDead(blockState) && world.getBlockState(blockPos.down()).is(BlockTags.LIVE_CORAL)) {
            int i = 5;
            int j = 1;
            int k = 2;
            int l = 0;
            int m = blockPos.getX() - 2;
            int n = 0;

            for (int o = 0; o < 5; o++) {
                for (int p = 0; p < j; p++) {
                    int q = 2 + blockPos.getY() - 1;

                    for (int r = q - 2; r < q; r++) {
                        BlockPos blockPos2 = new BlockPos(m + o, r, blockPos.getZ() - n + p);
                        if (blockPos2 != blockPos && random.nextInt(3) == 0 && world.getBlockState(blockPos2).getBlock() == Blocks.WATER) {
                            BlockState blockState2 = world.getBlockState(blockPos2.down());
                            if (blockState2.is(BlockTags.LIVE_CORAL)) {
                                world.setBlockState(blockPos2, Blocks.SEA_PICKLE.defaultState().set(PICKLES, random.nextInt(4) + 1), 3);
                            }
                        }
                    }
                }

                if (l < 2) {
                    j += 2;
                    n++;
                } else {
                    j -= 2;
                    n--;
                }

                l++;
            }

            world.setBlockState(blockPos, blockState.set(PICKLES, 4), 2);
        }
    }
}

