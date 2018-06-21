package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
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
            blockState.dropItems(world, blockPos, 0);
            world.removeBlock(blockPos);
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
        if (world.isRaining(blockPos.up()) && !world.getBlockState(blockPos.down()).isFullBlock() && random.nextInt(15) == 1) {
            double d = blockPos.getX() + random.nextFloat();
            double e = blockPos.getY() - 0.05;
            double f = blockPos.getZ() + random.nextFloat();
            world.addParticle(ParticleTypes.DRIPPING_WATER, d, e, f, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return random.nextInt(20) == 0 ? 1 : 0;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        Block block = blockState.getBlock();
        if (block == Blocks.OAK_LEAVES) {
            return Blocks.OAK_SAPLING;
        } else if (block == Blocks.SPRUCE_LEAVES) {
            return Blocks.POTTED_CORNFLOWER;
        } else if (block == Blocks.BIRCH_LEAVES) {
            return Blocks.BIRCH_SAPLING;
        } else if (block == Blocks.JUNGLE_LEAVES) {
            return Blocks.JUNGLE_SAPLING;
        } else if (block == Blocks.ACACIA_LEAVES) {
            return Blocks.ACACIA_SAPLING;
        } else {
            return block == Blocks.DARK_OAK_LEAVES ? Blocks.DARK_OAK_SAPLING : Blocks.OAK_SAPLING;
        }
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        if (!world.isClient) {
            int j = this.getSaplingDropChance(blockState);
            if (i > 0) {
                j -= 2 << i;
                if (j < 10) {
                    j = 10;
                }
            }

            if (world.random.nextInt(j) == 0) {
                dropItem(world, blockPos, new ItemStack(this.getDropItem(blockState, world, blockPos, i)));
            }

            j = 200;
            if (i > 0) {
                j -= 10 << i;
                if (j < 40) {
                    j = 40;
                }
            }

            this.dropAppleWithChance(world, blockPos, blockState, j);
        }
    }

    protected void dropAppleWithChance(World world, BlockPos blockPos, BlockState blockState, int i) {
        if ((blockState.getBlock() == Blocks.OAK_LEAVES || blockState.getBlock() == Blocks.DARK_OAK_LEAVES) && world.random.nextInt(i) == 0) {
            dropItem(world, blockPos, new ItemStack(Items.APPLE));
        }
    }

    protected int getSaplingDropChance(BlockState blockState) {
        return blockState.getBlock() == Blocks.JUNGLE_LEAVES ? 40 : 20;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return culling ? BlockLayer.CUTOUT_MIPPED : BlockLayer.SOLID;
    }

    @Environment(EnvType.CLIENT)
    public static void setCulling(boolean bl) {
        culling = bl;
    }

    @Override
    public boolean isViewBlocking(BlockState blockState) {
        return false;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.MINED.get(this));
            playerEntity.addFatigue(0.005F);
            dropItem(world, blockPos, new ItemStack(this));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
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

