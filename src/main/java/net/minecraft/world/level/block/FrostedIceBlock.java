package net.minecraft.world.level.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class FrostedIceBlock extends IceBlock {
    public static final IntegerProperty AGE;

    public FrostedIceBlock(Block.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(AGE, 0));
    }

    public void tick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, Random random) {
        if ((random.nextInt(3) == 0 || this.fewerNeigboursThan(serverLevel, blockPos, 4)) && serverLevel.getMaxLocalRawBrightness(blockPos) > 11 - (Integer)blockState.getValue(AGE) - blockState.getLightBlock(serverLevel, blockPos) && this.slightlyMelt(blockState, serverLevel, blockPos)) {
            BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
            Throwable var6 = null;

            try {
                Direction[] var7 = Direction.values();
                int var8 = var7.length;

                for(int var9 = 0; var9 < var8; ++var9) {
                    Direction direction = var7[var9];
                    pooledMutableBlockPos.set((Vec3i)blockPos).move(direction);
                    BlockState blockState2 = serverLevel.getBlockState(pooledMutableBlockPos);
                    if (blockState2.getBlock() == this && !this.slightlyMelt(blockState2, serverLevel, pooledMutableBlockPos)) {
                        serverLevel.getBlockTicks().scheduleTick(pooledMutableBlockPos, this, Mth.nextInt(random, 20, 40));
                    }
                }
            } catch (Throwable var19) {
                var6 = var19;
                throw var19;
            } finally {
                if (pooledMutableBlockPos != null) {
                    if (var6 != null) {
                        try {
                            pooledMutableBlockPos.close();
                        } catch (Throwable var18) {
                            var6.addSuppressed(var18);
                        }
                    } else {
                        pooledMutableBlockPos.close();
                    }
                }

            }

        } else {
            serverLevel.getBlockTicks().scheduleTick(blockPos, this, Mth.nextInt(random, 20, 40));
        }
    }

    private boolean slightlyMelt(BlockState blockState, Level level, BlockPos blockPos) {
        int i = (Integer)blockState.getValue(AGE);
        if (i < 3) {
            level.setBlock(blockPos, (BlockState)blockState.setValue(AGE, i + 1), 2);
            return false;
        } else {
            this.melt(blockState, level, blockPos);
            return true;
        }
    }

    public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        if (block == this && this.fewerNeigboursThan(level, blockPos, 2)) {
            this.melt(blockState, level, blockPos);
        }

        super.neighborChanged(blockState, level, blockPos, block, blockPos2, bl);
    }

    private boolean fewerNeigboursThan(BlockGetter blockGetter, BlockPos blockPos, int i) {
        int j = 0;
        BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
        Throwable var6 = null;

        try {
            Direction[] var7 = Direction.values();
            int var8 = var7.length;

            for(int var9 = 0; var9 < var8; ++var9) {
                Direction direction = var7[var9];
                pooledMutableBlockPos.set((Vec3i)blockPos).move(direction);
                if (blockGetter.getBlockState(pooledMutableBlockPos).getBlock() == this) {
                    ++j;
                    if (j >= i) {
                        boolean var11 = false;
                        return var11;
                    }
                }
            }

            return true;
        } catch (Throwable var21) {
            var6 = var21;
            throw var21;
        } finally {
            if (pooledMutableBlockPos != null) {
                if (var6 != null) {
                    try {
                        pooledMutableBlockPos.close();
                    } catch (Throwable var20) {
                        var6.addSuppressed(var20);
                    }
                } else {
                    pooledMutableBlockPos.close();
                }
            }

        }
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getCloneItemStack(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState) {
        return ItemStack.EMPTY;
    }

    static {
        AGE = BlockStateProperties.AGE_3;
    }
}

