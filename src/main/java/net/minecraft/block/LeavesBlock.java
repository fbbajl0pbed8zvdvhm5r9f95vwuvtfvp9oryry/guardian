package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class LeavesBlock extends Block {
    public static final IntegerProperty DISTANCE = net.minecraft.state.property.Properties.DISTANCE;
    public static final BooleanProperty PERSISTENT = net.minecraft.state.property.Properties.PERSISTENT;
    protected static boolean culling;

    public LeavesBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(DISTANCE, 7).set(PERSISTENT, false));
    }

    @Override
    public boolean ticksRandomly(BlockState blockState) {
        return blockState.get(DISTANCE) == 7 && !blockState.get(PERSISTENT);
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!blockState.get(PERSISTENT) && blockState.get(DISTANCE) == 7) {
            dropItems(blockState, world, blockPos);
            world.removeBlock(blockPos, false);
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        world.setBlockState(blockPos, updateDistance(blockState, world, blockPos), 3);
    }

    @Override
    public int getOpacity(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return 1;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        int i = getDistance(blockState2) + 1;
        if (i != 1 || blockState.get(DISTANCE) != i) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 1);
        }

        return blockState;
    }

    private static BlockState updateDistance(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos) {
        int i = 7;

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (Direction direction : Direction.values()) {
                pooledMutable.set(blockPos).move(direction);
                i = Math.min(i, getDistance(worldAccess.getBlockState(pooledMutable)) + 1);
                if (i == 1) {
                    break;
                }
            }
        }

        return blockState.set(DISTANCE, i);
    }

    private static int getDistance(BlockState blockState) {
        if (BlockTags.LOGS.contains(blockState.getBlock())) {
            return 0;
        } else {
            return blockState.getBlock() instanceof LeavesBlock ? blockState.get(DISTANCE) : 7;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (world.isRaining(blockPos.up())) {
            if (random.nextInt(15) == 1) {
                BlockPos blockPos2 = blockPos.down();
                BlockState blockState2 = world.getBlockState(blockPos2);
                if (!blockState2.hasAmbientOcclusion() || !Block.m_32626984(blockState2, world, blockPos2, Direction.UP)) {
                    double d = blockPos.getX() + random.nextFloat();
                    double e = blockPos.getY() - 0.05;
                    double f = blockPos.getZ() + random.nextFloat();
                    world.addParticle(ParticleTypes.DRIPPING_WATER, d, e, f, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static void setCulling(boolean bl) {
        culling = bl;
    }

    @Override
    public boolean hasAmbientOcclusion(BlockState blockState) {
        return false;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return culling ? BlockLayer.CUTOUT_MIPPED : BlockLayer.SOLID;
    }

    @Override
    public boolean m_20883305(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean canSpawn(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityType<?> entityType) {
        return entityType == EntityType.OCELOT || entityType == EntityType.PARROT;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DISTANCE, PERSISTENT);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return updateDistance(this.defaultState().set(PERSISTENT, true), blockPlaceContext.getWorld(), blockPlaceContext.getPos());
    }
}

