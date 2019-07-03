package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BambooLeaves;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.SwordItem;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.tag.BlockTags;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class BambooBlock extends Block implements Fertilizable {
    protected static final VoxelShape f_26860082 = Block.block(5.0, 0.0, 5.0, 11.0, 16.0, 11.0);
    protected static final VoxelShape f_48388690 = Block.block(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
    protected static final VoxelShape f_32959875 = Block.block(6.5, 0.0, 6.5, 9.5, 16.0, 9.5);
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_1;
    public static final EnumProperty<BambooLeaves> LEAVES = net.minecraft.state.property.Properties.BAMBOO_LEAVES;
    public static final IntegerProperty STAGE = net.minecraft.state.property.Properties.STAGE;

    public BambooBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0).set(LEAVES, BambooLeaves.NONE).set(STAGE, 0));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, LEAVES, STAGE);
    }

    @Override
    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.XZ;
    }

    @Override
    public boolean propagatesSkyLight(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return true;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        VoxelShape voxelShape = blockState.get(LEAVES) == BambooLeaves.LARGE ? f_48388690 : f_26860082;
        Vec3d vec3d = blockState.getOffset(blockView, blockPos);
        return voxelShape.move(vec3d.x, vec3d.y, vec3d.z);
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        Vec3d vec3d = blockState.getOffset(blockView, blockPos);
        return f_32959875.move(vec3d.x, vec3d.y, vec3d.z);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        FluidState fluidState = blockPlaceContext.getWorld().getFluidState(blockPlaceContext.getPos());
        if (!fluidState.isEmpty()) {
            return null;
        }

        BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos().down());
        if (blockState.is(BlockTags.BAMBOO_PLANTABLE_ON)) {
            Block block = blockState.getBlock();
            if (block == Blocks.BAMBOO_SAPLING) {
                return this.defaultState().set(AGE, 0);
            } else if (block == Blocks.BAMBOO) {
                int i = blockState.get(AGE) > 0 ? 1 : 0;
                return this.defaultState().set(AGE, i);
            } else {
                return Blocks.BAMBOO_SAPLING.defaultState();
            }
        } else {
            return null;
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!blockState.canSurvive(world, blockPos)) {
            world.breakBlock(blockPos, true);
        } else if (blockState.get(STAGE) == 0) {
            if (random.nextInt(3) == 0 && world.isAir(blockPos.up()) && world.getLight(blockPos.up(), 0) >= 9) {
                int i = this.m_37821323(world, blockPos) + 1;
                if (i < 16) {
                    this.m_20849766(blockState, world, blockPos, random, i);
                }
            }
        }
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return worldView.getBlockState(blockPos.down()).is(BlockTags.BAMBOO_PLANTABLE_ON);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (!blockState.canSurvive(worldAccess, blockPos)) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 1);
        }

        if (direction == Direction.UP && blockState2.getBlock() == Blocks.BAMBOO && blockState2.get(AGE) > blockState.get(AGE)) {
            worldAccess.setBlockState(blockPos, blockState.m_70434050(AGE), 2);
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean canGrow(BlockView blockView, BlockPos blockPos, BlockState blockState, boolean bl) {
        int i = this.m_33918345(blockView, blockPos);
        int j = this.m_37821323(blockView, blockPos);
        return i + j + 1 < 16 && blockView.getBlockState(blockPos.up(i)).get(STAGE) != 1;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        int i = this.m_33918345(world, blockPos);
        int j = this.m_37821323(world, blockPos);
        int k = i + j + 1;
        int l = 1 + random.nextInt(2);

        for (int m = 0; m < l; m++) {
            BlockPos blockPos2 = blockPos.up(i);
            BlockState blockState2 = world.getBlockState(blockPos2);
            if (k >= 16 || blockState2.get(STAGE) == 1 || !world.isAir(blockPos2.up())) {
                return;
            }

            this.m_20849766(blockState2, world, blockPos2, random, k);
            i++;
            k++;
        }
    }

    @Override
    public float getMiningSpeed(BlockState blockState, PlayerEntity playerEntity, BlockView blockView, BlockPos blockPos) {
        return playerEntity.getItemInMainHand().getItem() instanceof SwordItem ? 1.0F : super.getMiningSpeed(blockState, playerEntity, blockView, blockPos);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    protected void m_20849766(BlockState blockState, World world, BlockPos blockPos, Random random, int i) {
        BlockState blockState2 = world.getBlockState(blockPos.down());
        BlockPos blockPos2 = blockPos.down(2);
        BlockState blockState3 = world.getBlockState(blockPos2);
        BambooLeaves bambooLeaves = BambooLeaves.NONE;
        if (i >= 1) {
            if (blockState2.getBlock() != Blocks.BAMBOO || blockState2.get(LEAVES) == BambooLeaves.NONE) {
                bambooLeaves = BambooLeaves.SMALL;
            } else if (blockState2.getBlock() == Blocks.BAMBOO && blockState2.get(LEAVES) != BambooLeaves.NONE) {
                bambooLeaves = BambooLeaves.LARGE;
                if (blockState3.getBlock() == Blocks.BAMBOO) {
                    world.setBlockState(blockPos.down(), blockState2.set(LEAVES, BambooLeaves.SMALL), 3);
                    world.setBlockState(blockPos2, blockState3.set(LEAVES, BambooLeaves.NONE), 3);
                }
            }
        }

        int j = blockState.get(AGE) != 1 && blockState3.getBlock() != Blocks.BAMBOO ? 0 : 1;
        int k = (i < 11 || !(random.nextFloat() < 0.25F)) && i != 15 ? 0 : 1;
        world.setBlockState(blockPos.up(), this.defaultState().set(AGE, j).set(LEAVES, bambooLeaves).set(STAGE, k), 3);
    }

    protected int m_33918345(BlockView blockView, BlockPos blockPos) {
        int i = 0;

        while (i < 16 && blockView.getBlockState(blockPos.up(i + 1)).getBlock() == Blocks.BAMBOO) {
            i++;
        }

        return i;
    }

    protected int m_37821323(BlockView blockView, BlockPos blockPos) {
        int i = 0;

        while (i < 16 && blockView.getBlockState(blockPos.down(i + 1)).getBlock() == Blocks.BAMBOO) {
            i++;
        }

        return i;
    }
}

